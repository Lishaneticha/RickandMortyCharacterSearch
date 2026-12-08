package com.lishangeleta.rickandmorty.data

import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class Character(
    val id: Int,
    val name: String,
    val image: String,
    val species: String,
    val status: String,
    val origin: String,
    val type: String,
    val created: String,
)

data class CharacterPage(val characters: List<Character>, val total: Int, val hasNext: Boolean)

interface CharacterRepository {
    suspend fun search(name: String, status: String, page: Int): CharacterPage
}

/** OkHttp's asynchronous calls keep networking off the main thread and cancel with the search. */
class ApiCharacterRepository(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .callTimeout(20, TimeUnit.SECONDS).build(),
    private val baseUrl: String = "https://rickandmortyapi.com/api/character/",
) : CharacterRepository {
    override suspend fun search(name: String, status: String, page: Int): CharacterPage {
        val url = baseUrl.toHttpUrl().newBuilder()
            .addQueryParameter("name", name.trim())
            .addQueryParameter("page", page.toString())
            .apply { if (status.isNotEmpty()) addQueryParameter("status", status.lowercase()) }
            .build()
        val call = client.newCall(Request.Builder().url(url).build())
        return suspendCancellableCoroutine { continuation ->
            continuation.invokeOnCancellation { call.cancel() }
            call.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    if (continuation.isActive) continuation.resumeWithException(e)
                }

                override fun onResponse(call: Call, response: Response) {
                    val result = runCatching {
                        response.use {
                            // The API uses 404 for a search with no matching characters.
                            if (it.code == 404) return@use CharacterPage(emptyList(), 0, false)
                            if (!it.isSuccessful) throw IOException("Server returned ${it.code}")
                            val json = JSONObject(it.body?.string() ?: throw IOException("Empty response"))
                            val info = json.getJSONObject("info")
                            val results = json.getJSONArray("results")
                            CharacterPage(
                                List(results.length()) { index ->
                                    val item = results.getJSONObject(index)
                                    Character(
                                        id = item.getInt("id"), name = item.getString("name"),
                                        image = item.getString("image"), species = item.getString("species"),
                                        status = item.getString("status"), origin = item.getJSONObject("origin").getString("name"),
                                        type = item.optString("type"), created = item.getString("created"),
                                    )
                                },
                                info.getInt("count"), !info.isNull("next"),
                            )
                        }
                    }
                    if (continuation.isActive) result.fold(continuation::resume, continuation::resumeWithException)
                }
            })
        }
    }
}
