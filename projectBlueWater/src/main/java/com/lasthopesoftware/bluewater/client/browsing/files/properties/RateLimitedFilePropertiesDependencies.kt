package com.lasthopesoftware.bluewater.client.browsing.files.properties

import com.lasthopesoftware.bluewater.client.browsing.files.properties.repository.FilePropertyCache
import com.lasthopesoftware.bluewater.client.connection.libraries.LibraryConnectionDependents
import com.lasthopesoftware.policies.ratelimiting.RateLimitingExecutionPolicy

class RateLimitedFilePropertiesDependencies(
    private val filePropertiesRatePolicy: RateLimitingExecutionPolicy,
    private val libraryConnectionDependents: LibraryConnectionDependents,
    inner: LibraryFilePropertiesDependencies,
) : LibraryFilePropertiesDependencies by inner {
	override val freshLibraryFileProperties by lazy {
        DelegatingFilePropertiesProvider(
            inner.freshLibraryFileProperties,
            filePropertiesRatePolicy,
        )
	}

	override val libraryFilePropertiesProvider by lazy {
        CachedFilePropertiesProvider(
            libraryConnectionDependents.urlKeyProvider,
            freshLibraryFileProperties,
            FilePropertyCache,
        )
	}
}
