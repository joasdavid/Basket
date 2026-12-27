package pt.jvp.basket.presentation.stores

import pt.jvp.basket.domain.model.Store

sealed interface StoresIntent {
    data object BackClicked : StoresIntent
    data object AddStoreClicked : StoresIntent
    data class StoreClicked(val store: Store) : StoresIntent
    data class DeleteRequested(val store: Store) : StoresIntent
    data class CreateStoreConfirmed(val name: String) : StoresIntent
    data object CreateStoreDismissed : StoresIntent
    data class EditStoreConfirmed(val name: String) : StoresIntent
    data object EditStoreDismissed : StoresIntent
    data object DeleteConfirmed : StoresIntent
    data object DeleteDismissed : StoresIntent
}
