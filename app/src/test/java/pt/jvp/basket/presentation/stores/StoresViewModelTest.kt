package pt.jvp.basket.presentation.stores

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
import pt.jvp.basket.presentation.MainDispatcherRule

class StoresViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var shoppingList: ShoppingList
    private lateinit var viewModel: StoresViewModel

    @Before
    fun setUp() {
        val itemRepository = InMemoryShoppingItemRepository()
        val storeRepository = InMemoryStoreRepository()
        shoppingList = ShoppingList(itemRepository, storeRepository)
        viewModel = StoresViewModel(shoppingList, storeRepository)
    }

    @Test
    fun createStore_addsItAndClosesTheDialog() {
        viewModel.onIntent(StoresIntent.AddStoreClicked)
        assertTrue(viewModel.uiState.value.isCreateDialogVisible)

        viewModel.onIntent(StoresIntent.CreateStoreConfirmed("  Continente  "))

        val state = viewModel.uiState.value
        assertFalse(state.isCreateDialogVisible)
        assertEquals(listOf("Continente"), state.stores.map { it.name })
    }

    @Test
    fun duplicateStoreName_isReportedWithoutCreatingAnotherStore() {
        viewModel.onIntent(StoresIntent.CreateStoreConfirmed("Continente"))

        assertTrue(viewModel.isStoreNameTaken("continente"))
        viewModel.onIntent(StoresIntent.CreateStoreConfirmed("continente"))

        assertEquals(1, viewModel.uiState.value.stores.size)
    }

    @Test
    fun editAndDeleteStore_updateTheListAndClearItemStores() {
        viewModel.onIntent(StoresIntent.CreateStoreConfirmed("Continente"))
        val store = viewModel.uiState.value.stores.single()
        shoppingList.addItem("Leite", storeId = store.id)

        viewModel.onIntent(StoresIntent.StoreClicked(store))
        viewModel.onIntent(StoresIntent.EditStoreConfirmed("Mercadona"))
        assertEquals("Mercadona", viewModel.uiState.value.stores.single().name)
        assertNull(viewModel.uiState.value.storeBeingEdited)

        val renamed = viewModel.uiState.value.stores.single()
        viewModel.onIntent(StoresIntent.DeleteRequested(renamed))
        viewModel.onIntent(StoresIntent.DeleteConfirmed)

        assertTrue(viewModel.uiState.value.stores.isEmpty())
        assertEquals("Leite", shoppingList.items.single().name)
        assertNull(shoppingList.items.single().storeId)
    }
}
