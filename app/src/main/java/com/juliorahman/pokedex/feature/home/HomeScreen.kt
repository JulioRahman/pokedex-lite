package com.juliorahman.pokedex.feature.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.juliorahman.pokedex.R
import com.juliorahman.pokedex.ui.component.OfflineBanner
import com.juliorahman.pokedex.ui.util.capitalizeFirst

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToDetail: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lazyListState = rememberLazyListState()
    val listErrorRes = uiState.errorRes
    val normalizedSearchQuery = uiState.searchQuery.trim()
    val filteredPokemon =
        if (normalizedSearchQuery.isBlank()) {
            uiState.pokemonList
        } else {
            uiState.pokemonList.filter { pokemon ->
                pokemon.name.contains(normalizedSearchQuery, ignoreCase = true)
            }
        }
    val isFiltering = normalizedSearchQuery.isNotBlank()
    val canAutoLoadMore =
        !isFiltering &&
            !uiState.isLoading &&
            !uiState.isLoadingMore &&
            !uiState.isLoadMoreError &&
            uiState.canLoadMore &&
            filteredPokemon.isNotEmpty()

    LaunchedEffect(viewModel) {
        viewModel.searchEvent.collect { event ->
            when (event) {
                is SearchEvent.NavigateToDetail -> onNavigateToDetail(event.name)
            }
        }
    }

    LaunchedEffect(lazyListState, canAutoLoadMore, filteredPokemon.size) {
        if (!canAutoLoadMore) return@LaunchedEffect

        snapshotFlow { lazyListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .collect { lastVisibleItemIndex ->
                if (lastVisibleItemIndex == null) return@collect

                if (lastVisibleItemIndex >= filteredPokemon.lastIndex) {
                    viewModel.loadMore()
                }
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.home_title)) })
        },
    ) { contentPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::onSearchQueryChanged,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    placeholder = {
                        Text(stringResource(R.string.search_pokemon_placeholder_filter_or_exact))
                    },
                    trailingIcon = {
                        IconButton(onClick = viewModel::searchPokemon) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { viewModel.searchPokemon() }),
                    singleLine = true,
                )

                uiState.searchError?.let { searchError ->
                    Text(
                        text = stringResource(searchError),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                ) {
                    when {
                        uiState.isLoading && uiState.pokemonList.isEmpty() -> {
                            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                        }

                        uiState.errorRes != null && uiState.pokemonList.isEmpty() -> {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                uiState.errorRes?.let { errorRes ->
                                    Text(
                                        text = stringResource(errorRes),
                                        textAlign = TextAlign.Center,
                                    )
                                }
                                Button(
                                    onClick = viewModel::refresh,
                                    modifier = Modifier.padding(top = 12.dp),
                                ) {
                                    Text(stringResource(R.string.retry_button))
                                }
                            }
                        }

                        else -> {
                            PullToRefreshBox(
                                modifier = Modifier.fillMaxSize(),
                                isRefreshing = uiState.isLoading,
                                onRefresh = viewModel::refresh,
                            ) {
                                if (isFiltering && filteredPokemon.isEmpty()) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        Text(
                                            text = stringResource(R.string.search_pokemon_empty_filtered),
                                            modifier = Modifier
                                                .align(Alignment.Center)
                                                .padding(horizontal = 24.dp),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                } else {
                                    LazyColumn(
                                        modifier = Modifier.fillMaxSize(),
                                        state = lazyListState,
                                    ) {
                                        itemsIndexed(filteredPokemon) { index, pokemon ->
                                            Text(
                                                text = pokemon.name.capitalizeFirst(),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { onNavigateToDetail(pokemon.name) }
                                                    .padding(16.dp),
                                            )

                                            if (index < filteredPokemon.lastIndex) {
                                                HorizontalDivider()
                                            }
                                        }

                                        if (uiState.isLoadingMore) {
                                            item {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(16.dp),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    CircularProgressIndicator()
                                                }
                                            }
                                        }

                                        if (!isFiltering && listErrorRes != null && uiState.pokemonList.isNotEmpty()) {
                                            item {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(16.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                ) {
                                                    Text(
                                                        text = stringResource(listErrorRes),
                                                        color = MaterialTheme.colorScheme.error,
                                                        textAlign = TextAlign.Center,
                                                    )
                                                    Button(
                                                        onClick = {
                                                            if (uiState.isLoadMoreError) {
                                                                viewModel.retryLoadMore()
                                                            } else {
                                                                viewModel.refresh()
                                                            }
                                                        },
                                                        modifier = Modifier.padding(top = 12.dp),
                                                    ) {
                                                        Text(stringResource(R.string.retry_button))
                                                    }
                                                }
                                            }
                                        }

                                        if (uiState.isOffline) {
                                            item {
                                                Spacer(modifier = Modifier.height(72.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (uiState.isOffline) {
                OfflineBanner(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }
        }
    }
}
