package com.lishangeleta.rickandmorty.ui.search

import com.lishangeleta.rickandmorty.ui.search.CharacterViewModel

import androidx.lifecycle.SavedStateHandle
import com.lishangeleta.rickandmorty.data.model.Character
import com.lishangeleta.rickandmorty.data.model.CharacterOrigin
import com.lishangeleta.rickandmorty.data.model.CharacterResponse
import com.lishangeleta.rickandmorty.data.model.PageInfo
import com.lishangeleta.rickandmorty.data.repository.CharacterRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class CharacterViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    @Before fun setup() { Dispatchers.setMain(dispatcher) }
    @After fun teardown() { Dispatchers.resetMain() }

    @Test fun `new keystroke cancels older search and only latest results are shown`() = runTest(dispatcher) {
        val completed = mutableListOf<String>()
        val model = CharacterViewModel(SavedStateHandle(), object : CharacterRepository {
            override suspend fun search(name: String, status: String, page: Int): CharacterResponse {
                delay(if (name == "r") 1000 else 10)
                completed += name
                return CharacterResponse(PageInfo(1, null), listOf(character(name)))
            }
        })
        model.setQuery("r")
        runCurrent()
        model.setQuery("rick")
        advanceUntilIdle()
        assertEquals(listOf("rick"), completed)
        assertEquals("rick", model.state.value.characters.single().name)
        assertFalse(model.state.value.loading)
    }

    @Test fun `failure can be retried and no matches is a successful empty state`() = runTest(dispatcher) {
        var fail = true
        val model = CharacterViewModel(SavedStateHandle(), object : CharacterRepository {
            override suspend fun search(name: String, status: String, page: Int): CharacterResponse {
                if (fail) throw IOException()
                return CharacterResponse(PageInfo(0, null), emptyList())
            }
        })
        advanceUntilIdle()
        assertNotNull(model.state.value.error)
        assertFalse(model.state.value.loading)
        fail = false
        model.retry()
        advanceUntilIdle()
        assertNull(model.state.value.error)
        assertTrue(model.state.value.characters.isEmpty())
    }

    @Test fun `pagination appends results and changing filter resets pages`() = runTest(dispatcher) {
        val calls = mutableListOf<Pair<String, Int>>()
        val model = CharacterViewModel(SavedStateHandle(), object : CharacterRepository {
            override suspend fun search(name: String, status: String, page: Int): CharacterResponse {
                calls += status to page
                return CharacterResponse(PageInfo(2, if (page == 1) "https://example.com/page2" else null), listOf(character("$page").copy(id = page)))
            }
        })
        advanceUntilIdle()
        model.loadMore()
        model.loadMore() // Ignore duplicate requests while loading.
        advanceUntilIdle()
        assertEquals(listOf(1, 2), model.state.value.characters.map { it.id })
        model.setStatus("Alive")
        advanceUntilIdle()
        assertEquals("Alive" to 1, calls.last())
        assertEquals(1, model.state.value.characters.size)
    }

    private fun character(name: String) = Character(1, name, "", "Human", "Alive", CharacterOrigin("Earth"), "", "")
}
