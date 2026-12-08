package com.lishangeleta.rickandmorty.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lishangeleta.rickandmorty.ui.search.CharacterViewModel

/** Connects lifecycle-owned state and actions to the stateless Compose views. */
@Composable
fun CharacterRoute(viewModel: CharacterViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CharacterApp(
        state = state,
        onQuery = viewModel::setQuery,
        onStatus = viewModel::setStatus,
        onSelect = viewModel::select,
        onLoadMore = viewModel::loadMore,
        onRetry = viewModel::retry,
    )
}
