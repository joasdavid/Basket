package pt.jvp.basket.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import pt.jvp.basket.domain.model.Store
import pt.jvp.basket.domain.repository.StoreRepository

class InMemoryStoreRepository : StoreRepository {
    private val mutableStores = MutableStateFlow<List<Store>>(emptyList())

    override val stores: StateFlow<List<Store>> = mutableStores.asStateFlow()

    override fun add(store: Store) {
        mutableStores.update { current -> current + store }
    }

    override fun update(store: Store): Boolean {
        val current = mutableStores.value
        val index = current.indexOfFirst { it.id == store.id }
        if (index < 0) {
            return false
        }
        mutableStores.value = current.toMutableList().also { it[index] = store }
        return true
    }

    override fun remove(id: String): Boolean {
        val current = mutableStores.value
        val remaining = current.filterNot { it.id == id }
        if (remaining.size == current.size) {
            return false
        }
        mutableStores.value = remaining
        return true
    }

    override fun clear() {
        mutableStores.value = emptyList()
    }
}
