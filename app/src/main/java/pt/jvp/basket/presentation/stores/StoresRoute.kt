package pt.jvp.basket.presentation.stores

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import org.koin.androidx.compose.koinViewModel

import pt.jvp.basket.presentation.stores.ui.StoresScreen

@Composable
fun StoresRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: StoresViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    StoresScreen(
        state = state,
        onIntent = { intent ->
            if (intent is StoresIntent.BackClicked) {
                onBack()
            } else {
                viewModel.onIntent(intent)
            }
        },
        isStoreNameTaken = viewModel::isStoreNameTaken,
        modifier = modifier,
    )
}
