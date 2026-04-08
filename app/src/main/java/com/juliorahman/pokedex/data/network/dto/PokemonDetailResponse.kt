package com.juliorahman.pokedex.data.network.dto

data class PokemonDetailResponse(
    val name: String,
    val abilities: List<AbilitySlotResponse>,
)
