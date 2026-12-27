package pt.jvp.basket.presentation.stores.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

import pt.jvp.basket.R
import pt.jvp.basket.ShoppingListTestTags
import pt.jvp.basket.domain.model.Store
import pt.jvp.basket.presentation.stores.StoresIntent
import pt.jvp.basket.presentation.stores.StoresUiState
import pt.jvp.basket.ui.theme.BasketTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoresScreen(
    state: StoresUiState,
    onIntent: (StoresIntent) -> Unit,
    isStoreNameTaken: (name: String, exceptId: String?) -> Boolean,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.stores_title)) },
                navigationIcon = {
                    IconButton(
                        onClick = { onIntent(StoresIntent.BackClicked) },
                        modifier = Modifier.testTag(ShoppingListTestTags.STORES_BACK),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onIntent(StoresIntent.AddStoreClicked) },
                modifier = Modifier.testTag(ShoppingListTestTags.ADD_STORE),
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = stringResource(R.string.add_store),
                )
            }
        },
    ) { innerPadding ->
        if (state.stores.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.empty_stores),
                    modifier = Modifier.testTag(ShoppingListTestTags.EMPTY_STORES),
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                items(state.stores, key = { it.id }) { store ->
                    StoreRow(
                        store = store,
                        onStoreClick = { onIntent(StoresIntent.StoreClicked(store)) },
                        onDeleteRequest = { onIntent(StoresIntent.DeleteRequested(store)) },
                    )
                }
            }
        }
    }

    if (state.isCreateDialogVisible) {
        CreateStoreDialog(
            isNameTaken = { name -> isStoreNameTaken(name, null) },
            onConfirm = { name -> onIntent(StoresIntent.CreateStoreConfirmed(name)) },
            onDismiss = { onIntent(StoresIntent.CreateStoreDismissed) },
        )
    }

    state.storeBeingEdited?.let { store ->
        EditStoreDialog(
            store = store,
            isNameTaken = { name -> isStoreNameTaken(name, store.id) },
            onConfirm = { name -> onIntent(StoresIntent.EditStoreConfirmed(name)) },
            onDismiss = { onIntent(StoresIntent.EditStoreDismissed) },
        )
    }

    state.storePendingDeletion?.let {
        DeleteStoreDialog(
            onConfirm = { onIntent(StoresIntent.DeleteConfirmed) },
            onDismiss = { onIntent(StoresIntent.DeleteDismissed) },
        )
    }
}

@Suppress("DEPRECATION")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StoreRow(
    store: Store,
    onStoreClick: () -> Unit,
    onDeleteRequest: () -> Unit,
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDeleteRequest()
                false
            } else {
                value == SwipeToDismissBoxValue.Settled
            }
        },
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = stringResource(R.string.delete_store),
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        },
    ) {
        ListItem(
            modifier = Modifier
                .fillMaxWidth()
                .testTag(ShoppingListTestTags.STORE_ROW)
                .clickable(onClick = onStoreClick),
            headlineContent = {
                Text(
                    text = store.name,
                    modifier = Modifier.testTag(ShoppingListTestTags.STORE_NAME),
                )
            },
        )
    }
}

@Preview(showBackground = true)
@Composable
fun StoresScreenPreview() {
    BasketTheme {
        StoresScreen(
            state = StoresUiState(),
            onIntent = {},
            isStoreNameTaken = { _, _ -> false },
        )
    }
}
