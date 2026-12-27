package pt.jvp.basket.presentation.list

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import org.koin.androidx.compose.koinViewModel

import pt.jvp.basket.presentation.list.ui.ShoppingListScreen

@Composable
fun ShoppingListRoute(
    onManageStores: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ShoppingListViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ShoppingListScreen(
        state = state,
        onIntent = { intent ->
            if (intent is ShoppingListIntent.ManageStoresClicked) {
                onManageStores()
            } else {
                viewModel.onIntent(intent)
            }
        },
        modifier = modifier,
    )
}
