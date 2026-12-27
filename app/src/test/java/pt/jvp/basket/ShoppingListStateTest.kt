package pt.jvp.basket

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ShoppingListStateTest {

    @Test
    fun addItem_appendsAtTheEnd() {
        val state = ShoppingListState()

        state.addItem("Leite")
        state.addItem("Pão")

        assertEquals(listOf("Leite", "Pão"), state.items.map { it.name })
    }

    @Test
    fun addItem_allowsDuplicateNamesWithDistinctIds() {
        val state = ShoppingListState()

        val first = state.addItem("Leite")
        val second = state.addItem("Leite")

        assertNotNull(first)
        assertNotNull(second)
        assertEquals(2, state.items.size)
        assertEquals(listOf("Leite", "Leite"), state.items.map { it.name })
        assertNotEquals(first!!.id, second!!.id)
    }

    @Test
    fun addItem_keepsOptionalQuantityAndOmitsBlankQuantity() {
        val state = ShoppingListState()

        state.addItem("Leite", "2")
        state.addItem("Pão", "  ")
        state.addItem("Ovos")

        assertEquals("2", state.items[0].quantity)
        assertNull(state.items[1].quantity)
        assertNull(state.items[2].quantity)
    }

    @Test
    fun addItem_rejectsBlankName() {
        val state = ShoppingListState()

        val added = state.addItem("   ")

        assertNull(added)
        assertTrue(state.items.isEmpty())
    }

    @Test
    fun updateItem_editsNameAndQuantityAndKeepsIdAndPurchasedFlag() {
        val state = ShoppingListState()
        val item = state.addItem("Leite", "1")!!
        state.setPurchased(item.id, true)

        val updated = state.updateItem(item.id, "  Pão  ", "  3  ")

        assertNotNull(updated)
        assertEquals(item.id, updated!!.id)
        assertEquals("Pão", updated.name)
        assertEquals("3", updated.quantity)
        assertTrue(updated.isPurchased)
        assertEquals(updated, state.items.single())
    }

    @Test
    fun updateItem_storesBlankQuantityAsNull() {
        val state = ShoppingListState()
        val item = state.addItem("Leite", "2")!!

        val updated = state.updateItem(item.id, "Leite", "   ")

        assertNotNull(updated)
        assertNull(updated!!.quantity)
        assertNull(state.items.single().quantity)
    }

    @Test
    fun updateItem_rejectsBlankName() {
        val state = ShoppingListState()
        val item = state.addItem("Leite", "2")!!

        val updated = state.updateItem(item.id, "   ", "3")

        assertNull(updated)
        assertEquals("Leite", state.items.single().name)
        assertEquals("2", state.items.single().quantity)
    }

    @Test
    fun removeItem_deletesOnlyThatItemAndKeepsRemainingOrder() {
        val state = ShoppingListState()
        val milk = state.addItem("Leite")!!
        state.addItem("Pão")
        state.addItem("Ovos")

        val removed = state.removeItem(milk.id)

        assertTrue(removed)
        assertEquals(listOf("Pão", "Ovos"), state.items.map { it.name })
    }

    @Test
    fun setPurchased_marksAndUnmarksItem() {
        val state = ShoppingListState()
        val item = state.addItem("Leite")!!

        val purchased = state.setPurchased(item.id, true)
        assertNotNull(purchased)
        assertTrue(purchased!!.isPurchased)
        assertTrue(state.items.single().isPurchased)

        val unpurchased = state.togglePurchased(item.id)
        assertNotNull(unpurchased)
        assertFalse(unpurchased!!.isPurchased)
        assertFalse(state.items.single().isPurchased)
    }

    @Test
    fun addStore_appendsUniqueTrimmedNames() {
        val state = ShoppingListState()

        val continente = state.addStore("  Continente  ")
        val mercadona = state.addStore("Mercadona")

        assertNotNull(continente)
        assertNotNull(mercadona)
        assertEquals("Continente", continente!!.name)
        assertEquals(listOf("Continente", "Mercadona"), state.stores.map { it.name })
        assertNotEquals(continente.id, mercadona!!.id)
    }

    @Test
    fun addStore_rejectsBlankAndDuplicateNames() {
        val state = ShoppingListState()
        state.addStore("Continente")

        assertNull(state.addStore("   "))
        assertNull(state.addStore("Continente"))
        assertNull(state.addStore("continente"))
        assertEquals(1, state.stores.size)
    }

    @Test
    fun updateStore_renamesWhenTheNewNameIsFree() {
        val state = ShoppingListState()
        val store = state.addStore("Continente")!!

        val updated = state.updateStore(store.id, "  Pingo Doce  ")

        assertNotNull(updated)
        assertEquals(store.id, updated!!.id)
        assertEquals("Pingo Doce", updated.name)
        assertEquals("Pingo Doce", state.stores.single().name)
    }

    @Test
    fun updateStore_rejectsBlankAndDuplicateNames() {
        val state = ShoppingListState()
        val continente = state.addStore("Continente")!!
        state.addStore("Mercadona")

        assertNull(state.updateStore(continente.id, "   "))
        assertNull(state.updateStore(continente.id, "Mercadona"))
        assertNull(state.updateStore(continente.id, "mercadona"))
        assertEquals("Continente", state.stores.first().name)
    }

    @Test
    fun addItem_keepsStoreWhenItExists() {
        val state = ShoppingListState()
        val store = state.addStore("Continente")!!

        val withStore = state.addItem("Leite", storeId = store.id)
        val withoutStore = state.addItem("Pão")
        val unknownStore = state.addItem("Ovos", storeId = "missing")

        assertEquals(store.id, withStore!!.storeId)
        assertNull(withoutStore!!.storeId)
        assertNull(unknownStore!!.storeId)
    }

    @Test
    fun updateItem_canAssignAndClearTheStore() {
        val state = ShoppingListState()
        val store = state.addStore("Continente")!!
        val item = state.addItem("Leite")!!

        val assigned = state.updateItem(item.id, "Leite", storeId = store.id)
        assertEquals(store.id, assigned!!.storeId)

        val cleared = state.updateItem(item.id, "Leite", storeId = null)
        assertNull(cleared!!.storeId)
    }

    @Test
    fun removeStore_keepsItemsAndClearsTheirStore() {
        val state = ShoppingListState()
        val continente = state.addStore("Continente")!!
        val mercadona = state.addStore("Mercadona")!!
        state.addItem("Leite", storeId = continente.id)
        state.addItem("Pão", storeId = mercadona.id)
        state.addItem("Ovos")

        val removed = state.removeStore(continente.id)

        assertTrue(removed)
        assertEquals(listOf("Mercadona"), state.stores.map { it.name })
        assertEquals(listOf("Leite", "Pão", "Ovos"), state.items.map { it.name })
        assertNull(state.items[0].storeId)
        assertEquals(mercadona.id, state.items[1].storeId)
        assertNull(state.items[2].storeId)
    }

    @Test
    fun itemsMatching_returnsAllItemsWhenNoStoreIsSelected() {
        val state = ShoppingListState()
        val continente = state.addStore("Continente")!!
        state.addItem("Leite", storeId = continente.id)
        state.addItem("Pão")

        assertEquals(listOf("Leite", "Pão"), state.itemsMatching(StoreListFilter.All).map { it.name })
    }

    @Test
    fun itemsMatching_returnsOnlyItemsOfTheSelectedStoreInOriginalOrder() {
        val state = ShoppingListState()
        val continente = state.addStore("Continente")!!
        val mercadona = state.addStore("Mercadona")!!
        state.addItem("Leite", storeId = continente.id)
        state.addItem("Pão", storeId = mercadona.id)
        state.addItem("Ovos", storeId = continente.id)
        state.addItem("Azeite")

        assertEquals(
            listOf("Leite", "Ovos"),
            state.itemsMatching(StoreListFilter.ByStore(continente.id)).map { it.name },
        )
        assertEquals(
            listOf("Pão"),
            state.itemsMatching(StoreListFilter.ByStore(mercadona.id)).map { it.name },
        )
    }

    @Test
    fun itemsMatching_returnsEmptyWhenTheStoreHasNoItems() {
        val state = ShoppingListState()
        val continente = state.addStore("Continente")!!
        state.addItem("Pão")

        assertTrue(state.itemsMatching(StoreListFilter.ByStore(continente.id)).isEmpty())
        assertEquals(listOf("Pão"), state.items.map { it.name })
    }

    @Test
    fun itemsMatching_returnsOnlyItemsWithoutAStore() {
        val state = ShoppingListState()
        val continente = state.addStore("Continente")!!
        state.addItem("Leite", storeId = continente.id)
        state.addItem("Pão")
        state.addItem("Ovos")

        assertEquals(
            listOf("Pão", "Ovos"),
            state.itemsMatching(StoreListFilter.WithoutStore).map { it.name },
        )
        assertTrue(state.hasItemsWithoutStore())
    }

    @Test
    fun hasItemsWithoutStore_isFalseWhenEveryItemHasAStore() {
        val state = ShoppingListState()
        val continente = state.addStore("Continente")!!
        state.addItem("Leite", storeId = continente.id)

        assertFalse(state.hasItemsWithoutStore())
        assertTrue(state.itemsMatching(StoreListFilter.WithoutStore).isEmpty())
    }
}
