package com.lasthopesoftware.bluewater.client.browsing.files.properties.storage

import com.lasthopesoftware.bluewater.client.browsing.files.ServiceFile
import com.lasthopesoftware.bluewater.client.browsing.library.repository.LibraryId
import com.lasthopesoftware.bluewater.client.connection.authentication.CheckIfConnectionIsReadOnly
import com.lasthopesoftware.bluewater.client.connection.libraries.ProvideLibraryConnections
import com.lasthopesoftware.bluewater.client.connection.live.eventuallyFromDataAccess
import com.lasthopesoftware.promises.extensions.cancelBackEventually
import com.lasthopesoftware.promises.extensions.keepPromise
import com.lasthopesoftware.promises.extensions.toPromise
import com.namehillsoftware.handoff.promises.Promise

class FilePropertyStorage(
	private val libraryConnections: ProvideLibraryConnections,
	private val checkIfConnectionIsReadOnly: CheckIfConnectionIsReadOnly
) : UpdateFileProperties {
	override fun promiseFileUpdate(libraryId: LibraryId, serviceFile: ServiceFile, property: String, value: String, isFormatted: Boolean): Promise<Boolean> =
		checkIfConnectionIsReadOnly
			.promiseIsReadOnly(libraryId)
			.cancelBackEventually { isReadOnly ->
				if (!isReadOnly) libraryConnections
					.promiseLibraryConnection(libraryId)
					.eventuallyFromDataAccess { access ->
						access
							?.promiseFilePropertyUpdate(serviceFile, property, value, isFormatted)
							.keepPromise(false)
					}
				else false.toPromise()
			}
}
