package com.example.grocerygo

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.grocerygo.data.GroceryDatabase
import com.example.grocerygo.data.GroceryItem
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GroceryFlowTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @Before fun clearTestTrip() = runBlocking {
        val dao = GroceryDatabase.getDatabase(ui.activity).groceryDao()
        dao.getAllItems().first().forEach { dao.delete(it) }
        dao.clearBudget()
        if (ui.onAllNodesWithText("Continue as guest").fetchSemanticsNodes().isNotEmpty()) {
            ui.onNodeWithText("Continue as guest").performClick()
        }
        dao.getFavorites().first().forEach { dao.removeFavorite(it.normalizedName) }
    }

    private fun waitText(text: String) {
        ui.waitUntil(10000) { ui.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun add(name: String, quantity: String, price: String) {
        ui.onNodeWithText("Add item").performClick()
        ui.onNodeWithTag("name").performTextReplacement(name)
        ui.onNodeWithTag("quantity").performTextReplacement(quantity)
        ui.onNodeWithTag("price").performTextReplacement(price)
        ui.onNodeWithTag("save").performScrollTo().performClick()
        waitText(name)
    }

    @Test fun homeScanShortcutOpensPhotoChoicesWithoutCreatingAnItem() {
        waitText("Your list is ready to start")
        ui.onNodeWithText("Scan price tag").performClick()
        ui.onNodeWithText("Take photo").assertIsDisplayed()
        ui.onNodeWithText("Choose image").assertIsDisplayed()
        ui.onNodeWithText("Back").assertExists()
        androidx.test.espresso.Espresso.pressBack()
        ui.onNodeWithText("Choose image").assertDoesNotExist()
        ui.onNodeWithText("Scan a price tag").assertIsDisplayed()
        ui.onNodeWithText("Back").performClick()
        waitText("Your list is ready to start")
        ui.onNodeWithText("$0.00").assertExists()
    }

    @Test fun completeGroceryWorkflow() {
        waitText("Your list is ready to start")
        ui.onNodeWithText("$0.00").assertExists()
        ui.onNodeWithText("Add item").performClick()
        ui.onNodeWithTag("save").performScrollTo().performClick()
        ui.onNodeWithText("Enter a name with 1–80 characters.").assertExists()
        ui.onNodeWithTag("name").performTextReplacement("Invalid item")
        ui.onNodeWithTag("quantity").performTextReplacement("0")
        ui.onNodeWithTag("price").performTextReplacement("-2")
        ui.onNodeWithTag("save").performScrollTo().performClick()
        ui.onNodeWithText("Enter a whole quantity from 1 to 9999.").assertExists()
        ui.onNodeWithText("Enter 0–999999.99 with up to 2 decimal places.").assertExists()
        ui.onNodeWithText("Back").performClick()
        add("Milk", "2", "3.25")
        add("Bread", "1", "2.50")
        waitText("$9.00")
        ui.onNodeWithText("Milk").performClick()
        ui.onNodeWithText("Item Details").assertExists()
        ui.onNodeWithText("Edit item").performClick()
        ui.onNodeWithTag("quantity").performTextReplacement("7")
        ui.onNodeWithText("Cancel").performScrollTo().performClick()
        ui.onNodeWithText("2").assertExists()
        ui.onNodeWithText("Edit item").performClick()
        ui.onNodeWithTag("quantity").performTextReplacement("3")
        ui.onNodeWithTag("price").performTextReplacement("3.00")
        ui.onNodeWithTag("save").performScrollTo().performClick()
        waitText("$9.00")
        ui.onNodeWithTag("item-purchased").performClick()
        ui.onNodeWithText("Back").performClick()
        waitText("$11.50")
        ui.onNodeWithContentDescription("Purchased: Milk").assertIsOn()
        ui.onNodeWithText("To buy").performClick()
        ui.onNodeWithText("Milk").assertDoesNotExist()
        ui.onNodeWithText("Bread").assertExists()
        ui.onNodeWithText("$11.50").assertExists()
        ui.onNodeWithText("Purchased").performClick()
        ui.onNodeWithText("Bread").assertDoesNotExist()
        ui.onNodeWithText("Milk").assertExists()
        ui.onNodeWithText("All").performClick()
        ui.activityRule.scenario.recreate()
        waitText("$11.50")
        ui.onNodeWithContentDescription("Purchased: Milk").assertIsOn()
        ui.onNodeWithContentDescription("Purchased: Milk").performClick()
        ui.waitUntil(10000) { runCatching { ui.onNodeWithContentDescription("Purchased: Milk").assertIsOff(); true }.getOrDefault(false) }
        ui.onNodeWithText("Bread").performClick()
        ui.onNodeWithText("Delete item").performClick()
        ui.onNodeWithText("Cancel").performClick()
        ui.onNodeWithText("Bread").assertExists()
        ui.onNodeWithText("Delete item").performClick()
        ui.onNodeWithText("Delete", useUnmergedTree = true).performClick()
        waitText("$9.00")
        ui.onNodeWithText("Bread").assertDoesNotExist()
    }
    @Test fun searchAndBudgetKeepTheTripTotalVisible() {
        waitText("Your list is ready to start")
        add("Milk", "2", "3.25")
        add("Bread", "1", "2.50")
        ui.onNodeWithText("Budget").performClick()
        ui.onNodeWithText("Budget in USD").performTextInput("8.50")
        ui.onNodeWithText("Save budget").performClick()
        waitText("$0.50 over $8.50 budget")
        ui.onNodeWithText("Find an item").performTextInput("miLK")
        ui.onNodeWithText("Milk").assertExists()
        ui.onNodeWithText("Bread").assertDoesNotExist()
        ui.onNodeWithText("$9.00").assertExists()
        ui.onNodeWithText("Clear search").performClick()
        ui.onNodeWithText("Bread").assertExists()
        ui.activityRule.scenario.recreate()
        waitText("$0.50 over $8.50 budget")
        ui.onNodeWithText("Budget").performClick()
        ui.onNodeWithText("Remove budget").performClick()
        ui.onNodeWithText("$0.50 over $8.50 budget").assertDoesNotExist()
    }

    @Test fun sortAndStartAnotherTripWithoutLosingTheList() {
        waitText("Your list is ready to start")
        add("Milk", "2", "3.25")
        add("Bread", "1", "2.50")
        ui.onNodeWithText("Budget").performClick()
        ui.onNodeWithText("Budget in USD").performTextInput("10.00")
        ui.onNodeWithText("Save budget").performClick()
        waitText("$1.00 left of $10.00")

        fun topOf(item: String) = ui.onNodeWithText(item).fetchSemanticsNode().boundsInRoot.top
        check(topOf("Bread") < topOf("Milk"))
        ui.onNodeWithText("Sort").performClick()
        ui.onNodeWithText("Highest item total").performClick()
        check(topOf("Milk") < topOf("Bread"))
        ui.onNodeWithText("Sort").performClick()
        ui.onNodeWithText("Item name (A–Z)").performClick()
        check(topOf("Bread") < topOf("Milk"))

        ui.onNodeWithContentDescription("Purchased: Bread").performClick()
        waitText("$6.50 still to buy")
        ui.onNodeWithText("Next trip").performClick()
        ui.onNodeWithText("Cancel").performClick()
        ui.onNodeWithContentDescription("Purchased: Bread").assertIsOn()

        ui.onNodeWithText("Purchased").performClick()
        ui.onNodeWithText("Next trip").performClick()
        ui.onNodeWithText("Start next trip").performClick()
        waitText("0 / 2 purchased")
        ui.onNodeWithContentDescription("Purchased: Bread").assertIsOff()
        ui.onNodeWithText("Milk").assertExists()
        ui.onNodeWithText("$9.00").assertExists()
        ui.onNodeWithText("$1.00 left of $10.00").assertExists()

        ui.activityRule.scenario.recreate()
        waitText("0 / 2 purchased")
        ui.onNodeWithContentDescription("Purchased: Bread").assertIsOff()
        ui.onNodeWithText("$9.00").assertExists()
    }

    @Test fun quickQuantityUpdatesBudgetAndUndoRestoresTheOriginalItem() {
        waitText("Your list is ready to start")
        add("Oats", "1", "4.79")
        ui.onNodeWithText("Budget").performClick()
        ui.onNodeWithText("Budget in USD").performTextInput("8.00")
        ui.onNodeWithText("Save budget").performClick()
        waitText("$3.21 left of $8.00")

        ui.onNodeWithText("Oats").performClick()
        ui.onNodeWithContentDescription("Decrease quantity").assertIsNotEnabled()
        ui.onNodeWithContentDescription("Increase quantity").performClick()
        waitText("$9.58")
        ui.onNodeWithContentDescription("Decrease quantity").performClick()
        ui.waitUntil(10000) {
            ui.onAllNodesWithText("1").fetchSemanticsNodes().isNotEmpty()
        }
        ui.onNodeWithContentDescription("Increase quantity").performClick()
        waitText("$9.58")
        ui.onNodeWithTag("item-purchased").performClick()
        ui.onNodeWithText("Back").performClick()
        waitText("$1.58 over $8.00 budget")
        ui.onNodeWithContentDescription("Purchased: Oats").assertIsOn()

        ui.onNodeWithText("Oats").performClick()
        ui.onNodeWithText("Delete item").performClick()
        ui.onNodeWithText("Delete", useUnmergedTree = true).performClick()
        waitText("Oats removed")
        ui.onNodeWithText("Oats").assertDoesNotExist()
        ui.activityRule.scenario.recreate()
        waitText("Oats removed")
        ui.onNodeWithText("Undo").performClick()
        waitText("$1.58 over $8.00 budget")
        ui.onNodeWithContentDescription("Purchased: Oats").assertIsOn()
        ui.onNodeWithText("Oats").assertExists()
        ui.onNodeWithText("Undo").assertDoesNotExist()
        ui.onNodeWithText("Oats").performClick()
        ui.onNodeWithText("2").assertExists()
        ui.onNodeWithText("$4.79").assertExists()
    }

    @Test fun aisleGroupsAndFavoriteDraftUseTheLastSavedPrice() {
        waitText("Your list is ready to start")
        add("Milk", "2", "3.25")
        add("Bread", "1", "2.50")
        ui.onNodeWithText("Aisles").performClick()
        ui.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("Dairy"))
        ui.onNodeWithText("Dairy").assertIsDisplayed()
        ui.onNodeWithText("Milk").performClick()
        ui.onNodeWithContentDescription("Add to favorites").performClick()
        ui.onNodeWithContentDescription("Remove from favorites").assertIsOn()
        ui.onNodeWithText("Edit item").performClick()
        ui.onNodeWithTag("price").performTextReplacement("3.49")
        ui.onNodeWithText("Aisle: Dairy").performScrollTo().performClick()
        ui.onNodeWithText("Other").performClick()
        ui.onNodeWithTag("save").performScrollTo().performClick()
        waitText("$3.49")
        ui.onNodeWithText("Back").performClick()
        ui.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("Favorites"))
        ui.onNodeWithText("Favorites").performClick()
        ui.onNodeWithText("Other · $3.49").assertIsDisplayed()
        ui.onNodeWithText("Other · $3.49").performClick()
        ui.onNodeWithTag("name").assertTextContains("Milk")
        ui.onNodeWithTag("quantity").assertTextContains("1")
        ui.onNodeWithTag("price").assertTextContains("3.49")
        ui.onNodeWithText("Aisle: Other").assertExists()
        ui.onNodeWithText("Back").performClick()
        waitText("$9.48")
    }

    @Test fun receiptPhotoChoicesCancelWithoutAddingItems() {
        waitText("Your list is ready to start")
        ui.onNodeWithText("Import receipt").performClick()
        ui.onNodeWithText("Scan a receipt").performClick()
        ui.onNodeWithText("Take photo").assertIsDisplayed()
        ui.onNodeWithText("Choose image").assertIsDisplayed()
        androidx.test.espresso.Espresso.pressBack()
        ui.onNodeWithText("Back").performClick()
        waitText("Your list is ready to start")
    }

    @Test fun longListScrollsToOldestItem() {
        runBlocking {
            val dao = GroceryDatabase.getDatabase(ui.activity).groceryDao()
            for (i in 1..18) dao.insert(GroceryItem(name = "Test item $i", quantity = 1, priceCents = 100))
        }
        waitText("$18.00")
        ui.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("Test item 1"))
        ui.onNodeWithText("Test item 1").assertIsDisplayed()
    }

}
