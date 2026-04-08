package com.juliorahman.pokedex.data.network.dto

data class PokemonListResponse(
    val count: Int,
    val next: String?,
    val results: List<NamedResourceResponse>,
)
