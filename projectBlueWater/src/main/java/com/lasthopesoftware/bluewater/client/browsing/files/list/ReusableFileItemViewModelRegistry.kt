package com.lasthopesoftware.bluewater.client.browsing.files.list

import androidx.lifecycle.ViewModelStoreOwner
import com.lasthopesoftware.bluewater.client.browsing.EntryDependencies
import com.lasthopesoftware.bluewater.client.connection.libraries.LibraryConnectionDependents
import com.lasthopesoftware.bluewater.shared.android.viewmodels.buildViewModelLazily

class ReusableFileItemViewModelRegistry(
	entryDependencies: EntryDependencies,
	libraryConnectionDependents: LibraryConnectionDependents,
	viewModelStoreOwner: ViewModelStoreOwner,
) : ListFileItemViewModelDependencies {
	override val reusablePlaylistFileItemViewModelProvider by viewModelStoreOwner.buildViewModelLazily {
		with (entryDependencies) {
			with (libraryConnectionDependents) {
				ReusablePlaylistFileItemViewModelProvider(
					libraryFilePropertiesProvider,
					urlKeyProvider,
					stringResources,
					menuMessageBus,
					registerForApplicationMessages,
				)
			}
		}
	}

	override val reusableFileItemViewModelProvider by viewModelStoreOwner.buildViewModelLazily {
		with (entryDependencies) {
			with (libraryConnectionDependents) {
				ReusableFileItemViewModelProvider(
					libraryFilePropertiesProvider,
					urlKeyProvider,
					stringResources,
					registerForApplicationMessages,
				)
			}
		}
	}
}
