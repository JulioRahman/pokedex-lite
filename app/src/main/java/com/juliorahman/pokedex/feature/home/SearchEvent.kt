package com.juliorahman.pokedex.feature.home

sealed class SearchEvent {
    data class NavigateToDetail(val name: String) : SearchEvent()
}
