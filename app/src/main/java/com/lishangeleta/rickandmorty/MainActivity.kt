4package com.lishangeleta.rickandmorty

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.SubcomposeAsyncImage
import com.lishangeleta.rickandmorty.data.Character
import com.lishangeleta.rickandmorty.ui.theme.RickAndMortyCharacterSearchTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RickAndMortyCharacterSearchTheme {
                val model: CharacterViewModel = viewModel()
                val state by model.state.collectAsStateWithLifecycle()
                CharacterApp(state, model::setQuery, model::setStatus, model::select, model::loadMore, model::retry)
            }
        }
    }
}

@Composable
fun CharacterApp(
    state: SearchUiState,
    onQuery: (String) -> Unit,
    onStatus: (String) -> Unit,
    onSelect: (Character?) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    BackHandler(enabled = state.selected != null) { onSelect(null) }
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            // Keep the grid composed under details so scroll position survives back navigation.
            Box(if (state.selected != null) Modifier.clearAndSetSemantics {} else Modifier) {
                SearchScreen(state, onQuery, onStatus, { character ->
                    focusManager.clearFocus()
                    keyboard?.hide()
                    onSelect(character)
                }, onLoadMore, onRetry)
            }
            state.selected?.let { character ->
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    DetailScreen(character) { onSelect(null) }
                }
            }
        }
    }
}

@Composable
private fun SearchScreen(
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
private fun CharacterCard(character: Character, onClick: () -> Unit) {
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
private fun CharacterImage(character: Character, modifier: Modifier) {
    SubcomposeAsyncImage(
        model = character.image, contentDescription = "Portrait of ${character.name}",
        contentScale = ContentScale.Crop, modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
        loading = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(Modifier.size(28.dp)) } },
        error = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Image unavailable", style = MaterialTheme.typography.labelMedium) } },
    )
}

@Composable
private fun StatusLabel(status: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(7.dp).background(when (status.lowercase()) {
            "alive" -> Color(0xFF6BBE52)
            "dead" -> Color(0xFFE47777)
            else -> Color(0xFF9AABB1)
        }, RoundedCornerShape(50)))
        Text(status.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun DetailScreen(character: Character, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TextButton(onClick = onBack, modifier = Modifier.padding(start = 8.dp, top = 4.dp)) { Text("‹  Back to characters") }
        Text(character.name, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp).semantics { heading() })
        CharacterImage(character, Modifier.fillMaxWidth().aspectRatio(1f))
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            StatusLabel(character.status)
            DetailField("Species", character.species)
            DetailField("Origin", character.origin)
            if (character.type.isNotBlank()) DetailField("Type", character.type)
            HorizontalDivider()
            DetailField("Created", formatCreatedDate(character.created))
            Text("Character #${character.id} · The Rick and Morty API",
                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun DetailField(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun ColumnScope.MessagePanel(title: String, message: String, retry: (() -> Unit)?) {
    Column(Modifier.fillMaxWidth().weight(1f).padding(32.dp), verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        Text(message, modifier = Modifier.padding(vertical = 12.dp), style = MaterialTheme.typography.bodyMedium)
        retry?.let { Button(onClick = it) { Text("Try again") } }
    }
}
