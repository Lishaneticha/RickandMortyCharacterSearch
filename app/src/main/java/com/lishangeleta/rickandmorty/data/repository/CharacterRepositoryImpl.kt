package com.lishangeleta.rickandmorty.data.repository

import com.lishangeleta.rickandmorty.data.remote.CharacterApi
import com.lishangeleta.rickandmorty.data.model.CharacterResponse
import com.lishangeleta.rickandmorty.data.model.PageInfo
import retrofit2.HttpException
import java.io.IOException
import java.util.Locale
import javax.inject.Inject

/** Retrofit's suspend API performs requests asynchronously and propagates cancellation. */
class CharacterRepositoryImpl @Inject constructor(
    private val api: CharacterApi,
) : CharacterRepository {
    override suspend fun search(name: String, status: String, page: Int): CharacterResponse {
        val response = api.search(
            name = name.trim(),
            status = status.takeIf { it.isNotBlank() }?.lowercase(Locale.ROOT),
            page = page,
        )
        // The API uses 404 for a search with no matching characters.
        if (response.code() == 404) {
            response.errorBody()?.close()
            return CharacterResponse(info = PageInfo(count = 0, next = null), results = emptyList())
        }
        if (!response.isSuccessful) {
            response.errorBody()?.close()
            throw HttpException(response)
        }
        return response.body() ?: throw IOException("Empty response")
    }
}
