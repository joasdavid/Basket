package pt.jvp.basket.presentation

import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AppViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun openStoresAndBack_switchTheDestination() {
        val viewModel = AppViewModel()

        assertEquals(AppDestination.ShoppingList, viewModel.destination.value)

        viewModel.onIntent(AppIntent.OpenStores)
        assertEquals(AppDestination.Stores, viewModel.destination.value)

        viewModel.onIntent(AppIntent.Back)
        assertEquals(AppDestination.ShoppingList, viewModel.destination.value)
    }
}
