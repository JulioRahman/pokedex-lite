package com.juliorahman.pokedex.core.data.network.dto

data class PokemonDetailResponse(
    val name: String,
    val abilities: List<AbilitySlotResponse>,
)
