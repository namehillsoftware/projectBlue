package com.lasthopesoftware.bluewater.client.browsing.files.properties.storage

import com.lasthopesoftware.bluewater.client.browsing.files.ServiceFile
import com.lasthopesoftware.bluewater.client.browsing.files.properties.repository.IFilePropertiesContainerRepository
import com.lasthopesoftware.bluewater.client.browsing.library.repository.LibraryId
import com.lasthopesoftware.bluewater.client.browsing.library.revisions.CheckRevisions
import com.lasthopesoftware.bluewater.client.connection.libraries.ProvideUrlKey
import com.lasthopesoftware.bluewater.shared.lazyLogger
import com.lasthopesoftware.bluewater.shared.messages.application.SendApplicationMessages
import com.lasthopesoftware.promises.extensions.cancelBackThen
import com.lasthopesoftware.promises.extensions.keepPromise
import com.namehillsoftware.handoff.promises.Promise

class CachedFilePropertyStorage(
	private val inner: UpdateFileProperties,
	private val urlKeyProvider: ProvideUrlKey,
	private val checkRevisions: CheckRevisions,
	private val filePropertiesContainerRepository: IFilePropertiesContainerRepository,
	private val sendApplicationMessages: SendApplicationMessages
) : UpdateFileProperties {
	companion object {
		private val logger by lazyLogger<CachedFilePropertyStorage>()
	}

	override fun promiseFileUpdate(libraryId: LibraryId, serviceFile: ServiceFile, property: String, value: String, isFormatted: Boolean): Promise<Boolean> =
		inner
			.promiseFileUpdate(libraryId, serviceFile, property, value, isFormatted)
			.cancelBackThen { isUpdated, cs ->
				if (cs.isCancelled || !isUpdated) return@cancelBackThen isUpdated

				urlKeyProvider
					.promiseUrlKey(libraryId, serviceFile)
					.eventually { maybeUrlKey ->
						maybeUrlKey?.let { urlKey ->
							checkRevisions
								.promiseRevision(libraryId)
								.then { revision ->
									filePropertiesContainerRepository.getFilePropertiesContainer(urlKey)
										?.takeIf { it.revision == revision }
										?.updateProperty(property, value)
									sendApplicationMessages.sendMessage(FilePropertiesUpdatedMessage(urlKey))
								}
						}.keepPromise()
					}
					.excuse { e ->
						logger.warn(
							"${serviceFile.key}'s property cache item $property was not updated with the new value of $value",
							e
						)
					}

				true
			}

}
