package com.lasthopesoftware.bluewater.client.connection.libraries

import com.lasthopesoftware.bluewater.ApplicationDependencies
import com.lasthopesoftware.bluewater.client.browsing.files.access.DelegatingLibraryFileProvider
import com.lasthopesoftware.bluewater.client.browsing.files.access.LibraryFileProvider
import com.lasthopesoftware.bluewater.client.browsing.files.access.ProvideLibraryFiles
import com.lasthopesoftware.bluewater.client.browsing.files.access.RevisionCachedLibraryFileProvider
import com.lasthopesoftware.bluewater.client.browsing.files.properties.CachedFilePropertiesProvider
import com.lasthopesoftware.bluewater.client.browsing.files.properties.DelegatingFilePropertiesProvider
import com.lasthopesoftware.bluewater.client.browsing.files.properties.FilePropertiesProvider
import com.lasthopesoftware.bluewater.client.browsing.files.properties.LibraryFilePropertiesDependencies
import com.lasthopesoftware.bluewater.client.browsing.files.properties.ProvideFreshLibraryFileProperties
import com.lasthopesoftware.bluewater.client.browsing.files.properties.ProvideLibraryFileProperties
import com.lasthopesoftware.bluewater.client.browsing.files.properties.repository.FilePropertyCache
import com.lasthopesoftware.bluewater.client.browsing.files.properties.storage.FilePropertyStorage
import com.lasthopesoftware.bluewater.client.browsing.files.properties.storage.UpdateFileProperties
import com.lasthopesoftware.bluewater.client.browsing.items.access.BroadcastingItemProvider
import com.lasthopesoftware.bluewater.client.browsing.items.access.CachedItemProvider
import com.lasthopesoftware.bluewater.client.browsing.items.access.DelegatingItemProvider
import com.lasthopesoftware.bluewater.client.browsing.items.access.ItemProvider
import com.lasthopesoftware.bluewater.client.browsing.items.access.LocalItemEnrichingProvider
import com.lasthopesoftware.bluewater.client.browsing.items.access.ProvideItems
import com.lasthopesoftware.bluewater.client.browsing.items.list.ItemPlayback
import com.lasthopesoftware.bluewater.client.browsing.items.list.PlaybackLibraryItems
import com.lasthopesoftware.bluewater.client.browsing.library.revisions.CheckRevisions
import com.lasthopesoftware.bluewater.client.browsing.library.revisions.DelegatingLibraryRevisionProvider
import com.lasthopesoftware.bluewater.client.browsing.library.revisions.LibraryRevisionProvider
import com.lasthopesoftware.bluewater.client.connection.ConnectionLostRetryHandler
import com.lasthopesoftware.bluewater.client.connection.authentication.ConnectionAuthenticationChecker
import com.lasthopesoftware.bluewater.client.connection.polling.ConnectionPollTimes
import com.lasthopesoftware.bluewater.client.connection.polling.LibraryConnectionPoller
import com.lasthopesoftware.bluewater.client.connection.polling.LibraryConnectionPollingSessions
import com.lasthopesoftware.bluewater.client.connection.polling.PollForLibraryConnections
import com.lasthopesoftware.policies.caching.CachePromiseFunctions
import com.lasthopesoftware.policies.caching.CachingPolicyFactory
import com.lasthopesoftware.policies.caching.LruCachePolicy
import com.lasthopesoftware.policies.caching.TimedExpirationPromiseCache
import com.lasthopesoftware.policies.retries.RecursivePromiseRetryHandler
import com.lasthopesoftware.policies.retries.RetryExecutionPolicy
import org.joda.time.Duration

interface LibraryConnectionDependents : LibraryFilePropertiesDependencies {
	val urlKeyProvider: UrlKeyProvider
	val revisionProvider: CheckRevisions
	val itemProvider: ProvideItems
	val libraryFilesProvider: ProvideLibraryFiles
	val playbackLibraryItems: PlaybackLibraryItems
	val pollForConnections: PollForLibraryConnections
	val connectionAuthenticationChecker: ConnectionAuthenticationChecker
}

class LibraryConnectionRegistry(application: ApplicationDependencies) : LibraryConnectionDependents {
	private val guaranteedLibraryConnectionProvider by lazy { GuaranteedLibraryConnectionProvider(application.libraryConnectionProvider) }

	override val connectionAuthenticationChecker by lazy { ConnectionAuthenticationChecker(application.libraryConnectionProvider) }

