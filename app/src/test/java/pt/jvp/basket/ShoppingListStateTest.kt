package pt.jvp.basket

import org.junit.Assert.assertEquals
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
}
