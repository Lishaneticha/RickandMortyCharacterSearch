package com.lishangeleta.rickandmorty

import androidx.lifecycle.SavedStateHandle
import com.lishangeleta.rickandmorty.data.Character
import com.lishangeleta.rickandmorty.data.CharacterPage
import com.lishangeleta.rickandmorty.data.CharacterRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.IOException
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class CharacterViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    @Before fun setup() { Dispatchers.setMain(dispatcher) }
    @After fun teardown() { Dispatchers.resetMain() }

    @Test fun `new keystroke cancels older search and only latest results are shown`() = runTest(dispatcher) {
        val completed = mutableListOf<String>()
        val model = CharacterViewModel(SavedStateHandle(), object : CharacterRepository {
            override suspend fun search(name: String, status: String, page: Int): CharacterPage {
                delay(if (name == "r") 1000 else 10)
                completed += name
                return CharacterPage(listOf(character(name)), 1, false)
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
            override suspend fun search(name: String, status: String, page: Int): CharacterPage {
                if (fail) throw IOException()
                return CharacterPage(emptyList(), 0, false)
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
            override suspend fun search(name: String, status: String, page: Int): CharacterPage {
                calls += status to page
                return CharacterPage(listOf(character("$page").copy(id = page)), 2, page == 1)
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

    @Test fun `dates use a readable calendar format and handle invalid input`() {
        assertEquals("November 4, 2017", formatCreatedDate("2017-11-04T18:48:46.250Z", Locale.US))
        assertEquals("Unknown date", formatCreatedDate("bad-date", Locale.US))
    }

    private fun character(name: String) = Character(1, name, "", "Human", "Alive", "Earth", "", "")
}
