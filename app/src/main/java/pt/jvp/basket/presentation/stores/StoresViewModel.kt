package pt.jvp.basket.presentation.stores

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

import pt.jvp.basket.domain.ShoppingList
import pt.jvp.basket.domain.model.Store
import pt.jvp.basket.domain.repository.StoreRepository

class StoresViewModel(
    private val shoppingList: ShoppingList,
    storeRepository: StoreRepository,
) : ViewModel() {
    private val dialogState = MutableStateFlow(DialogState())

    val uiState: StateFlow<StoresUiState> = combine(
        storeRepository.stores,
        dialogState,
    ) { stores, dialogs ->
        StoresUiState(
            stores = stores,
            isCreateDialogVisible = dialogs.isCreateDialogVisible,
            storeBeingEdited = dialogs.storeBeingEdited,
            storePendingDeletion = dialogs.storePendingDeletion,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = StoresUiState(),
    )

    fun isStoreNameTaken(name: String, exceptId: String? = null): Boolean {
        return shoppingList.storeNameTaken(name, exceptId)
    }

    fun onIntent(intent: StoresIntent) {
        when (intent) {
            StoresIntent.BackClicked -> Unit
            StoresIntent.AddStoreClicked -> {
                dialogState.value = dialogState.value.copy(isCreateDialogVisible = true)
            }
            is StoresIntent.StoreClicked -> {
                dialogState.value = dialogState.value.copy(storeBeingEdited = intent.store)
            }
            is StoresIntent.DeleteRequested -> {
                dialogState.value = dialogState.value.copy(storePendingDeletion = intent.store)
            }
            is StoresIntent.CreateStoreConfirmed -> {
                shoppingList.addStore(intent.name)
                dialogState.value = dialogState.value.copy(isCreateDialogVisible = false)
            }
            StoresIntent.CreateStoreDismissed -> {
                dialogState.value = dialogState.value.copy(isCreateDialogVisible = false)
            }
            is StoresIntent.EditStoreConfirmed -> {
                val store = dialogState.value.storeBeingEdited ?: return
                shoppingList.updateStore(store.id, intent.name)
                dialogState.value = dialogState.value.copy(storeBeingEdited = null)
            }
            StoresIntent.EditStoreDismissed -> {
                dialogState.value = dialogState.value.copy(storeBeingEdited = null)
            }
            StoresIntent.DeleteConfirmed -> {
                val store = dialogState.value.storePendingDeletion ?: return
                shoppingList.removeStore(store.id)
                dialogState.value = dialogState.value.copy(storePendingDeletion = null)
            }
            StoresIntent.DeleteDismissed -> {
                dialogState.value = dialogState.value.copy(storePendingDeletion = null)
            }
        }
    }

    private data class DialogState(
        val isCreateDialogVisible: Boolean = false,
        val storeBeingEdited: Store? = null,
        val storePendingDeletion: Store? = null,
    )
}
