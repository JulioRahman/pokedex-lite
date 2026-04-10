package com.juliorahman.pokedex.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.juliorahman.pokedex.feature.home.HomeScreen
import com.juliorahman.pokedex.feature.profile.ProfileScreen

@Composable
fun MainScreen(
    innerPadding: PaddingValues,
    onNavigateToDetail: (String) -> Unit,
    onLogout: () -> Unit,
) {
    val homeBackStack = rememberNavBackStack(MainTab.Home.route)
    val profileBackStack = rememberNavBackStack(MainTab.Profile.route)

    val homeEntries = rememberHomeEntries(homeBackStack, onNavigateToDetail)
    val profileEntries = rememberProfileEntries(profileBackStack, onLogout)

    var currentTab by rememberSaveable { mutableStateOf(MainTab.Home) }
    val currentEntries =
        when (currentTab) {
            MainTab.Home -> homeEntries
            MainTab.Profile -> profileEntries
        }
    val currentBackStack =
        when (currentTab) {
            MainTab.Home -> homeBackStack
            MainTab.Profile -> profileBackStack
        }

    Scaffold(
        modifier = Modifier.consumeWindowInsets(innerPadding),
        bottomBar = {
            MainBottomBar(
                currentTab = currentTab,
                onTabSelected = { selectedTab -> currentTab = selectedTab },
            )
        },
    ) { innerPadding ->
        NavDisplay(
            modifier = Modifier.padding(innerPadding),
            entries = currentEntries,
            onBack = dropUnlessResumed {
                if (currentBackStack.size > 1) {
                    currentBackStack.removeLastOrNull()
                }
            },
        )
    }
}

@Composable
private fun rememberHomeEntries(
    backStack: NavBackStack<NavKey>,
    onNavigateToDetail: (String) -> Unit,
): List<NavEntry<NavKey>> {
    ensureTabRoot(backStack, MainTab.Home.route)
    val provider =
        entryProvider<NavKey> {
            entry<MainTabRoute.Home> {
                HomeScreen(onNavigateToDetail = onNavigateToDetail)
            }
        }

    return rememberDecoratedNavEntries(backStack, rememberMainEntryDecorators(), provider)
}

@Composable
private fun rememberProfileEntries(
    backStack: NavBackStack<NavKey>,
    onLogout: () -> Unit,
): List<NavEntry<NavKey>> {
    ensureTabRoot(backStack, MainTab.Profile.route)
    val provider =
        entryProvider<NavKey> {
            entry<MainTabRoute.Profile> {
                ProfileScreen(onLogoutSuccess = onLogout)
            }
        }

    return rememberDecoratedNavEntries(backStack, rememberMainEntryDecorators(), provider)
}

private fun ensureTabRoot(
    backStack: NavBackStack<NavKey>,
    root: MainTabRoute,
) {
    if (backStack.isEmpty()) {
        backStack.add(root)
    }
}

@Composable
private fun rememberMainEntryDecorators(): List<NavEntryDecorator<NavKey>> =
    listOf(
        rememberSaveableStateHolderNavEntryDecorator(),
        rememberViewModelStoreNavEntryDecorator(),
    )
