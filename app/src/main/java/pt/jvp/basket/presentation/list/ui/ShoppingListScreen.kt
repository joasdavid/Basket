package pt.jvp.basket.presentation.list.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

import pt.jvp.basket.R
import pt.jvp.basket.ShoppingListTestTags
import pt.jvp.basket.domain.model.ShoppingItem
import pt.jvp.basket.domain.model.Store
import pt.jvp.basket.domain.model.StoreListFilter
import pt.jvp.basket.presentation.list.ShoppingListIntent
import pt.jvp.basket.presentation.list.ShoppingListUiState
import pt.jvp.basket.ui.theme.BasketTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingListScreen(
    state: ShoppingListUiState,
    onIntent: (ShoppingListIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.shopping_list_title)) },
                actions = {
                    TextButton(
                        onClick = { onIntent(ShoppingListIntent.ManageStoresClicked) },
                        modifier = Modifier.testTag(ShoppingListTestTags.MANAGE_STORES),
                    ) {
                        Text(text = stringResource(R.string.manage_stores))
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onIntent(ShoppingListIntent.AddItemClicked) },
                modifier = Modifier.testTag(ShoppingListTestTags.ADD_ITEM),
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = stringResource(R.string.add_item),
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (state.stores.isNotEmpty()) {
                StoreFilterBar(
                    stores = state.stores,
                    storeFilter = state.storeFilter,
                    hasItemsWithoutStore = state.hasItemsWithoutStore,
                    onStoreFilterSelected = { filter ->
                        onIntent(ShoppingListIntent.StoreFilterSelected(filter))
                    },
                )
            }
            if (state.items.isEmpty()) {
                val emptyMessage = when {
                    state.isUnfilteredListEmpty -> stringResource(R.string.empty_shopping_list)
                    state.storeFilter is StoreListFilter.WithoutStore -> {
                        stringResource(R.string.empty_filtered_without_store)
                    }
                    else -> stringResource(R.string.empty_filtered_shopping_list)
                }
                val emptyTag = if (state.isUnfilteredListEmpty) {
                    ShoppingListTestTags.EMPTY_STATE
                } else {
                    ShoppingListTestTags.EMPTY_FILTERED_STATE
                }
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = emptyMessage,
                        modifier = Modifier.testTag(emptyTag),
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(state.items, key = { it.id }) { item ->
                        ShoppingListRow(
                            item = item,
                            storeName = state.stores.firstOrNull { it.id == item.storeId }?.name,
                            onItemClick = { onIntent(ShoppingListIntent.ItemClicked(item)) },
                            onPurchasedChange = { purchased ->
                                onIntent(ShoppingListIntent.PurchasedChanged(item, purchased))
                            },
                            onDeleteRequest = { onIntent(ShoppingListIntent.DeleteRequested(item)) },
                        )
                    }
                }
            }
        }
    }

    if (state.isCreateDialogVisible) {
        CreateItemDialog(
            stores = state.stores,
            onConfirm = { name, quantity, storeId ->
                onIntent(ShoppingListIntent.CreateItemConfirmed(name, quantity, storeId))
            },
            onDismiss = { onIntent(ShoppingListIntent.CreateItemDismissed) },
        )
    }

    state.itemBeingEdited?.let { item ->
        EditItemDialog(
            item = item,
            stores = state.stores,
            onConfirm = { name, quantity, storeId ->
                onIntent(ShoppingListIntent.EditItemConfirmed(name, quantity, storeId))
            },
            onDismiss = { onIntent(ShoppingListIntent.EditItemDismissed) },
        )
    }

    state.itemPendingDeletion?.let {
        DeleteItemDialog(
            onConfirm = { onIntent(ShoppingListIntent.DeleteConfirmed) },
            onDismiss = { onIntent(ShoppingListIntent.DeleteDismissed) },
        )
    }
}

@Composable
private fun StoreFilterBar(
    stores: List<Store>,
    storeFilter: StoreListFilter,
    hasItemsWithoutStore: Boolean,
    onStoreFilterSelected: (StoreListFilter) -> Unit,
) {
    val filterDescription = stringResource(R.string.filter_by_store)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag(ShoppingListTestTags.STORE_FILTER)
            .semantics { contentDescription = filterDescription },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = storeFilter is StoreListFilter.All,
            onClick = { onStoreFilterSelected(StoreListFilter.All) },
            label = { Text(text = stringResource(R.string.filter_all_stores)) },
            modifier = Modifier.testTag(ShoppingListTestTags.STORE_FILTER_ALL),
        )
        stores.forEach { store ->
            FilterChip(
                selected = storeFilter == StoreListFilter.ByStore(store.id),
                onClick = { onStoreFilterSelected(StoreListFilter.ByStore(store.id)) },
                label = { Text(text = store.name) },
                modifier = Modifier.testTag(ShoppingListTestTags.storeFilter(store.id)),
            )
        }
        if (hasItemsWithoutStore) {
            FilterChip(
                selected = storeFilter is StoreListFilter.WithoutStore,
                onClick = { onStoreFilterSelected(StoreListFilter.WithoutStore) },
                label = { Text(text = stringResource(R.string.no_store)) },
                modifier = Modifier.testTag(ShoppingListTestTags.STORE_FILTER_NONE),
            )
        }
    }
}

@Suppress("DEPRECATION")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShoppingListRow(
    item: ShoppingItem,
    storeName: String?,
    onItemClick: () -> Unit,
    onPurchasedChange: (Boolean) -> Unit,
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
    val purchasedDescription = stringResource(
        if (item.isPurchased) {
            R.string.mark_item_not_purchased
        } else {
            R.string.mark_item_purchased
        }
    )
    val textDecoration = if (item.isPurchased) {
        TextDecoration.LineThrough
    } else {
        TextDecoration.None
    }
    val hasSupportingContent = item.quantity != null || storeName != null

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
                    contentDescription = stringResource(R.string.delete_item),
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        },
    ) {
        ListItem(
            modifier = Modifier
                .fillMaxWidth()
                .testTag(ShoppingListTestTags.ITEM_ROW)
                .clickable(onClick = onItemClick),
            leadingContent = {
                Checkbox(
                    checked = item.isPurchased,
                    onCheckedChange = onPurchasedChange,
                    modifier = Modifier
                        .testTag(ShoppingListTestTags.ITEM_PURCHASED)
                        .semantics { contentDescription = purchasedDescription },
                )
            },
            headlineContent = {
                Text(
                    text = item.name,
                    textDecoration = textDecoration,
                    modifier = Modifier.testTag(ShoppingListTestTags.ITEM_NAME),
                )
            },
            supportingContent = if (hasSupportingContent) {
                {
                    Column {
                        item.quantity?.let { quantity ->
                            Text(
                                text = quantity,
                                textDecoration = textDecoration,
                                modifier = Modifier.testTag(ShoppingListTestTags.ITEM_QUANTITY),
                            )
                        }
                        storeName?.let { name ->
                            Text(
                                text = name,
                                textDecoration = textDecoration,
                                modifier = Modifier.testTag(ShoppingListTestTags.ITEM_STORE),
                            )
                        }
                    }
                }
            } else {
                null
            },
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ShoppingListScreenPreview() {
    BasketTheme {
        ShoppingListScreen(
            state = ShoppingListUiState(),
            onIntent = {},
        )
    }
}
