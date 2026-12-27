package pt.jvp.basket.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import pt.jvp.basket.data.InMemoryShoppingItemRepository
import pt.jvp.basket.data.InMemoryStoreRepository
import pt.jvp.basket.domain.model.StoreListFilter

class ShoppingListTest {
    private lateinit var shoppingList: ShoppingList

    @Before
    fun setUp() {
        shoppingList = ShoppingList(
            itemRepository = InMemoryShoppingItemRepository(),
            storeRepository = InMemoryStoreRepository(),
        )
    }

    @Test
    fun addItem_appendsAtTheEnd() {
        shoppingList.addItem("Leite")
        shoppingList.addItem("Pão")

        assertEquals(listOf("Leite", "Pão"), shoppingList.items.map { it.name })
        assertEquals(listOf(0, 1), shoppingList.items.map { it.order })
    }

    @Test
    fun addItem_allowsDuplicateNamesWithDistinctIds() {
        val first = shoppingList.addItem("Leite")
        val second = shoppingList.addItem("Leite")

        assertNotNull(first)
        assertNotNull(second)
        assertEquals(2, shoppingList.items.size)
        assertEquals(listOf("Leite", "Leite"), shoppingList.items.map { it.name })
        assertNotEquals(first!!.id, second!!.id)
    }

    @Test
    fun addItem_keepsOptionalQuantityAndOmitsBlankQuantity() {
        shoppingList.addItem("Leite", "2")
        shoppingList.addItem("Pão", "  ")
        shoppingList.addItem("Ovos")

        assertEquals("2", shoppingList.items[0].quantity)
        assertNull(shoppingList.items[1].quantity)
        assertNull(shoppingList.items[2].quantity)
    }

    @Test
    fun addItem_rejectsBlankName() {
        val added = shoppingList.addItem("   ")

        assertNull(added)
        assertTrue(shoppingList.items.isEmpty())
    }

    @Test
    fun updateItem_editsNameAndQuantityAndKeepsIdAndPurchasedFlag() {
        val item = shoppingList.addItem("Leite", "1")!!
        shoppingList.setPurchased(item.id, true)

        val updated = shoppingList.updateItem(item.id, "  Pão  ", "  3  ")

        assertNotNull(updated)
        assertEquals(item.id, updated!!.id)
        assertEquals("Pão", updated.name)
        assertEquals("3", updated.quantity)
        assertTrue(updated.isPurchased)
        assertEquals(updated, shoppingList.items.single())
    }

    @Test
    fun updateItem_storesBlankQuantityAsNull() {
        val item = shoppingList.addItem("Leite", "2")!!

        val updated = shoppingList.updateItem(item.id, "Leite", "   ")

        assertNotNull(updated)
        assertNull(updated!!.quantity)
        assertNull(shoppingList.items.single().quantity)
    }

    @Test
    fun updateItem_rejectsBlankName() {
        val item = shoppingList.addItem("Leite", "2")!!

        val updated = shoppingList.updateItem(item.id, "   ", "3")

        assertNull(updated)
        assertEquals("Leite", shoppingList.items.single().name)
        assertEquals("2", shoppingList.items.single().quantity)
    }

    @Test
    fun removeItem_deletesOnlyThatItemAndKeepsRemainingOrder() {
        val milk = shoppingList.addItem("Leite")!!
        shoppingList.addItem("Pão")
        shoppingList.addItem("Ovos")

        val removed = shoppingList.removeItem(milk.id)

        assertTrue(removed)
        assertEquals(listOf("Pão", "Ovos"), shoppingList.items.map { it.name })
    }

    @Test
    fun setPurchased_marksAndUnmarksItem() {
        val item = shoppingList.addItem("Leite")!!

        val purchased = shoppingList.setPurchased(item.id, true)
        assertNotNull(purchased)
        assertTrue(purchased!!.isPurchased)
        assertTrue(shoppingList.items.single().isPurchased)

        val unpurchased = shoppingList.togglePurchased(item.id)
        assertNotNull(unpurchased)
        assertFalse(unpurchased!!.isPurchased)
        assertFalse(shoppingList.items.single().isPurchased)
    }

    @Test
    fun addStore_appendsUniqueTrimmedNames() {
        val continente = shoppingList.addStore("  Continente  ")
        val mercadona = shoppingList.addStore("Mercadona")

        assertNotNull(continente)
        assertNotNull(mercadona)
        assertEquals("Continente", continente!!.name)
        assertEquals(listOf("Continente", "Mercadona"), shoppingList.stores.map { it.name })
        assertNotEquals(continente.id, mercadona!!.id)
    }

