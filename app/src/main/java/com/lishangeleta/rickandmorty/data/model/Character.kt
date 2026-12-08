package com.lishangeleta.rickandmorty.data.model

import com.squareup.moshi.JsonClass

/** Shared API and UI model; fields follow the character JSON structure. */
@JsonClass(generateAdapter = true)
data class Character(
    val id: Int,
    val name: String,
    val image: String,
    val species: String,
    val status: String,
    val origin: CharacterOrigin,
    val type: String = "",
    val created: String,
)

@JsonClass(generateAdapter = true)
data class CharacterOrigin(val name: String)
