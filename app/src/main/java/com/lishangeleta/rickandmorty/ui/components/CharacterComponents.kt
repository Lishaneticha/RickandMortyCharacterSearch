package com.lishangeleta.rickandmorty.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import coil.compose.SubcomposeAsyncImage
import com.lishangeleta.rickandmorty.data.model.Character

@Composable
internal fun CharacterImage(character: Character, modifier: Modifier) {
    SubcomposeAsyncImage(
        model = character.image, contentDescription = "Portrait of ${character.name}",
        contentScale = ContentScale.Crop, modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
        loading = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(Modifier.size(28.dp)) } },
        error = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Image unavailable", style = MaterialTheme.typography.labelMedium) } },
    )
}

@Composable
internal fun StatusLabel(status: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(7.dp).background(when (status.lowercase()) {
            "alive" -> Color(0xFF6BBE52)
            "dead" -> Color(0xFFE47777)
            else -> Color(0xFF9AABB1)
        }, RoundedCornerShape(50)))
        Text(status.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelSmall)
    }
}
