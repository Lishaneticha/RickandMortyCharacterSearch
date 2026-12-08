package com.lishangeleta.rickandmorty.ui.search

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import com.lishangeleta.rickandmorty.ui.components.CharacterImage
import com.lishangeleta.rickandmorty.ui.components.StatusLabel
import com.lishangeleta.rickandmorty.data.model.Character

@Composable
internal fun SearchScreen(
    state: SearchUiState,
    onQuery: (String) -> Unit,
    onStatus: (String) -> Unit,
    onSelect: (Character) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
) {
    val gridState = rememberLazyGridState()
    LaunchedEffect(state.query, state.status) { gridState.scrollToItem(0) }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(horizontal = 20.dp).padding(top = 20.dp)) {
            Text("THE MULTIVERSE FIELD GUIDE", style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary)
            Text("Rick & Morty", style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
            Text("Find a familiar face. Discover a new dimension.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp))
            OutlinedTextField(
                value = state.query, onValueChange = onQuery, singleLine = true,
                label = { Text("Search characters") }, placeholder = { Text("Try Rick, Morty, or Summer") },
                trailingIcon = { if (state.query.isNotEmpty()) TextButton(onClick = { onQuery("") }) { Text("Clear") } },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth(),
            )
            FlowRow(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("", "Alive", "Dead", "unknown").forEach { status ->
                    FilterChip(selected = state.status == status, onClick = { onStatus(status) },
                        label = { Text(if (status.isEmpty()) "All" else status.replaceFirstChar { it.uppercase() }) })
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (state.query.isBlank()) "Explore characters" else "Search results",
                    style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
                Text(if (state.loading && state.characters.isEmpty()) "Searching…" else "${state.total} found",
                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        when {
            state.error != null && state.characters.isEmpty() -> MessagePanel("Lost in the multiverse", state.error, onRetry)
            !state.loading && state.characters.isEmpty() -> MessagePanel(
                "No characters found", "Try another name or change the status filter.", null,
            )
            else -> androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                columns = GridCells.Adaptive(150.dp), state = gridState,
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(state.characters, key = { it.id }) { character -> CharacterCard(character) { onSelect(character) } }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        state.error?.let { Text(it, modifier = Modifier.padding(12.dp)) }
                        when {
                            state.error != null -> OutlinedButton(onClick = onRetry) { Text("Try again") }
                            state.hasNext -> OutlinedButton(onClick = onLoadMore, enabled = !state.loading) {
                                Text(if (state.loading) "Loading…" else "Load more characters")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun CharacterCard(character: Character, onClick: () -> Unit) {
    Card(onClick = onClick, shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        CharacterImage(character, Modifier.fillMaxWidth().aspectRatio(1f))
        Column(Modifier.padding(12.dp)) {
            StatusLabel(character.status)
            Text(character.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 6.dp))
            Text(character.species, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 3.dp))
        }
    }
}

@Composable
internal fun ColumnScope.MessagePanel(title: String, message: String, retry: (() -> Unit)?) {
    Column(Modifier.fillMaxWidth().weight(1f).padding(32.dp), verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        Text(message, modifier = Modifier.padding(vertical = 12.dp), style = MaterialTheme.typography.bodyMedium)
        retry?.let { Button(onClick = it) { Text("Try again") } }
    }
}
