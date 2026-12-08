package com.lishangeleta.rickandmorty.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.lishangeleta.rickandmorty.data.model.Character
import com.lishangeleta.rickandmorty.ui.detail.DetailScreen
import com.lishangeleta.rickandmorty.ui.search.SearchScreen
import com.lishangeleta.rickandmorty.ui.search.SearchUiState

@Composable
fun CharacterApp(
    state: SearchUiState,
    onQuery: (String) -> Unit,
    onStatus: (String) -> Unit,
    onSelect: (Character?) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    BackHandler(enabled = state.selected != null) { onSelect(null) }
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            // Keep the grid composed under details so scroll position survives back navigation.
            Box(if (state.selected != null) Modifier.clearAndSetSemantics {} else Modifier) {
                SearchScreen(state, onQuery, onStatus, { character ->
                    focusManager.clearFocus()
                    keyboard?.hide()
                    onSelect(character)
                }, onLoadMore, onRetry)
            }
            state.selected?.let { character ->
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    DetailScreen(character) { onSelect(null) }
                }
            }
        }
    }
}
