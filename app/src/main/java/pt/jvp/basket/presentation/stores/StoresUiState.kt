package pt.jvp.basket.presentation.stores

import pt.jvp.basket.domain.model.Store

data class StoresUiState(
    val stores: List<Store> = emptyList(),
    val isCreateDialogVisible: Boolean = false,
    val storeBeingEdited: Store? = null,
    val storePendingDeletion: Store? = null,
)
