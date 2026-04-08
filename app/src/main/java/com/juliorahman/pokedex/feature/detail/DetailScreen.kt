package com.juliorahman.pokedex.feature.detail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun DetailScreen(
    name: String,
    viewModel: DetailViewModel =
        hiltViewModel<DetailViewModel, DetailViewModel.Factory>(
            creationCallback = { factory ->
                factory.create(name)
            },
        ),
) {
    val uiState by viewModel.uiState.collectAsState()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        when {
            uiState.isLoading -> {
                CircularProgressIndicator()
            }

            uiState.error != null -> {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = uiState.error.orEmpty(),
                        textAlign = TextAlign.Center,
                    )
                    Button(
                        onClick = viewModel::retry,
                        modifier = Modifier.padding(top = 12.dp),
                    ) {
                        Text(text = "Retry")
                    }
                }
            }

            uiState.pokemonDetail != null -> {
                val pokemonDetail = uiState.pokemonDetail

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                ) {
                    Text(
                        text =
                            pokemonDetail?.name?.replaceFirstChar { char ->
                                if (char.isLowerCase()) char.titlecase() else char.toString()
                            } ?: name,
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Text(
                        text = "Abilities",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 16.dp),
                    )
                    pokemonDetail?.abilities?.forEach { ability ->
                        Text(
                            text = ability,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            }
        }
    }
}
