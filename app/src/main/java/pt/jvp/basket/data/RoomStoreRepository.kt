package pt.jvp.basket.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import pt.jvp.basket.data.local.StoreDao
import pt.jvp.basket.data.local.blockingRoomCall
import pt.jvp.basket.data.local.toDomain
import pt.jvp.basket.data.local.toEntity
import pt.jvp.basket.domain.model.Store
import pt.jvp.basket.domain.repository.StoreRepository

class RoomStoreRepository(
    private val dao: StoreDao,
) : StoreRepository {
    private val mutableStores = MutableStateFlow(loadStores())

    override val stores: StateFlow<List<Store>> = mutableStores.asStateFlow()

    override fun add(store: Store) {
        blockingRoomCall {
            val position = dao.maxPosition() + 1
            dao.insert(store.toEntity(position))
        }
        mutableStores.update { current -> current + store }
    }

    override fun update(store: Store): Boolean {
        val current = mutableStores.value
        val index = current.indexOfFirst { it.id == store.id }
        if (index < 0) {
            return false
        }
        blockingRoomCall {
            val existing = dao.getAll().first { it.id == store.id }
            dao.update(store.toEntity(existing.position))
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
        blockingRoomCall { dao.deleteById(id) }
        mutableStores.value = remaining
        return true
    }

    override fun clear() {
        blockingRoomCall { dao.clear() }
        mutableStores.value = emptyList()
    }

    private fun loadStores(): List<Store> {
        return blockingRoomCall { dao.getAll().map { it.toDomain() } }
    }
}
