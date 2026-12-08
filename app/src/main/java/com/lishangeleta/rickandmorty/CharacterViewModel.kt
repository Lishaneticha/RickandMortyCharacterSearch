package com.lishangeleta.rickandmorty

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lishangeleta.rickandmorty.data.ApiCharacterRepository
import com.lishangeleta.rickandmorty.data.Character
import com.lishangeleta.rickandmorty.data.CharacterRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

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

class CharacterViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val repository: CharacterRepository,
) : ViewModel() {
    constructor(savedStateHandle: SavedStateHandle) : this(savedStateHandle, ApiCharacterRepository())

    private val mutableState = MutableStateFlow(SearchUiState(
        query = savedStateHandle["query"] ?: "",
        status = savedStateHandle["status"] ?: "",
    ))
    val state = mutableState.asStateFlow()
    private var request: Job? = null
    private var generation = 0
    private var restoredSelection: Int? = savedStateHandle["selected"]

    init { search() }

    fun setQuery(query: String) {
        savedStateHandle["query"] = query
        mutableState.value = mutableState.value.copy(query = query)
        search()
    }

    fun setStatus(status: String) {
        savedStateHandle["status"] = status
        mutableState.value = mutableState.value.copy(status = status)
        search()
    }

    fun select(character: Character?) {
        savedStateHandle["selected"] = character?.id
        restoredSelection = null
        mutableState.value = mutableState.value.copy(selected = character)
    }

    fun retry() = fetch(if (state.value.characters.isEmpty()) 1 else state.value.page + 1)

    fun loadMore() {
        if (!state.value.loading && state.value.hasNext) fetch(state.value.page + 1)
    }

    private fun search() {
        generation++
        request?.cancel()
        mutableState.value = mutableState.value.copy(
            characters = emptyList(), total = 0, page = 0, hasNext = false, error = null,
        )
        fetch(1)
    }

    private fun fetch(page: Int) {
        request?.cancel()
        val snapshot = state.value
        val requestGeneration = generation
        mutableState.value = snapshot.copy(loading = true, error = null)
        request = viewModelScope.launch {
            try {
                val result = repository.search(snapshot.query, snapshot.status, page)
                // Also guards against a repository implementation which ignores cancellation.
                if (requestGeneration != generation) return@launch
                val characters = if (page == 1) result.characters else snapshot.characters + result.characters
                mutableState.value = state.value.copy(
                    characters = characters.distinctBy { it.id }, total = result.total,
                    loading = false, page = page, hasNext = result.hasNext,
                    selected = state.value.selected ?: characters.find { it.id == restoredSelection },
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                if (requestGeneration == generation) mutableState.value = state.value.copy(
                    loading = false, error = "Couldn't load characters. Check your connection and try again.",
                )
            }
        }
    }
}

/** A stable UTC calendar date avoids device time zones shifting the API's date. */
fun formatCreatedDate(value: String, locale: Locale = Locale.getDefault()): String = try {
    DateTimeFormatter.ofPattern("MMMM d, yyyy", locale).withZone(ZoneOffset.UTC).format(Instant.parse(value))
} catch (_: Exception) {
    "Unknown date"
}
