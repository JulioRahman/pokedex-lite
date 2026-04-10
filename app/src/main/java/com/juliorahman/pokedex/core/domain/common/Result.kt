package com.juliorahman.pokedex.core.domain.common

sealed class Result<out T, out E> {
    data class Success<out T>(val data: T, val isFromCache: Boolean = false) : Result<T, Nothing>()

    data class Error<out E>(val error: E) : Result<Nothing, E>()
}