    @Test
    fun addStore_rejectsBlankAndDuplicateNames() {
        shoppingList.addStore("Continente")

        assertNull(shoppingList.addStore("   "))
        assertNull(shoppingList.addStore("Continente"))
        assertNull(shoppingList.addStore("continente"))
        assertEquals(1, shoppingList.stores.size)
    }

    @Test
    fun updateStore_renamesWhenTheNewNameIsFree() {
        val store = shoppingList.addStore("Continente")!!

        val updated = shoppingList.updateStore(store.id, "  Pingo Doce  ")

        assertNotNull(updated)
        assertEquals(store.id, updated!!.id)
        assertEquals("Pingo Doce", updated.name)
        assertEquals("Pingo Doce", shoppingList.stores.single().name)
    }

    @Test
    fun updateStore_rejectsBlankAndDuplicateNames() {
        val continente = shoppingList.addStore("Continente")!!
        shoppingList.addStore("Mercadona")

        assertNull(shoppingList.updateStore(continente.id, "   "))
        assertNull(shoppingList.updateStore(continente.id, "Mercadona"))
        assertNull(shoppingList.updateStore(continente.id, "mercadona"))
        assertEquals("Continente", shoppingList.stores.first().name)
    }

    @Test
    fun addItem_keepsStoreWhenItExists() {
        val store = shoppingList.addStore("Continente")!!

        val withStore = shoppingList.addItem("Leite", storeId = store.id)
        val withoutStore = shoppingList.addItem("Pão")
        val unknownStore = shoppingList.addItem("Ovos", storeId = "missing")

        assertEquals(store.id, withStore!!.storeId)
        assertNull(withoutStore!!.storeId)
        assertNull(unknownStore!!.storeId)
    }

    @Test
    fun updateItem_canAssignAndClearTheStore() {
        val store = shoppingList.addStore("Continente")!!
        val item = shoppingList.addItem("Leite")!!

        val assigned = shoppingList.updateItem(item.id, "Leite", storeId = store.id)
        assertEquals(store.id, assigned!!.storeId)

        val cleared = shoppingList.updateItem(item.id, "Leite", storeId = null)
        assertNull(cleared!!.storeId)
    }

    @Test
    fun removeStore_keepsItemsAndClearsTheirStore() {
        val continente = shoppingList.addStore("Continente")!!
        val mercadona = shoppingList.addStore("Mercadona")!!
        shoppingList.addItem("Leite", storeId = continente.id)
        shoppingList.addItem("Pão", storeId = mercadona.id)
        shoppingList.addItem("Ovos")

        val removed = shoppingList.removeStore(continente.id)

        assertTrue(removed)
        assertEquals(listOf("Mercadona"), shoppingList.stores.map { it.name })
        assertEquals(listOf("Leite", "Pão", "Ovos"), shoppingList.items.map { it.name })
        assertNull(shoppingList.items[0].storeId)
        assertEquals(mercadona.id, shoppingList.items[1].storeId)
        assertNull(shoppingList.items[2].storeId)
    }

    @Test
    fun itemsMatching_returnsAllItemsWhenNoStoreIsSelected() {
        val continente = shoppingList.addStore("Continente")!!
        shoppingList.addItem("Leite", storeId = continente.id)
        shoppingList.addItem("Pão")

        assertEquals(
            listOf("Leite", "Pão"),
            shoppingList.itemsMatching(StoreListFilter.All).map { it.name },
        )
    }

    @Test
    fun itemsMatching_returnsOnlyItemsOfTheSelectedStoreInOriginalOrder() {
        val continente = shoppingList.addStore("Continente")!!
        val mercadona = shoppingList.addStore("Mercadona")!!
        shoppingList.addItem("Leite", storeId = continente.id)
        shoppingList.addItem("Pão", storeId = mercadona.id)
        shoppingList.addItem("Ovos", storeId = continente.id)
        shoppingList.addItem("Azeite")

        assertEquals(
            listOf("Leite", "Ovos"),
            shoppingList.itemsMatching(StoreListFilter.ByStore(continente.id)).map { it.name },
        )
        assertEquals(
            listOf("Pão"),
            shoppingList.itemsMatching(StoreListFilter.ByStore(mercadona.id)).map { it.name },
        )
    }

