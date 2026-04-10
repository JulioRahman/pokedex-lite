package com.juliorahman.pokedex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.juliorahman.pokedex.core.data.local.SessionManager
import com.juliorahman.pokedex.feature.auth.login.LoginScreen
import com.juliorahman.pokedex.feature.auth.register.RegisterScreen
import com.juliorahman.pokedex.feature.detail.DetailScreen
import com.juliorahman.pokedex.navigation.MainScreen
import com.juliorahman.pokedex.navigation.Route
import com.juliorahman.pokedex.ui.theme.PokedexTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PokedexTheme {
                var startDestination by remember { mutableStateOf<Route?>(null) }

                LaunchedEffect(Unit) {
                    val sessionEmail = sessionManager.getSession().first()
                    startDestination =
                        if (sessionEmail.isNullOrBlank())
                            Route.Login
                        else
                            Route.Main
                }

                if (startDestination == null) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                    return@PokedexTheme
                }

                val backStack = rememberNavBackStack(startDestination!!)

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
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
                                        onLogout = {
                                            backStack.clear()
                                            backStack.add(Route.Login)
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
