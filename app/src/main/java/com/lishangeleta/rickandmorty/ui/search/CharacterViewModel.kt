package com.lishangeleta.rickandmorty.ui.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lishangeleta.rickandmorty.data.model.Character
import com.lishangeleta.rickandmorty.data.repository.CharacterRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class CharacterViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val repository: CharacterRepository,
) : ViewModel() {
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
                val characters = if (page == 1) result.results else snapshot.characters + result.results
                mutableState.value = state.value.copy(
                    characters = characters.distinctBy { it.id }, total = result.info.count,
                    loading = false, page = page, hasNext = result.info.next != null,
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

