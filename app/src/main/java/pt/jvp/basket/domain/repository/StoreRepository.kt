package pt.jvp.basket.domain.repository

import kotlinx.coroutines.flow.StateFlow
import pt.jvp.basket.domain.model.Store

interface StoreRepository {
    val stores: StateFlow<List<Store>>

    fun add(store: Store)

    fun update(store: Store): Boolean

    fun remove(id: String): Boolean

    fun clear()
}
