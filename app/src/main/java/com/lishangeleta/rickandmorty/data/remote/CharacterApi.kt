package com.lishangeleta.rickandmorty.data.remote

import com.lishangeleta.rickandmorty.data.model.CharacterResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface CharacterApi {
    @GET("character/")
    suspend fun search(
        @Query("name") name: String,
        @Query("status") status: String?,
        @Query("page") page: Int,
    ): Response<CharacterResponse>
}
