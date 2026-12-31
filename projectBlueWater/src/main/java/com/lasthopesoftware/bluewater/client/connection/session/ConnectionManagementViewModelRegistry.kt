package com.lasthopesoftware.bluewater.client.connection.session

import androidx.lifecycle.ViewModelStoreOwner
import com.lasthopesoftware.bluewater.ApplicationDependencies
import com.lasthopesoftware.bluewater.client.connection.libraries.LibraryConnectionDependents
import com.lasthopesoftware.bluewater.client.connection.session.initialization.ConnectionStatusViewModel
import com.lasthopesoftware.bluewater.client.connection.session.initialization.DramaticConnectionInitializationController
import com.lasthopesoftware.bluewater.shared.android.viewmodels.buildViewModelLazily

class ConnectionManagementViewModelRegistry(
	applicationDependencies: ApplicationDependencies,
	libraryConnectionDependents: LibraryConnectionDependents,
	viewModelStoreOwner: ViewModelStoreOwner,
) : ConnectionManagementViewModelDependencies {
	override val connectionStatusViewModel by viewModelStoreOwner.buildViewModelLazily {
		ConnectionStatusViewModel(
			applicationDependencies.stringResources,
			DramaticConnectionInitializationController(applicationDependencies.connectionSessions),
			applicationDependencies.registerForApplicationMessages,
		)
	}

	override val connectionWatcherViewModel by viewModelStoreOwner.buildViewModelLazily {
		ConnectionWatcherViewModel(
			applicationDependencies.registerForApplicationMessages,
			applicationDependencies.libraryConnectionProvider,
			libraryConnectionDependents.pollForConnections,
		)
	}
}
