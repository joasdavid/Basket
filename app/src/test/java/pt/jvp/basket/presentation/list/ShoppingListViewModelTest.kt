package pt.jvp.basket.presentation.list

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import pt.jvp.basket.data.InMemoryShoppingItemRepository
import pt.jvp.basket.data.InMemoryStoreRepository
import pt.jvp.basket.domain.ShoppingList
import pt.jvp.basket.domain.model.StoreListFilter
import pt.jvp.basket.presentation.MainDispatcherRule

class ShoppingListViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var shoppingList: ShoppingList
    private lateinit var viewModel: ShoppingListViewModel

    @Before
    fun setUp() {
        val itemRepository = InMemoryShoppingItemRepository()
        val storeRepository = InMemoryStoreRepository()
        shoppingList = ShoppingList(itemRepository, storeRepository)
        viewModel = ShoppingListViewModel(shoppingList, itemRepository, storeRepository)
    }

    @Test
    fun createItem_addsItToTheVisibleListAndClosesTheDialog() {
        viewModel.onIntent(ShoppingListIntent.AddItemClicked)
        assertTrue(viewModel.uiState.value.isCreateDialogVisible)

        viewModel.onIntent(ShoppingListIntent.CreateItemConfirmed("Leite", "2", null))

        val state = viewModel.uiState.value
        assertFalse(state.isCreateDialogVisible)
        assertEquals(listOf("Leite"), state.items.map { it.name })
        assertEquals("2", state.items.single().quantity)
        assertFalse(state.isUnfilteredListEmpty)
    }

    @Test
    fun editAndPurchaseAndDelete_updateTheList() {
        viewModel.onIntent(ShoppingListIntent.CreateItemConfirmed("Leite", "", null))
        val item = viewModel.uiState.value.items.single()

        viewModel.onIntent(ShoppingListIntent.ItemClicked(item))
        viewModel.onIntent(ShoppingListIntent.EditItemConfirmed("Pão", "3", null))
        assertEquals("Pão", viewModel.uiState.value.items.single().name)
        assertNull(viewModel.uiState.value.itemBeingEdited)

        val edited = viewModel.uiState.value.items.single()
        viewModel.onIntent(ShoppingListIntent.PurchasedChanged(edited, true))
        assertTrue(viewModel.uiState.value.items.single().isPurchased)

        viewModel.onIntent(ShoppingListIntent.DeleteRequested(edited))
        viewModel.onIntent(ShoppingListIntent.DeleteConfirmed)
        assertTrue(viewModel.uiState.value.items.isEmpty())
        assertTrue(viewModel.uiState.value.isUnfilteredListEmpty)
    }

    @Test
    fun storeFilter_showsOnlyMatchingItems() {
        val continente = shoppingList.addStore("Continente")!!
        shoppingList.addItem("Leite", storeId = continente.id)
        shoppingList.addItem("Pão")

        viewModel.onIntent(ShoppingListIntent.StoreFilterSelected(StoreListFilter.ByStore(continente.id)))

        assertEquals(listOf("Leite"), viewModel.uiState.value.items.map { it.name })
        assertTrue(viewModel.uiState.value.hasItemsWithoutStore)
    }

    @Test
    fun itemMoved_reordersTheVisibleListAndKeepsTheNewOrder() {
        shoppingList.addItem("Leite")
        shoppingList.addItem("Pão")
        shoppingList.addItem("Ovos")

        viewModel.onIntent(ShoppingListIntent.ItemMoved(fromIndex = 0, toIndex = 2))

        assertEquals(listOf("Pão", "Ovos", "Leite"), viewModel.uiState.value.items.map { it.name })
        assertEquals(listOf("Pão", "Ovos", "Leite"), shoppingList.items.map { it.name })
    }

    @Test
    fun itemMoved_reordersOnlyTheFilteredItems() {
        val continente = shoppingList.addStore("Continente")!!
        val mercadona = shoppingList.addStore("Mercadona")!!
        shoppingList.addItem("Leite", storeId = continente.id)
        shoppingList.addItem("Pão", storeId = mercadona.id)
        shoppingList.addItem("Ovos", storeId = continente.id)
        viewModel.onIntent(ShoppingListIntent.StoreFilterSelected(StoreListFilter.ByStore(continente.id)))

        viewModel.onIntent(ShoppingListIntent.ItemMoved(fromIndex = 0, toIndex = 1))

        assertEquals(listOf("Ovos", "Leite"), viewModel.uiState.value.items.map { it.name })
        assertEquals(listOf("Ovos", "Pão", "Leite"), shoppingList.items.map { it.name })
    }

    @Test
    fun deletingTheSelectedStore_resetsTheFilterToAll() {
        val continente = shoppingList.addStore("Continente")!!
        shoppingList.addItem("Leite", storeId = continente.id)
        viewModel.onIntent(ShoppingListIntent.StoreFilterSelected(StoreListFilter.ByStore(continente.id)))

        shoppingList.removeStore(continente.id)

        val state = viewModel.uiState.value
        assertEquals(StoreListFilter.All, state.storeFilter)
        assertEquals(listOf("Leite"), state.items.map { it.name })
        assertNull(state.items.single().storeId)
    }
}
