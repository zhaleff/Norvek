package com.norvek.dev

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.ui.unit.dp
import com.norvek.dev.core.designsystem.components.FloatingNavigationBar
import com.norvek.dev.core.designsystem.theme.NorvekTheme
import com.norvek.dev.data.datastore.AnnotationDataStore
import com.norvek.dev.data.datastore.ReadingStatsDataStore
import com.norvek.dev.data.repository.FileRepositoryImpl
import com.norvek.dev.presentation.favorites.FavoritesScreen
import com.norvek.dev.presentation.home.HomeScreen
import com.norvek.dev.presentation.pdf_viewer.PdfViewerScreen
import com.norvek.dev.presentation.profile.ProfileScreen
import com.norvek.dev.presentation.recent.RecentFilesScreen
import com.norvek.dev.presentation.settings.SettingsScreen
import com.norvek.dev.presentation.settings.about.AboutScreen
import com.norvek.dev.presentation.settings.gemini.GeminiConfigScreen
import com.norvek.dev.presentation.settings.library_config.LibraryConfigScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NorvekTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NorvekApp()
                }
            }
        }
    }
}

@Composable
fun NorvekApp() {
    val context = LocalContext.current
    val repository = remember { FileRepositoryImpl(context) }
    val statsDataStore = remember { ReadingStatsDataStore(context) }
    val annotationDataStore = remember { AnnotationDataStore(context) }
    val scope = rememberCoroutineScope()
    var selectedTab by remember { mutableIntStateOf(0) }
    var fabExpanded by remember { mutableStateOf(false) }
    var currentPdfUri by remember { mutableStateOf<Uri?>(null) }
    var showProfile by remember { mutableStateOf(false) }
    var currentSettingsRoute by remember { mutableStateOf<String?>(null) }
    var showAllRecents by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(
        targetValue = if (fabExpanded) 45f else 0f,
        animationSpec = tween(300),
        label = "fabRotation"
    )
    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            scope.launch { repository.addFile(it.toString()) }
            currentPdfUri = it
            fabExpanded = false
        }
    }
    Box(modifier = Modifier.fillMaxSize()) {
        when {
            currentPdfUri != null -> {
                PdfViewerScreen(
                    uri = currentPdfUri!!,
                    onBack = { currentPdfUri = null }
                )
            }
            showProfile -> {
                ProfileScreen(onBack = { showProfile = false })
            }
            showAllRecents -> {
                RecentFilesScreen(
                    repository = repository,
                    onOpenFile = {
                        currentPdfUri = it
                        showAllRecents = false
                    }
                )
            }
            currentSettingsRoute != null -> {
                when (currentSettingsRoute) {
                    "library" -> LibraryConfigScreen(onBack = { currentSettingsRoute = null })
                    "gemini" -> GeminiConfigScreen(onBack = { currentSettingsRoute = null })
                    "about" -> AboutScreen(
                        onBack = { currentSettingsRoute = null },
                        onOpenUrl = { url ->
                            val intent = android.content.Intent(
                                android.content.Intent.ACTION_VIEW,
                                android.net.Uri.parse(url)
                            )
                            context.startActivity(intent)
                        }
                    )
                }
            }
            else -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    when (selectedTab) {
                        0 -> HomeScreen(
                            repository = repository,
                            statsDataStore = statsDataStore,
                            annotationDataStore = annotationDataStore,
                            onOpenFile = { currentPdfUri = it },
                            onProfileClick = { showProfile = true },
                            onSeeAllRecents = { showAllRecents = true },
                            onSearchClick = { /* próximamente */ }
                        )
                        1 -> RecentFilesScreen(
                            repository = repository,
                            onOpenFile = { currentPdfUri = it }
                        )
                        2 -> FavoritesScreen(
                            repository = repository,
                            onOpenFile = { currentPdfUri = it }
                        )
                        3 -> SettingsScreen(
                            onBack = { selectedTab = 0 },
                            onNavigateToLibrary = { currentSettingsRoute = "library" },
                            onNavigateToGemini = { currentSettingsRoute = "gemini" },
                            onNavigateToAbout = { currentSettingsRoute = "about" },
                            onNavigateToAppearance = { },
                            onNavigateToReader = { },
                            onNavigateToDev = { }
                        )
                    }
                    FloatingNavigationBar(
                        selectedIndex = selectedTab,
                        onTabSelected = { selectedTab = it },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(bottom = 100.dp, end = 20.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        AnimatedVisibility(
                            visible = fabExpanded,
                            enter = fadeIn(tween(200)) + scaleIn(tween(250), initialScale = 0.9f) + slideInVertically(initialOffsetY = { (it * 0.3f).toInt() }),
                            exit = fadeOut(tween(180)) + scaleOut(tween(180), targetScale = 0.9f) + slideOutVertically(targetOffsetY = { (it * 0.3f).toInt() })
                        ) {
                            Surface(
                                modifier = Modifier
                                    .padding(bottom = 16.dp)
                                    .width(IntrinsicSize.Max),
                                shape = MaterialTheme.shapes.extraLarge,
                                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                tonalElevation = 3.dp,
                                shadowElevation = 6.dp
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    FabMenuItem(Icons.Default.PictureAsPdf, "Abrir Doc") {
                                        pdfPickerLauncher.launch(arrayOf("application/pdf"))
                                    }
                                    FabMenuItem(Icons.Default.Folder, "Directorio") { fabExpanded = false }
                                    FabMenuItem(Icons.Default.BookmarkAdd, "Marcadores") { fabExpanded = false }
                                    FabMenuItem(Icons.Default.Delete, "Papelera") { fabExpanded = false }
                                }
                            }
                        }
                        FloatingActionButton(
                            onClick = { fabExpanded = !fabExpanded },
                            shape = CircleShape,
                            containerColor = if (fabExpanded)
                                MaterialTheme.colorScheme.tertiaryContainer
                            else
                                MaterialTheme.colorScheme.primaryContainer,
                            contentColor = if (fabExpanded)
                                MaterialTheme.colorScheme.onTertiaryContainer
                            else
                                MaterialTheme.colorScheme.onPrimaryContainer,
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.rotate(rotation).size(28.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FabMenuItem(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 24.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(20.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
