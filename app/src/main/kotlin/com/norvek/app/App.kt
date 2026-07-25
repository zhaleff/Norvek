package com.norvek.app

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.norvek.app.data.local.DocumentsStore
import com.norvek.app.ui.screens.Document
import com.norvek.app.ui.screens.DocumentDetailScreen
import com.norvek.app.ui.screens.FavoritesScreen
import com.norvek.app.ui.screens.HomeScreen
import com.norvek.app.ui.theme.NorvekTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

private enum class Screen { Home, Favorites, Detail }

@Composable
fun App() {
    val context = LocalContext.current
    var isDarkTheme by remember { mutableStateOf(false) }
    var currentScreen by remember { mutableStateOf(Screen.Home) }
    var selectedDocument by remember { mutableStateOf<Document?>(null) }
    val documents = remember { mutableStateListOf<Document>() }
    var isLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val saved = withContext(Dispatchers.IO) {
            DocumentsStore.allDocuments(context).first()
        }
        documents.addAll(saved)
        isLoaded = true
    }

    LaunchedEffect(isLoaded) {
        if (!isLoaded) return@LaunchedEffect
        snapshotFlow { documents.toList() }
            .distinctUntilChanged()
            .collect { list ->
                withContext(Dispatchers.IO) {
                    DocumentsStore.save(context, list)
                }
            }
    }

    NorvekTheme(darkTheme = isDarkTheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.surface,
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "screenTransition",
            ) { screen ->
                when (screen) {
                    Screen.Home -> {
                        HomeScreen(
                            isDarkTheme = isDarkTheme,
                            onToggleTheme = { isDarkTheme = !isDarkTheme },
                            onDocumentClick = { doc ->
                                selectedDocument = doc
                                currentScreen = Screen.Detail
                            },
                            onFavoritesClick = {
                                currentScreen = Screen.Favorites
                            },
                            onDocumentAdded = { doc ->
                                documents.add(0, doc)
                            },
                        )
                    }
                    Screen.Favorites -> {
                        FavoritesScreen(
                            documents = documents,
                            onDocumentClick = { doc ->
                                selectedDocument = doc
                                currentScreen = Screen.Detail
                            },
                            onHomeClick = {
                                currentScreen = Screen.Home
                            },
                            onDocumentAdded = { doc ->
                                documents.add(0, doc)
                            },
                        )
                    }
                    Screen.Detail -> {
                        selectedDocument?.let { doc ->
                            DocumentDetailScreen(
                                document = doc,
                                onBack = {
                                    currentScreen = Screen.Home
                                    selectedDocument = null
                                },
                                onToggleFavorite = { toggled ->
                                    val index = documents.indexOfFirst { it.id == toggled.id }
                                    if (index >= 0) {
                                        val updated = documents[index].copy(
                                            isFavorite = !documents[index].isFavorite,
                                        )
                                        documents[index] = updated
                                        selectedDocument = updated
                                    }
                                },
                                onDelete = { toDelete ->
                                    documents.removeAll { it.id == toDelete.id }
                                    selectedDocument = null
                                    currentScreen = Screen.Home
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