    @Test
    fun itemsMatching_returnsEmptyWhenTheStoreHasNoItems() {
        val continente = shoppingList.addStore("Continente")!!
        shoppingList.addItem("Pão")

        assertTrue(shoppingList.itemsMatching(StoreListFilter.ByStore(continente.id)).isEmpty())
        assertEquals(listOf("Pão"), shoppingList.items.map { it.name })
    }

    @Test
    fun itemsMatching_returnsOnlyItemsWithoutAStore() {
        val continente = shoppingList.addStore("Continente")!!
        shoppingList.addItem("Leite", storeId = continente.id)
        shoppingList.addItem("Pão")
        shoppingList.addItem("Ovos")

        assertEquals(
            listOf("Pão", "Ovos"),
            shoppingList.itemsMatching(StoreListFilter.WithoutStore).map { it.name },
        )
        assertTrue(shoppingList.hasItemsWithoutStore())
    }

    @Test
    fun moveItem_reordersTheFullListAndKeepsTheNewOrder() {
        shoppingList.addItem("Leite")
        shoppingList.addItem("Pão")
        shoppingList.addItem("Ovos")

        val moved = shoppingList.moveItem(fromIndex = 0, toIndex = 2)

        assertTrue(moved)
        assertEquals(listOf("Pão", "Ovos", "Leite"), shoppingList.items.map { it.name })
        assertEquals(listOf(0, 1, 2), shoppingList.items.map { it.order })
    }

    @Test
    fun moveItem_canMoveAnItemTowardsTheStart() {
        shoppingList.addItem("Leite")
        shoppingList.addItem("Pão")
        shoppingList.addItem("Ovos")

        val moved = shoppingList.moveItem(fromIndex = 2, toIndex = 0)

        assertTrue(moved)
        assertEquals(listOf("Ovos", "Leite", "Pão"), shoppingList.items.map { it.name })
    }

    @Test
    fun moveItem_keepsHiddenItemsInPlaceWhenAFilterIsActive() {
        val continente = shoppingList.addStore("Continente")!!
        val mercadona = shoppingList.addStore("Mercadona")!!
        shoppingList.addItem("Leite", storeId = continente.id)
        shoppingList.addItem("Pão", storeId = mercadona.id)
        shoppingList.addItem("Ovos", storeId = continente.id)
        shoppingList.addItem("Azeite")

        val moved = shoppingList.moveItem(
            fromIndex = 0,
            toIndex = 1,
            filter = StoreListFilter.ByStore(continente.id),
        )

        assertTrue(moved)
        assertEquals(listOf("Ovos", "Pão", "Leite", "Azeite"), shoppingList.items.map { it.name })
        assertEquals(listOf(0, 1, 2, 3), shoppingList.items.map { it.order })
        assertEquals(0, shoppingList.items.first { it.name == "Ovos" }.order)
        assertEquals(1, shoppingList.items.first { it.name == "Pão" }.order)
        assertEquals(2, shoppingList.items.first { it.name == "Leite" }.order)
        assertEquals(
            listOf("Ovos", "Leite"),
            shoppingList.itemsMatching(StoreListFilter.ByStore(continente.id)).map { it.name },
        )
    }

    @Test
    fun moveItem_rejectsIndexesOutsideTheVisibleList() {
        shoppingList.addItem("Leite")
        shoppingList.addItem("Pão")

        assertFalse(shoppingList.moveItem(fromIndex = 0, toIndex = 4))
        assertFalse(shoppingList.moveItem(fromIndex = -1, toIndex = 0))
        assertEquals(listOf("Leite", "Pão"), shoppingList.items.map { it.name })
    }

    @Test
    fun moveItem_leavesTheListUnchangedWhenTheItemStaysInPlace() {
        shoppingList.addItem("Leite")
        shoppingList.addItem("Pão")

        assertTrue(shoppingList.moveItem(fromIndex = 1, toIndex = 1))
        assertEquals(listOf("Leite", "Pão"), shoppingList.items.map { it.name })
    }

    @Test
    fun hasItemsWithoutStore_isFalseWhenEveryItemHasAStore() {
        val continente = shoppingList.addStore("Continente")!!
        shoppingList.addItem("Leite", storeId = continente.id)

        assertFalse(shoppingList.hasItemsWithoutStore())
        assertTrue(shoppingList.itemsMatching(StoreListFilter.WithoutStore).isEmpty())
    }
}
