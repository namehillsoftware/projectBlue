package com.lasthopesoftware.bluewater.client.playback.nowplaying.view.viewmodels

import androidx.lifecycle.ViewModelStoreOwner
import com.lasthopesoftware.bluewater.ApplicationDependencies
import com.lasthopesoftware.bluewater.client.ActivitySuppliedDependencies
import com.lasthopesoftware.bluewater.client.browsing.files.properties.LibraryFilePropertiesDependents
import com.lasthopesoftware.bluewater.client.browsing.items.playlists.PlaylistsStorage
import com.lasthopesoftware.bluewater.client.connection.libraries.LibraryConnectionDependents
import com.lasthopesoftware.bluewater.client.playback.nowplaying.view.NowPlayingMessage
import com.lasthopesoftware.bluewater.client.playback.nowplaying.view.viewmodels.playlist.NowPlayingPlaylistViewModel
import com.lasthopesoftware.bluewater.shared.android.messages.ViewModelMessageBus
import com.lasthopesoftware.bluewater.shared.android.viewmodels.buildViewModelLazily

class ReusableNowPlayingDependenciesRegistry(
	applicationDependencies: ApplicationDependencies,
	activitySuppliedDependencies: ActivitySuppliedDependencies,
	libraryConnectionDependents: LibraryConnectionDependents,
	libraryFilePropertiesDependents: LibraryFilePropertiesDependents,
	viewModelStoreOwner: ViewModelStoreOwner
) : ReusableNowPlayingViewDependencies {
	override val nowPlayingCoverArtViewModel by viewModelStoreOwner.buildViewModelLazily {
		with (applicationDependencies) {
			with (libraryConnectionDependents) {
				with (libraryFilePropertiesDependents) {
					NowPlayingCoverArtViewModel(
						registerForApplicationMessages,
						nowPlayingState,
						urlKeyProvider,
						defaultImageProvider,
						imageBytesProvider,
						pollForConnections,
					)
				}
			}
		}
	}

	override val nowPlayingPlaylistViewModel by viewModelStoreOwner.buildViewModelLazily {
		with (applicationDependencies) {
			NowPlayingPlaylistViewModel(
				registerForApplicationMessages,
				nowPlayingState,
				playbackServiceController,
				PlaylistsStorage(libraryConnectionProvider),
			)
		}
	}

	override val nowPlayingViewModelMessageBus by viewModelStoreOwner.buildViewModelLazily {
		ViewModelMessageBus<NowPlayingMessage>()
	}

	override val nowPlayingScreenViewModel by viewModelStoreOwner.buildViewModelLazily {
		with (applicationDependencies) {
			NowPlayingScreenViewModel(
				registerForApplicationMessages,
				nowPlayingViewModelMessageBus,
				nowPlayingDisplaySettings,
				playbackServiceController,
				activitySuppliedDependencies.activityStateAccess,
			)
		}
	}

	override val nowPlayingFilePropertiesViewModel by viewModelStoreOwner.buildViewModelLazily {
		with (applicationDependencies) {
			with(libraryConnectionDependents) {
				NowPlayingFilePropertiesViewModel(
					registerForApplicationMessages,
					nowPlayingState,
					freshLibraryFileProperties,
					urlKeyProvider,
					filePropertiesStorage,
					connectionAuthenticationChecker,
					playbackServiceController,
					pollForConnections,
					stringResources,
					nowPlayingViewModelMessageBus,
				)
			}
		}
	}
}
