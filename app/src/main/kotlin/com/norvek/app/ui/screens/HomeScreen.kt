@file:Suppress("UNUSED_PARAMETER")

package com.norvek.app.ui.screens

import android.content.Intent
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.norvek.app.designsystem.AgColors
import com.norvek.app.designsystem.Spacing
import com.norvek.app.ui.components.FloatingDock
import com.norvek.app.ui.navigation.DockTab

@Composable
fun HomeScreen(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onDocumentClick: (Document) -> Unit = {},
    onFavoritesClick: () -> Unit = {},
    onDocumentAdded: (Document) -> Unit = {},
) {
    val context = LocalContext.current
    var activeTab by remember { mutableStateOf(DockTab.Home) }
    var selectedSegment by remember { mutableIntStateOf(0) }
    var documents by remember { mutableStateOf(emptyList<Document>()) }
    var isLoading by remember { mutableStateOf(true) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            context.contentResolver.takePersistableUriPermission(
                it, Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
            val cursor = context.contentResolver.query(
                it, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null
            )
            val name = cursor?.use { c ->
                if (c.moveToFirst()) c.getString(0) else "Untitled"
            } ?: "Untitled"
            val doc = Document(
                id = it.toString(),
                title = name.substringBeforeLast("."),
                lastOpened = "Just now",
                uri = it.toString(),
            )
            documents = listOf(doc) + documents
            onDocumentAdded(doc)
            isLoading = false
        }
    }

    Scaffold(
        topBar = { NorvekTopBar() },
        bottomBar = {
            FloatingDock(
                selectedTab = activeTab,
                onTabSelected = { tab ->
                    activeTab = tab
                    if (tab == DockTab.Favorites) onFavoritesClick()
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
                androidx.compose.material3.Text(
                    text = "Your library",
                    style = androidx.compose.material3.MaterialTheme.typography.headlineLarge,
                    color = AgColors.Black,
                )

                Spacer(Modifier.height(Spacing.x2))

                androidx.compose.material3.Text(
                    text = "PDFs you open will appear here",
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                    color = AgColors.Gray600,
                )

                Spacer(Modifier.height(Spacing.x10))

                SegmentedControl(
                    segments = listOf("All", "Unread", "Shared", "Latest"),
                    selectedIndex = selectedSegment,
                    onSegmentSelected = { selectedSegment = it },
                )

                Spacer(Modifier.height(Spacing.x8))

                when {
                    isLoading -> {
                        DocumentLoadingSkeleton()
                    }
                    documents.isEmpty() -> {
                        EmptyState(
                            title = "No PDFs yet",
                            subtitle = "Open a PDF to start reading",
                            actionLabel = "Open a PDF",
                            onAction = { filePickerLauncher.launch(arrayOf("application/pdf")) },
                        )
                    }
                    else -> {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            horizontalArrangement = Arrangement.spacedBy(Spacing.x4),
                            verticalArrangement = Arrangement.spacedBy(Spacing.x4),
                        ) {
                            items(documents, key = { it.id }) { document ->
                                DocumentCard(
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
}
