@file:Suppress("UNUSED_PARAMETER")

package com.norvek.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.norvek.app.designsystem.AgColors
import com.norvek.app.designsystem.Spacing
import com.norvek.app.ui.components.FloatingDock
import com.norvek.app.ui.navigation.DockTab

@Composable
fun FavoritesScreen(
    documents: List<Document>,
    onDocumentClick: (Document) -> Unit,
    onHomeClick: () -> Unit,
    onDocumentAdded: (Document) -> Unit = {},
) {
    var activeTab by remember { mutableStateOf(DockTab.Favorites) }
    val favorites = remember(documents) { documents.filter { it.isFavorite } }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        uri?.let {
            onDocumentAdded(
                Document(
                    id = it.toString(),
                    title = it.lastPathSegment ?: "Document",
                    lastOpened = "just now",
                    uri = it.toString(),
                ),
            )
        }
    }

    Scaffold(
        topBar = { NorvekTopBar() },
        bottomBar = {
            FloatingDock(
                selectedTab = activeTab,
                onTabSelected = { tab ->
                    activeTab = tab
                    if (tab == DockTab.Home) onHomeClick()
                },
            )
        },
        floatingActionButton = {
            NorvekExtendedFab(onClick = { filePickerLauncher.launch(arrayOf("application/pdf")) })
        },
        containerColor = AgColors.White,
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = Spacing.x6)
                    .padding(top = Spacing.x8),
            ) {
                Text(
                    text = "Favorites",
                    style = androidx.compose.material3.MaterialTheme.typography.headlineLarge,
                    color = AgColors.Black,
                )

                Spacer(Modifier.height(Spacing.x2))

                Text(
                    text = "PDFs you've saved for later",
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                    color = AgColors.Gray600,
                )

                Spacer(Modifier.height(Spacing.x8))

                if (favorites.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "No favorites yet",
                                style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                                color = AgColors.Black,
                            )

                            Spacer(Modifier.height(Spacing.x2))

                            Text(
                                text = "PDFs you save will appear here",
                                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                                color = AgColors.Gray500,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(Spacing.x4),
                    ) {
                        items(favorites, key = { it.id }) { document ->
                            FavoriteDocumentCard(
                                document = document,
                                onClick = { onDocumentClick(document) },
                            )
                        }
                    }
                }
            }
        }
    }
}
