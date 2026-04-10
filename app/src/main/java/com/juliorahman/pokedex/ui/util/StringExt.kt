package com.juliorahman.pokedex.ui.util

fun String.capitalizeFirst(): String =
    replaceFirstChar { char ->
        if (char.isLowerCase()) char.titlecase() else char.toString()
    }

fun String.capitalizeWords(): String =
    split("-", " ").joinToString(" ") { it.capitalizeFirst() }
