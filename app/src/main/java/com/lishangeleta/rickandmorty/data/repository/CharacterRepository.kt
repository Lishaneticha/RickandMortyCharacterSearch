package com.lishangeleta.rickandmorty.data.repository

import com.lishangeleta.rickandmorty.data.model.CharacterResponse

/** Data contract consumed by the ViewModel, independent of Retrofit and HTTP details. */
interface CharacterRepository {
    suspend fun search(name: String, status: String, page: Int): CharacterResponse
}

