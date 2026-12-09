package pk.baaki.app

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Starts the real activity with the real app container and a fresh database. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "en-rUS-w411dp-h891dp")
class MainActivityTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun appStartsWithEmptyHomeScreen() {
        composeRule.waitUntil(15_000) {
            composeRule.onAllNodesWithText("No customers yet").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Total owed to you").assertIsDisplayed()
        composeRule.onAllNodesWithText("Add customer", useUnmergedTree = true).assertCountEquals(1)
    }
}
