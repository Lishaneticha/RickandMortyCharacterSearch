package com.lishangeleta.rickandmorty.data.repository

import com.lishangeleta.rickandmorty.data.remote.CharacterApi
import com.lishangeleta.rickandmorty.data.repository.CharacterRepositoryImpl
import com.squareup.moshi.JsonDataException
import com.squareup.moshi.Moshi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import okhttp3.Call
import okhttp3.EventListener
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.Assert.*
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.IOException
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

class CharacterRepositoryImplTest {
    @Test fun `search encodes query and decodes shared character models and pagination`() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setBody("""
                {"info":{"count":21,"next":"https://example.com/page2"},"results":[
                {"id":1,"name":"Rick Sanchez","image":"https://example.com/rick.jpg",
                "species":"Human","status":"Alive","origin":{"name":"Earth (C-137)"},
                "type":"","created":"2017-11-04T18:48:46.250Z"}]}
            """.trimIndent()))
            val result = repository(server).search(" Rick & Morty ", "Alive", 2)
            val request = server.takeRequest().requestUrl!!
            assertEquals("/character/", request.encodedPath)
            assertEquals("Rick & Morty", request.queryParameter("name"))
            assertEquals("alive", request.queryParameter("status"))
            assertEquals("2", request.queryParameter("page"))
            assertEquals("Earth (C-137)", result.results.single().origin.name)
            assertEquals(21, result.info.count)
            assertTrue((result.info.next != null))
        }
    }

    @Test fun `404 is empty results while server failure is an HTTP error`() = runBlocking {
        MockWebServer().use { server ->
            val repository = repository(server)
            server.enqueue(MockResponse().setResponseCode(404))
            assertTrue(repository.search("nobody", "", 1).results.isEmpty())
            assertNull(server.takeRequest().requestUrl!!.queryParameter("status"))
            server.enqueue(MockResponse().setResponseCode(500))
            try {
                repository.search("rick", "", 1)
                fail("Expected an HttpException")
            } catch (error: HttpException) {
                assertEquals(500, error.code())
            }
        }
    }

    @Test fun `missing optional type defaults to empty and null next ends pagination`() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setBody("""
                {"info":{"count":1,"next":null},"results":[
                {"id":1,"name":"Rick","image":"https://example.com/rick.jpg","species":"Human",
                "status":"Alive","origin":{"name":"Earth"},"created":"2017-11-04T18:48:46.250Z"}]}
            """.trimIndent()))
            val result = repository(server).search("rick", "", 1)
            assertEquals("", result.results.single().type)
            assertFalse((result.info.next != null))
        }
    }

    @Test fun `malformed payload and empty successful response surface errors`() = runBlocking {
        MockWebServer().use { server ->
            val repository = repository(server)
            server.enqueue(MockResponse().setBody("""{"results":[]}"""))
            assertTrue(runCatching { repository.search("rick", "", 1) }.exceptionOrNull() is JsonDataException)
            server.enqueue(MockResponse().setResponseCode(204))
            assertTrue(runCatching { repository.search("rick", "", 1) }.exceptionOrNull() is IOException)
        }
    }

    @Test fun `cancelling a search cancels the underlying HTTP call`() = runBlocking {
        MockWebServer().use { server ->
            val cancelled = CountDownLatch(1)
            val client = OkHttpClient.Builder().eventListener(object : EventListener() {
                override fun canceled(call: Call) { cancelled.countDown() }
            }).build()
            server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.NO_RESPONSE))
            val repository = repository(server, client)
            val job = launch(Dispatchers.Default) { repository.search("rick", "", 1) }
            try {
                assertNotNull(server.takeRequest(5, TimeUnit.SECONDS))
            } finally {
                job.cancelAndJoin()
            }
            assertTrue("Retrofit should cancel OkHttp when its coroutine is cancelled", cancelled.await(5, TimeUnit.SECONDS))
        }
    }

    private fun repository(server: MockWebServer, client: OkHttpClient = OkHttpClient()): CharacterRepositoryImpl {
        val api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(Moshi.Builder().build()))
            .build()
            .create(CharacterApi::class.java)
        return CharacterRepositoryImpl(api)
    }
}
