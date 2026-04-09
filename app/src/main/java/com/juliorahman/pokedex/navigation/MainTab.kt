package com.juliorahman.pokedex.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

enum class MainTab(
    val label: String,
    val icon: ImageVector,
    val route: MainTabRoute,
) {
    Home(
        label = "Home",
        icon = Icons.Default.Home,
        route = MainTabRoute.Home,
    ),

    Profile(
        label = "Profile",
        icon = Icons.Default.Person,
        route = MainTabRoute.Profile,
    ),
}

sealed interface MainTabRoute : NavKey {
    @Serializable
    data object Home : MainTabRoute

    @Serializable
    data object Profile : MainTabRoute
}
