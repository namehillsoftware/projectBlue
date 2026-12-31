package com.lasthopesoftware.bluewater.client.browsing.files.properties

import com.lasthopesoftware.bluewater.ApplicationDependencies
import com.lasthopesoftware.bluewater.client.browsing.files.properties.repository.FilePropertyCache
import com.lasthopesoftware.bluewater.client.browsing.files.properties.storage.CachedFilePropertyStorage
import com.lasthopesoftware.bluewater.client.browsing.files.properties.storage.UpdateFileProperties
import com.lasthopesoftware.bluewater.client.connection.libraries.LibraryConnectionDependents

interface LibraryFilePropertiesDependencies {
	val libraryFilePropertiesProvider: ProvideLibraryFileProperties
	val freshLibraryFileProperties: ProvideFreshLibraryFileProperties
	val filePropertiesStorage: UpdateFileProperties
}

class InMemoryStoredFilePropertyDependencies(
	inner: LibraryFilePropertiesDependencies,
	applicationDependencies: ApplicationDependencies,
	libraryConnectionDependents: LibraryConnectionDependents,
) : LibraryFilePropertiesDependencies {

	override val freshLibraryFileProperties: ProvideFreshLibraryFileProperties by lazy {
		FreshestRevisionFilePropertiesProvider(
			inner.freshLibraryFileProperties,
			libraryConnectionDependents.urlKeyProvider,
			libraryConnectionDependents.revisionProvider,
			FilePropertyCache,
		)
	}

	override val filePropertiesStorage by lazy {
		CachedFilePropertyStorage(
			inner.filePropertiesStorage,
			libraryConnectionDependents.urlKeyProvider,
			libraryConnectionDependents.revisionProvider,
			FilePropertyCache,
			applicationDependencies.sendApplicationMessages,
		)
	}

	override val libraryFilePropertiesProvider by lazy {
		CachedFilePropertiesProvider(
			libraryConnectionDependents.urlKeyProvider,
			inner.libraryFilePropertiesProvider,
			FilePropertyCache,
		)
	}
}
