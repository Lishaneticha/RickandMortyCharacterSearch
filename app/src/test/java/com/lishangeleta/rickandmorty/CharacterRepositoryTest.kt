package com.lishangeleta.rickandmorty

import com.lishangeleta.rickandmorty.data.ApiCharacterRepository
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException

class CharacterRepositoryTest {
    @Test fun `search encodes query and parses character details and pagination`() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setBody("""
                {"info":{"count":21,"next":"https://example.com/page2"},"results":[
                {"id":1,"name":"Rick Sanchez","image":"https://example.com/rick.jpg",
                "species":"Human","status":"Alive","origin":{"name":"Earth (C-137)"},
                "type":"","created":"2017-11-04T18:48:46.250Z"}]}
            """.trimIndent()))
            val repository = ApiCharacterRepository(OkHttpClient(), server.url("/character/").toString())
            val result = repository.search("Rick & Morty", "Alive", 2)
            val request = server.takeRequest().requestUrl!!
            assertEquals("Rick & Morty", request.queryParameter("name"))
            assertEquals("alive", request.queryParameter("status"))
            assertEquals("2", request.queryParameter("page"))
            assertEquals("Earth (C-137)", result.characters.single().origin)
            assertEquals(21, result.total)
            assertTrue(result.hasNext)
        }
    }

    @Test fun `404 is empty results while server failure is an error`() = runBlocking {
        MockWebServer().use { server ->
            val repository = ApiCharacterRepository(OkHttpClient(), server.url("/character/").toString())
            server.enqueue(MockResponse().setResponseCode(404))
            assertTrue(repository.search("nobody", "", 1).characters.isEmpty())
            server.enqueue(MockResponse().setResponseCode(500))
            try {
                repository.search("rick", "", 1)
                fail("Expected an IOException")
            } catch (_: IOException) { /* expected */ }
        }
    }
}
