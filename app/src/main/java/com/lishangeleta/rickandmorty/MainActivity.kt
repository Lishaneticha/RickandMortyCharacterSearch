package com.lishangeleta.rickandmorty

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lishangeleta.rickandmorty.ui.navigation.CharacterRoute
import com.lishangeleta.rickandmorty.ui.search.CharacterViewModel
import com.lishangeleta.rickandmorty.ui.theme.RickAndMortyCharacterSearchTheme

import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RickAndMortyCharacterSearchTheme {
                val model: CharacterViewModel = viewModel()
                CharacterRoute(model)
            }
        }
    }
}
