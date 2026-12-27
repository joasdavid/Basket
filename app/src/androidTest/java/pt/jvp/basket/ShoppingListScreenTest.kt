package pt.jvp.basket

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ShoppingListScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun openingList_showsTitleAndEmptyState() {
        composeTestRule.onNodeWithText("Lista de compras").assertIsDisplayed()
        composeTestRule.onNodeWithTag(ShoppingListTestTags.EMPTY_STATE).assertIsDisplayed()
        composeTestRule.onNodeWithText("A lista está vazia").assertIsDisplayed()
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

    private fun createItem(name: String, quantity: String? = null) {
        composeTestRule.onNodeWithTag(ShoppingListTestTags.ADD_ITEM).performClick()
        composeTestRule.onNodeWithTag(ShoppingListTestTags.CREATE_NAME).performTextInput(name)
        if (quantity != null) {
            composeTestRule.onNodeWithTag(ShoppingListTestTags.CREATE_QUANTITY).performTextInput(quantity)
        }
        composeTestRule.onNodeWithTag(ShoppingListTestTags.CREATE_CONFIRM).performClick()
        composeTestRule.waitForIdle()
    }
}
