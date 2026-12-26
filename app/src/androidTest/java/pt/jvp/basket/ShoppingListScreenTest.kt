package pt.jvp.basket

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ShoppingListScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun openingList_showsTitleAndSampleItems() {
        composeTestRule.onNodeWithText("Lista de compras").assertIsDisplayed()
        composeTestRule.onNodeWithText("Leite").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pão").assertIsDisplayed()
        composeTestRule.onNodeWithText("Ovos").assertIsDisplayed()
    }
}
