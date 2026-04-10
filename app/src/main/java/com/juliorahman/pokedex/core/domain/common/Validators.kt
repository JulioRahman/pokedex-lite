package com.juliorahman.pokedex.core.domain.common

private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

fun isValidEmail(email: String): Boolean = EMAIL_REGEX.matches(email)

fun normalizeEmail(email: String): String = email.trim().lowercase()
