package pt.jvp.basket.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import org.koin.androidx.compose.koinViewModel

import pt.jvp.basket.presentation.list.ShoppingListRoute
import pt.jvp.basket.presentation.stores.StoresRoute

@Composable
fun BasketApp(
    modifier: Modifier = Modifier,
    viewModel: AppViewModel = koinViewModel(),
) {
    val destination by viewModel.destination.collectAsStateWithLifecycle()

    BackHandler(enabled = destination is AppDestination.Stores) {
        viewModel.onIntent(AppIntent.Back)
    }

    when (destination) {
        AppDestination.ShoppingList -> {
            ShoppingListRoute(
                onManageStores = { viewModel.onIntent(AppIntent.OpenStores) },
                modifier = modifier,
            )
        }
        AppDestination.Stores -> {
            StoresRoute(
                onBack = { viewModel.onIntent(AppIntent.Back) },
                modifier = modifier,
            )
        }
    }
}
