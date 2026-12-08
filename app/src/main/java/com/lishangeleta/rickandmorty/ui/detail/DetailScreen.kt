package com.lishangeleta.rickandmorty.ui.detail

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.lishangeleta.rickandmorty.ui.components.CharacterImage
import com.lishangeleta.rickandmorty.ui.components.StatusLabel
import com.lishangeleta.rickandmorty.util.formatCreatedDate
import com.lishangeleta.rickandmorty.data.model.Character

@Composable
internal fun DetailScreen(character: Character, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TextButton(onClick = onBack, modifier = Modifier.padding(start = 8.dp, top = 4.dp)) { Text("‹  Back to characters") }
        Text(character.name, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp).semantics { heading() })
        CharacterImage(character, Modifier.fillMaxWidth().aspectRatio(1f))
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            StatusLabel(character.status)
            DetailField("Species", character.species)
            DetailField("Origin", character.origin.name)
            if (character.type.isNotBlank()) DetailField("Type", character.type)
            HorizontalDivider()
            DetailField("Created", formatCreatedDate(character.created))
            Text("Character #${character.id} · The Rick and Morty API",
                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
internal fun DetailField(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium)
    }
}
