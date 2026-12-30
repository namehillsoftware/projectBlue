package com.lasthopesoftware.bluewater.client.browsing

import androidx.lifecycle.ViewModelStoreOwner
import com.lasthopesoftware.bluewater.client.browsing.files.list.ReusableFileItemViewModelProvider
import com.lasthopesoftware.bluewater.client.browsing.files.list.ReusablePlaylistFileItemViewModelProvider
import com.lasthopesoftware.bluewater.client.browsing.files.properties.LibraryFilePropertiesDependents
import com.lasthopesoftware.bluewater.client.connection.libraries.LibraryConnectionDependents
import com.lasthopesoftware.bluewater.client.connection.session.ConnectionWatcherViewModel
import com.lasthopesoftware.bluewater.client.connection.session.initialization.ConnectionStatusViewModel
import com.lasthopesoftware.bluewater.client.connection.session.initialization.DramaticConnectionInitializationController
import com.lasthopesoftware.bluewater.client.playback.nowplaying.view.viewmodels.ReusableNowPlayingViewDependencies
import com.lasthopesoftware.bluewater.shared.android.viewmodels.buildViewModelLazily

class ReusedViewModelRegistry(
    entryDependencies: EntryDependencies,
	libraryConnectionDependents: LibraryConnectionDependents,
	libraryFilePropertiesDependents: LibraryFilePropertiesDependents,
    viewModelStoreOwner: ViewModelStoreOwner,
	nowPlayingViewDependencies: ReusableNowPlayingViewDependencies
) :
	ReusedViewModelDependencies,
	EntryDependencies by entryDependencies,
	LibraryConnectionDependents by libraryConnectionDependents,
	LibraryFilePropertiesDependents by libraryFilePropertiesDependents,
	ReusableNowPlayingViewDependencies by nowPlayingViewDependencies
{
	override val reusablePlaylistFileItemViewModelProvider by viewModelStoreOwner.buildViewModelLazily {
		ReusablePlaylistFileItemViewModelProvider(
			libraryFilePropertiesProvider,
			urlKeyProvider,
			stringResources,
			menuMessageBus,
			registerForApplicationMessages,
		)
	}

	override val reusableFileItemViewModelProvider by viewModelStoreOwner.buildViewModelLazily {
		ReusableFileItemViewModelProvider(
			libraryFilePropertiesProvider,
			urlKeyProvider,
			stringResources,
			registerForApplicationMessages,
		)
	}

	override val connectionStatusViewModel by viewModelStoreOwner.buildViewModelLazily {
		ConnectionStatusViewModel(
			stringResources,
			DramaticConnectionInitializationController(
				connectionSessions,
			),
			registerForApplicationMessages,
		)
	}

	override val connectionWatcherViewModel by viewModelStoreOwner.buildViewModelLazily {
		ConnectionWatcherViewModel(
			registerForApplicationMessages,
			libraryConnectionProvider,
			pollForConnections,
		)
	}
}
