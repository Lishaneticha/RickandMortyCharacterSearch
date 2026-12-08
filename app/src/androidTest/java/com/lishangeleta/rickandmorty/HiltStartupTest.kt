package com.lishangeleta.rickandmorty

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

/** Exercises the production Hilt graph, including ViewModel creation and saved state. */
class HiltStartupTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun injectedViewModelRetainsQueryAfterActivityRecreation() {
        compose.onNodeWithText("Search characters").assertIsDisplayed().performTextInput("Morty")
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText("Search characters").assertTextContains("Morty")
    }
}
