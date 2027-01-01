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
		ReusablePlaylistFileItemViewModelProvider(
			libraryConnectionDependents.libraryFilePropertiesProvider,
			libraryConnectionDependents.urlKeyProvider,
			entryDependencies.stringResources,
			entryDependencies.menuMessageBus,
			entryDependencies.registerForApplicationMessages,
		)
	}

	override val reusableFileItemViewModelProvider by viewModelStoreOwner.buildViewModelLazily {
		ReusableFileItemViewModelProvider(
			libraryConnectionDependents.libraryFilePropertiesProvider,
			libraryConnectionDependents.urlKeyProvider,
			entryDependencies.stringResources,
			entryDependencies.registerForApplicationMessages,
		)
	}
}
