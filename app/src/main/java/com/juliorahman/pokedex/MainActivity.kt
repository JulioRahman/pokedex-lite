package com.juliorahman.pokedex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.juliorahman.pokedex.feature.auth.login.LoginScreen
import com.juliorahman.pokedex.feature.auth.register.RegisterScreen
import com.juliorahman.pokedex.feature.detail.DetailScreen
import com.juliorahman.pokedex.navigation.MainScreen
import com.juliorahman.pokedex.navigation.Route
import com.juliorahman.pokedex.ui.theme.PokedexTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PokedexTheme {
                val backStack = rememberNavBackStack(Route.Login)

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(
                        modifier = Modifier.consumeWindowInsets(
                            WindowInsets.safeDrawing.only(WindowInsetsSides.Top),
                        ),
                    ) {
                        NavDisplay(
                            backStack = backStack,
                            onBack = dropUnlessResumed { backStack.removeLastOrNull() },
                            entryDecorators = listOf(
                                rememberSaveableStateHolderNavEntryDecorator(),
                                rememberViewModelStoreNavEntryDecorator(),
                            ),
                            entryProvider = entryProvider {
                                entry<Route.Login> {
                                    LoginScreen(
                                        onLoginSuccess = {
                                            backStack.clear()
                                            backStack.add(Route.Main)
                                        },
                                        onNavigateToRegister = {
                                            backStack.add(Route.Register)
                                        },
                                    )
                                }

                                entry<Route.Register> {
                                    RegisterScreen(
                                        onRegisterSuccess = {
                                            backStack.removeLastOrNull()
                                        },
                                    )
                                }

                                entry<Route.Main> {
                                    MainScreen(
                                        innerPadding = innerPadding,
                                        onNavigateToDetail = { name ->
                                            backStack.add(Route.Detail(name))
                                        },
                                    )
                                }

                                entry<Route.Detail> { detailRoute ->
                                    DetailScreen(name = detailRoute.name)
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}
