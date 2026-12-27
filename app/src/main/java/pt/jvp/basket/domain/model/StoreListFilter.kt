package pt.jvp.basket.domain.model

sealed interface StoreListFilter {
    data object All : StoreListFilter
    data object WithoutStore : StoreListFilter
    data class ByStore(val storeId: String) : StoreListFilter
}
