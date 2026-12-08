package com.lishangeleta.rickandmorty.ui.search

import com.lishangeleta.rickandmorty.data.model.Character

data class SearchUiState(
    val query: String = "",
    val status: String = "",
    val characters: List<Character> = emptyList(),
    val total: Int = 0,
    val loading: Boolean = true,
    val error: String? = null,
    val page: Int = 0,
    val hasNext: Boolean = false,
    val selected: Character? = null,
)