	override val freshLibraryFileProperties: ProvideFreshLibraryFileProperties by lazy {
		FilePropertiesProvider(guaranteedLibraryConnectionProvider)
	}

	override val libraryFilePropertiesProvider: ProvideLibraryFileProperties
		get() = freshLibraryFileProperties

	override val urlKeyProvider by lazy { UrlKeyProvider(application.libraryConnectionProvider) }

	override val revisionProvider by lazy {
		LibraryRevisionProvider(application.libraryConnectionProvider)
	}

	override val filePropertiesStorage by lazy {
		FilePropertyStorage(
			application.libraryConnectionProvider,
			connectionAuthenticationChecker
		)
	}

	override val itemProvider by lazy {
		LocalItemEnrichingProvider(
			BroadcastingItemProvider(
				ItemProvider(guaranteedLibraryConnectionProvider),
				application.sendApplicationMessages,
			),
			application.stringResources,
		)
	}

	override val libraryFilesProvider by lazy {
		LibraryFileProvider(application.libraryConnectionProvider)
	}

	override val playbackLibraryItems by lazy { ItemPlayback(libraryFilesProvider, application.playbackServiceController) }

	override val pollForConnections by lazy {
		LibraryConnectionPollingSessions(LibraryConnectionPoller(application.connectionSessions, ConnectionPollTimes))
	}
}

open class OverriddenFilePropertiesLibraryConnectionRegistry(
	innerConnectionDependencies: LibraryConnectionDependents,
	private val innerFilePropertiesDependencies: LibraryFilePropertiesDependencies,
) : LibraryConnectionDependents by innerConnectionDependencies, LibraryFilePropertiesDependencies by innerFilePropertiesDependencies {
	override val filePropertiesStorage: UpdateFileProperties
		get() = innerFilePropertiesDependencies.filePropertiesStorage

	override val freshLibraryFileProperties: ProvideFreshLibraryFileProperties
		get() = innerFilePropertiesDependencies.freshLibraryFileProperties

	override val libraryFilePropertiesProvider: ProvideLibraryFileProperties
		get() = innerFilePropertiesDependencies.libraryFilePropertiesProvider
}

class CachingLibraryConnectionRegistry(
	application: ApplicationDependencies,
	inner: LibraryConnectionDependents,
	innerFilePropertiesDependencies: LibraryFilePropertiesDependencies,
) : OverriddenFilePropertiesLibraryConnectionRegistry(inner, innerFilePropertiesDependencies) {
	companion object {
		private val revisionExpirationTime by lazy { Duration.standardSeconds(30) }
		private const val maxCachedLibraryFiles = 10
		private const val maxCachedLibraryItems = 20
	}

	override val urlKeyProvider by lazy { UrlKeyProvider(application.libraryConnectionProvider) }

	override val revisionProvider by lazy {
		DelegatingLibraryRevisionProvider(
			inner.revisionProvider,
			object : CachingPolicyFactory() {
				override fun <Input : Any, Output> getCache(): CachePromiseFunctions<Input, Output> =
					TimedExpirationPromiseCache(revisionExpirationTime)
			}
		)
	}

	override val itemProvider by lazy {
		CachedItemProvider(
			inner.itemProvider,
			revisionProvider,
			LruCachePolicy(maxCachedLibraryItems),
		)
	}

	override val libraryFilesProvider by lazy {
		RevisionCachedLibraryFileProvider(
			inner.libraryFilesProvider,
			revisionProvider,
			LruCachePolicy(maxCachedLibraryFiles),
		)
	}
}

class RetryingLibraryConnectionRegistry(inner: LibraryConnectionDependents) : LibraryConnectionDependents by inner {
	private val connectionLostRetryPolicy by lazy {
		RetryExecutionPolicy(ConnectionLostRetryHandler(RecursivePromiseRetryHandler))
	}

	override val itemProvider by lazy {
		DelegatingItemProvider(
			inner.itemProvider,
			connectionLostRetryPolicy
		)
	}

	override val freshLibraryFileProperties by lazy {
		DelegatingFilePropertiesProvider(
			inner.freshLibraryFileProperties,
			connectionLostRetryPolicy,
		)
	}

	override val libraryFilePropertiesProvider by lazy {
		CachedFilePropertiesProvider(
			urlKeyProvider,
			freshLibraryFileProperties,
			FilePropertyCache,
		)
	}

	override val libraryFilesProvider by lazy {
		DelegatingLibraryFileProvider(
			inner.libraryFilesProvider,
			connectionLostRetryPolicy,
		)
	}
}
