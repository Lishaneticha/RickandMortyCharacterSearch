package com.lishangeleta.rickandmorty.data.model

import com.squareup.moshi.JsonClass

/** Pagination wrapper returned by the character endpoint. */
@JsonClass(generateAdapter = true)
data class CharacterResponse(val info: PageInfo, val results: List<Character>)

@JsonClass(generateAdapter = true)
data class PageInfo(val count: Int, val next: String?)
