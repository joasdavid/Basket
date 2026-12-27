package pt.jvp.basket

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext
import pt.jvp.basket.data.InMemoryShoppingItemRepository
import pt.jvp.basket.data.InMemoryStoreRepository
import pt.jvp.basket.domain.repository.ShoppingItemRepository
import pt.jvp.basket.domain.repository.StoreRepository

@RunWith(AndroidJUnit4::class)
class ShoppingListScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun resetAppState() {
        val koin = GlobalContext.get()
        (koin.get<ShoppingItemRepository>() as InMemoryShoppingItemRepository).clear()
        (koin.get<StoreRepository>() as InMemoryStoreRepository).clear()
        composeTestRule.waitForIdle()
    }

    @Test
    fun openingList_showsTitleAndEmptyState() {
        composeTestRule.onNodeWithText("Lista de compras").assertIsDisplayed()
        composeTestRule.onNodeWithTag(ShoppingListTestTags.EMPTY_STATE).assertIsDisplayed()
        composeTestRule.onNodeWithText("A lista está vazia").assertIsDisplayed()
        composeTestRule.onNodeWithTag(ShoppingListTestTags.STORE_FILTER).assertDoesNotExist()
    }

    @Test
    fun createItem_showsItOnTheList() {
        createItem(name = "Leite")

        composeTestRule.onNodeWithText("Leite").assertIsDisplayed()
        composeTestRule.onNodeWithTag(ShoppingListTestTags.EMPTY_STATE).assertDoesNotExist()
    }

    @Test
    fun createItem_allowsDuplicateNames() {
        createItem(name = "Leite")
        createItem(name = "Leite")

        composeTestRule.onAllNodesWithText("Leite").assertCountEquals(2)
        composeTestRule.onAllNodesWithTag(ShoppingListTestTags.ITEM_ROW).assertCountEquals(2)
    }

    @Test
    fun createItem_showsQuantityWhenPresentAndOmitsItWhenBlank() {
        createItem(name = "Leite", quantity = "2")
        createItem(name = "Pão")

        composeTestRule.onNodeWithText("Leite").assertIsDisplayed()
        composeTestRule.onNodeWithText("2").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pão").assertIsDisplayed()
        composeTestRule
            .onAllNodesWithTag(ShoppingListTestTags.ITEM_QUANTITY, useUnmergedTree = true)
            .assertCountEquals(1)
    }

    @Test
    fun createItem_appendsNewItemAtTheEnd() {
        createItem(name = "Leite")
        createItem(name = "Pão")

        composeTestRule.onAllNodesWithTag(ShoppingListTestTags.ITEM_ROW).assertCountEquals(2)
        val firstTop = composeTestRule.onNodeWithText("Leite").fetchSemanticsNode().boundsInRoot.top
        val secondTop = composeTestRule.onNodeWithText("Pão").fetchSemanticsNode().boundsInRoot.top
        assertTrue(secondTop > firstTop)
    }

    @Test
    fun createItem_blankNameDoesNotAddARow() {
        composeTestRule.onNodeWithTag(ShoppingListTestTags.ADD_ITEM).performClick()
        composeTestRule.onNodeWithTag(ShoppingListTestTags.CREATE_NAME).performTextInput("   ")
        composeTestRule.onNodeWithTag(ShoppingListTestTags.CREATE_CONFIRM).assertIsNotEnabled()
        composeTestRule.onNodeWithTag(ShoppingListTestTags.CREATE_CANCEL).performClick()

        composeTestRule.onNodeWithTag(ShoppingListTestTags.EMPTY_STATE).assertIsDisplayed()
        composeTestRule.onAllNodesWithTag(ShoppingListTestTags.ITEM_ROW).assertCountEquals(0)
    }

    @Test
    fun checkbox_marksPurchasedAndSecondTapUnmarks() {
        createItem(name = "Leite")

        purchasedCheckbox().assertIsOff()
        purchasedCheckbox().performClick()
        composeTestRule.waitForIdle()

        purchasedCheckbox().assertIsOn()
        composeTestRule.onNodeWithTag(ShoppingListTestTags.EDIT_NAME).assertDoesNotExist()
        composeTestRule.onNodeWithText("Leite").assertIsDisplayed()

        purchasedCheckbox().performClick()
        composeTestRule.waitForIdle()

        purchasedCheckbox().assertIsOff()
        composeTestRule.onNodeWithTag(ShoppingListTestTags.EDIT_NAME).assertDoesNotExist()
    }

    @Test
    fun tapRow_editsNameAndQuantity() {
        createItem(name = "Leite", quantity = "2")

        composeTestRule.onNodeWithTag(ShoppingListTestTags.ITEM_ROW).performClick()
        composeTestRule.onNodeWithTag(ShoppingListTestTags.EDIT_NAME).assertIsDisplayed()
        composeTestRule.onNodeWithTag(ShoppingListTestTags.EDIT_NAME).performTextReplacement("Pão")
        composeTestRule.onNodeWithTag(ShoppingListTestTags.EDIT_QUANTITY).performTextReplacement("3")
        composeTestRule.onNodeWithTag(ShoppingListTestTags.EDIT_CONFIRM).performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Pão").assertIsDisplayed()
        composeTestRule.onNodeWithText("3").assertIsDisplayed()
        composeTestRule.onNodeWithText("Leite").assertDoesNotExist()
        composeTestRule.onNodeWithText("2").assertDoesNotExist()
    }

    @Test
    fun editItem_blankNameCannotBeSaved() {
        createItem(name = "Leite")

        composeTestRule.onNodeWithTag(ShoppingListTestTags.ITEM_ROW).performClick()
        composeTestRule.onNodeWithTag(ShoppingListTestTags.EDIT_NAME).performTextClearance()
        composeTestRule.onNodeWithTag(ShoppingListTestTags.EDIT_CONFIRM).assertIsNotEnabled()
        composeTestRule.onNodeWithTag(ShoppingListTestTags.EDIT_CANCEL).performClick()

        composeTestRule.onNodeWithText("Leite").assertIsDisplayed()
        composeTestRule.onAllNodesWithTag(ShoppingListTestTags.ITEM_ROW).assertCountEquals(1)
    }

    @Test
    fun swipeThenCancel_leavesTheItem() {
        createItem(name = "Leite")

        swipeItemRowLeft()
        composeTestRule.onNodeWithTag(ShoppingListTestTags.DELETE_CONFIRM).assertIsDisplayed()
        composeTestRule.onNodeWithTag(ShoppingListTestTags.DELETE_CANCEL).performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Leite").assertIsDisplayed()
        composeTestRule.onAllNodesWithTag(ShoppingListTestTags.ITEM_ROW).assertCountEquals(1)
        composeTestRule.onNodeWithTag(ShoppingListTestTags.DELETE_CONFIRM).assertDoesNotExist()
    }

    @Test
    fun swipeThenConfirm_removesTheItem() {
        createItem(name = "Leite")
        createItem(name = "Pão")

        swipeItemRowLeft(index = 0)
        composeTestRule.onNodeWithTag(ShoppingListTestTags.DELETE_CONFIRM).performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Leite").assertDoesNotExist()
        composeTestRule.onNodeWithText("Pão").assertIsDisplayed()
        composeTestRule.onAllNodesWithTag(ShoppingListTestTags.ITEM_ROW).assertCountEquals(1)
    }

    @Test
    fun deletingLastItem_showsEmptyState() {
        createItem(name = "Leite")

        swipeItemRowLeft()
        composeTestRule.onNodeWithTag(ShoppingListTestTags.DELETE_CONFIRM).performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(ShoppingListTestTags.EMPTY_STATE).assertIsDisplayed()
        composeTestRule.onNodeWithText("A lista está vazia").assertIsDisplayed()
        composeTestRule.onAllNodesWithTag(ShoppingListTestTags.ITEM_ROW).assertCountEquals(0)
    }

    @Test
    fun createStore_showsItOnTheStoresScreen() {
        openStores()
        createStore(name = "Continente")

        composeTestRule.onNodeWithText("Continente").assertIsDisplayed()
        composeTestRule.onNodeWithTag(ShoppingListTestTags.EMPTY_STORES).assertDoesNotExist()
    }

    @Test
    fun createStore_duplicateNameDoesNotCreateAnotherStore() {
        openStores()
        createStore(name = "Continente")

        composeTestRule.onNodeWithTag(ShoppingListTestTags.ADD_STORE).performClick()
        composeTestRule.onNodeWithTag(ShoppingListTestTags.CREATE_STORE_NAME).performTextInput("continente")
        composeTestRule
            .onNodeWithTag(ShoppingListTestTags.CREATE_STORE_ERROR, useUnmergedTree = true)
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Já existe uma loja com este nome").assertIsDisplayed()
        composeTestRule.onNodeWithTag(ShoppingListTestTags.CREATE_STORE_CONFIRM).assertIsNotEnabled()
        composeTestRule.onNodeWithTag(ShoppingListTestTags.CREATE_STORE_CANCEL).performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onAllNodesWithTag(ShoppingListTestTags.STORE_ROW).assertCountEquals(1)
        composeTestRule.onNodeWithText("Continente").assertIsDisplayed()
    }

    @Test
    fun tapStore_editsTheName() {
        openStores()
        createStore(name = "Continente")

        composeTestRule.onNodeWithTag(ShoppingListTestTags.STORE_ROW).performClick()
        composeTestRule.onNodeWithTag(ShoppingListTestTags.EDIT_STORE_NAME).performTextReplacement("Mercadona")
        composeTestRule.onNodeWithTag(ShoppingListTestTags.EDIT_STORE_CONFIRM).performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Mercadona").assertIsDisplayed()
        composeTestRule.onNodeWithText("Continente").assertDoesNotExist()
    }

    @Test
    fun createItem_canAssignAStore() {
        openStores()
        createStore(name = "Continente")
        composeTestRule.onNodeWithTag(ShoppingListTestTags.STORES_BACK).performClick()
        composeTestRule.waitForIdle()

        createItem(name = "Leite", storeName = "Continente")

        composeTestRule.onNodeWithText("Leite").assertIsDisplayed()
        composeTestRule
            .onNodeWithTag(ShoppingListTestTags.ITEM_STORE, useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextEquals("Continente")
        composeTestRule.onNodeWithTag(ShoppingListTestTags.STORE_FILTER).assertIsDisplayed()
    }

    @Test
    fun deletingStore_keepsItemsWithoutAStore() {
        openStores()
        createStore(name = "Continente")
        composeTestRule.onNodeWithTag(ShoppingListTestTags.STORES_BACK).performClick()
        composeTestRule.waitForIdle()
        createItem(name = "Leite", storeName = "Continente")
        composeTestRule
            .onNodeWithTag(ShoppingListTestTags.ITEM_STORE, useUnmergedTree = true)
            .assertTextEquals("Continente")

        openStores()
        swipeStoreRowLeft()
        composeTestRule.onNodeWithTag(ShoppingListTestTags.DELETE_STORE_CONFIRM).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(ShoppingListTestTags.EMPTY_STORES).assertIsDisplayed()

        composeTestRule.onNodeWithTag(ShoppingListTestTags.STORES_BACK).performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Leite").assertIsDisplayed()
        composeTestRule.onAllNodesWithTag(ShoppingListTestTags.ITEM_ROW).assertCountEquals(1)
        composeTestRule
            .onNodeWithTag(ShoppingListTestTags.ITEM_STORE, useUnmergedTree = true)
            .assertDoesNotExist()
        composeTestRule.onNodeWithText("Continente").assertDoesNotExist()
        composeTestRule.onNodeWithTag(ShoppingListTestTags.STORE_FILTER).assertDoesNotExist()
    }

    @Test
    fun filterByStore_showsOnlyItemsOfTheSelectedStore() {
        openStores()
        createStore(name = "Continente")
        createStore(name = "Mercadona")
        composeTestRule.onNodeWithTag(ShoppingListTestTags.STORES_BACK).performClick()
        composeTestRule.waitForIdle()

        createItem(name = "Leite", storeName = "Continente")
        createItem(name = "Pão", storeName = "Mercadona")
        createItem(name = "Ovos")

        composeTestRule.onAllNodesWithTag(ShoppingListTestTags.ITEM_ROW).assertCountEquals(3)

        selectStoreFilter(storeName = "Continente")
        composeTestRule.onNodeWithText("Leite").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pão").assertDoesNotExist()
        composeTestRule.onNodeWithText("Ovos").assertDoesNotExist()
        composeTestRule.onAllNodesWithTag(ShoppingListTestTags.ITEM_ROW).assertCountEquals(1)

        selectStoreFilter(storeName = "Mercadona")
        composeTestRule.onNodeWithText("Pão").assertIsDisplayed()
        composeTestRule.onNodeWithText("Leite").assertDoesNotExist()
        composeTestRule.onAllNodesWithTag(ShoppingListTestTags.ITEM_ROW).assertCountEquals(1)

        composeTestRule.onNodeWithTag(ShoppingListTestTags.STORE_FILTER_ALL).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Leite").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pão").assertIsDisplayed()
        composeTestRule.onNodeWithText("Ovos").assertIsDisplayed()
        composeTestRule.onAllNodesWithTag(ShoppingListTestTags.ITEM_ROW).assertCountEquals(3)
    }

    @Test
    fun filterByStore_showsEmptyStateWhenTheStoreHasNoItems() {
        openStores()
        createStore(name = "Continente")
        composeTestRule.onNodeWithTag(ShoppingListTestTags.STORES_BACK).performClick()
        composeTestRule.waitForIdle()
        createItem(name = "Pão")

        selectStoreFilter(storeName = "Continente")

        composeTestRule.onNodeWithTag(ShoppingListTestTags.EMPTY_FILTERED_STATE).assertIsDisplayed()
        composeTestRule.onNodeWithText("Não há itens nesta loja").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pão").assertDoesNotExist()
        composeTestRule.onNodeWithTag(ShoppingListTestTags.EMPTY_STATE).assertDoesNotExist()

        composeTestRule.onNodeWithTag(ShoppingListTestTags.STORE_FILTER_ALL).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Pão").assertIsDisplayed()
        composeTestRule.onNodeWithTag(ShoppingListTestTags.EMPTY_FILTERED_STATE).assertDoesNotExist()
    }

    @Test
    fun dragHandle_reordersItemsAndKeepsTheNewOrder() {
        createItem(name = "Leite")
        createItem(name = "Pão")
        createItem(name = "Ovos")

        dragItem(fromIndex = 0, toIndex = 2)

        assertVisibleItemOrder("Pão", "Ovos", "Leite")
    }

    @Test
    fun longPressDrag_reordersItemsAndKeepsTheNewOrder() {
        createItem(name = "Leite")
        createItem(name = "Pão")

        longPressDragItem(fromIndex = 1, toIndex = 0)

        assertVisibleItemOrder("Pão", "Leite")
    }

    @Test
    fun filterWithoutStore_showsOnlyWhenAnItemHasNoStore() {
        openStores()
        createStore(name = "Continente")
        composeTestRule.onNodeWithTag(ShoppingListTestTags.STORES_BACK).performClick()
        composeTestRule.waitForIdle()

        createItem(name = "Leite", storeName = "Continente")
        composeTestRule.onNodeWithTag(ShoppingListTestTags.STORE_FILTER).assertIsDisplayed()
        composeTestRule.onNodeWithTag(ShoppingListTestTags.STORE_FILTER_NONE).assertDoesNotExist()

        createItem(name = "Pão")
        composeTestRule.onNodeWithTag(ShoppingListTestTags.STORE_FILTER_NONE).assertIsDisplayed()

        composeTestRule.onNodeWithTag(ShoppingListTestTags.STORE_FILTER_NONE).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Pão").assertIsDisplayed()
        composeTestRule.onNodeWithText("Leite").assertDoesNotExist()
        composeTestRule.onAllNodesWithTag(ShoppingListTestTags.ITEM_ROW).assertCountEquals(1)

        composeTestRule.onNodeWithTag(ShoppingListTestTags.STORE_FILTER_ALL).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Leite").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pão").assertIsDisplayed()
        composeTestRule.onAllNodesWithTag(ShoppingListTestTags.ITEM_ROW).assertCountEquals(2)
    }

    private fun createItem(name: String, quantity: String? = null, storeName: String? = null) {
        composeTestRule.onNodeWithTag(ShoppingListTestTags.ADD_ITEM).performClick()
        composeTestRule.onNodeWithTag(ShoppingListTestTags.CREATE_NAME).performTextInput(name)
        if (quantity != null) {
            composeTestRule.onNodeWithTag(ShoppingListTestTags.CREATE_QUANTITY).performTextInput(quantity)
        }
        if (storeName != null) {
            composeTestRule.onNodeWithTag(ShoppingListTestTags.CREATE_STORE).performClick()
            composeTestRule.waitForIdle()
            composeTestRule
                .onNode(
                    hasText(storeName) and hasAnyAncestor(
                        hasAnyDescendant(hasTestTag(ShoppingListTestTags.STORE_OPTION_NONE)),
                    ),
                )
                .performClick()
        }
        composeTestRule.onNodeWithTag(ShoppingListTestTags.CREATE_CONFIRM).performClick()
        composeTestRule.waitForIdle()
    }

    private fun selectStoreFilter(storeName: String) {
        composeTestRule
            .onNode(
                hasText(storeName) and hasAnyAncestor(hasTestTag(ShoppingListTestTags.STORE_FILTER)),
            )
            .performClick()
        composeTestRule.waitForIdle()
    }

    private fun openStores() {
        composeTestRule.onNodeWithTag(ShoppingListTestTags.MANAGE_STORES).performClick()
        composeTestRule.waitForIdle()
    }

    private fun createStore(name: String) {
        composeTestRule.onNodeWithTag(ShoppingListTestTags.ADD_STORE).performClick()
        composeTestRule.onNodeWithTag(ShoppingListTestTags.CREATE_STORE_NAME).performTextInput(name)
        composeTestRule.onNodeWithTag(ShoppingListTestTags.CREATE_STORE_CONFIRM).performClick()
        composeTestRule.waitForIdle()
    }

    private fun purchasedCheckbox() =
        composeTestRule.onNodeWithTag(ShoppingListTestTags.ITEM_PURCHASED, useUnmergedTree = true)

    private fun swipeItemRowLeft(index: Int = 0) {
        composeTestRule
            .onAllNodesWithTag(ShoppingListTestTags.ITEM_ROW)[index]
            .performTouchInput { swipeLeft() }
        composeTestRule.waitForIdle()
    }

    private fun dragItem(fromIndex: Int, toIndex: Int) {
        val distance = dragDistance(fromIndex, toIndex)
        composeTestRule
            .onAllNodesWithTag(
                ShoppingListTestTags.ITEM_DRAG_HANDLE,
                useUnmergedTree = true,
            )[fromIndex]
            .performTouchInput {
                down(center)
                moveBy(Offset(0f, distance))
                up()
            }
        composeTestRule.waitForIdle()
    }

    private fun longPressDragItem(fromIndex: Int, toIndex: Int) {
        val distance = dragDistance(fromIndex, toIndex)
        composeTestRule
            .onAllNodesWithTag(ShoppingListTestTags.ITEM_ROW)[fromIndex]
            .performTouchInput {
                down(center)
                advanceEventTime(viewConfiguration.longPressTimeoutMillis + 100)
                val steps = 8
                repeat(steps) {
                    moveBy(Offset(0f, distance / steps))
                }
                up()
            }
        composeTestRule.waitForIdle()
    }

    private fun dragDistance(fromIndex: Int, toIndex: Int): Float {
        val rows = composeTestRule.onAllNodesWithTag(ShoppingListTestTags.ITEM_ROW)
        val fromBounds = rows[fromIndex].fetchSemanticsNode().boundsInRoot
        val toBounds = rows[toIndex].fetchSemanticsNode().boundsInRoot
        return if (toIndex > fromIndex) {
            toBounds.bottom - fromBounds.center.y + 8f
        } else {
            toBounds.top - fromBounds.center.y - 8f
        }
    }

    private fun assertVisibleItemOrder(vararg names: String) {
        names.forEachIndexed { index, name ->
            composeTestRule
                .onAllNodesWithTag(ShoppingListTestTags.ITEM_NAME, useUnmergedTree = true)[index]
                .assertTextEquals(name)
        }
        composeTestRule.onAllNodesWithTag(ShoppingListTestTags.ITEM_ROW).assertCountEquals(names.size)
    }

    private fun swipeStoreRowLeft(index: Int = 0) {
        composeTestRule
            .onAllNodesWithTag(ShoppingListTestTags.STORE_ROW)[index]
            .performTouchInput { swipeLeft() }
        composeTestRule.waitForIdle()
    }
}
