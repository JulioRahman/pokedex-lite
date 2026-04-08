package com.juliorahman.pokedex.feature.home

import androidx.annotation.StringRes
import com.juliorahman.pokedex.R
import com.juliorahman.pokedex.core.domain.common.PokemonError

@StringRes
fun PokemonError.toHomeErrorRes(isLoadingMore: Boolean): Int =
    when (this) {
        PokemonError.NETWORK_ERROR ->
            if (isLoadingMore)
                R.string.error_load_more_pokemon
            else
                R.string.error_load_pokemon

        PokemonError.POKEMON_NOT_FOUND ->
            R.string.error_pokemon_not_found
    }
