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
}
