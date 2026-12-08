package com.lishangeleta.rickandmorty

import com.lishangeleta.rickandmorty.ui.search.SearchUiState
import com.lishangeleta.rickandmorty.ui.navigation.CharacterApp

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.lishangeleta.rickandmorty.data.model.Character
import com.lishangeleta.rickandmorty.data.model.CharacterOrigin
import com.lishangeleta.rickandmorty.ui.theme.RickAndMortyCharacterSearchTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class CharacterAppTest {
    @get:Rule val compose = createComposeRule()
    private val rick = Character(1, "Rick Sanchez", "", "Human", "Alive", CharacterOrigin("Earth (C-137)"), "", "2017-11-04T18:48:46.250Z")

    @Test fun tapCharacterShowsDetailsAndBackReturnsToGrid() {
        val state = mutableStateOf(SearchUiState(characters = listOf(rick), total = 1, loading = false))
        compose.setContent {
            RickAndMortyCharacterSearchTheme {
                CharacterApp(state.value, {}, {}, { state.value = state.value.copy(selected = it) }, {}, {})
            }
        }
        compose.onNodeWithText("Rick Sanchez").performClick()
        compose.onNodeWithText("Origin").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Earth (C-137)").assertIsDisplayed()
        compose.onNodeWithText("Created").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("November 4, 2017").assertIsDisplayed()
        compose.onNodeWithText("Type").assertDoesNotExist()
        compose.onNodeWithText("‹  Back to characters").performScrollTo().performClick()
        compose.onNodeWithText("Explore characters").assertIsDisplayed()
    }

    @Test fun typingUpdatesSearchAndEmptyStateIsHelpful() {
        var query = ""
        compose.setContent {
            RickAndMortyCharacterSearchTheme {
                CharacterApp(SearchUiState(loading = false), { query = it }, {}, {}, {}, {})
            }
        }
        compose.onNodeWithText("Search characters").performTextInput("Morty")
        assertEquals("Morty", query)
        compose.onNodeWithText("No characters found").assertIsDisplayed()
    }
}
