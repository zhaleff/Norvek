package com.norvek.dev.presentation.recent

import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.norvek.dev.data.repository.FileRepositoryImpl
import com.norvek.dev.domain.model.RecentFile
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

// ── FILTROS ───────────────────────────────────────────────────────────────────

private enum class RecentFilter { ALL, FAVORITES, TODAY }

// ── SCREEN ────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecentFilesScreen(
    repository: FileRepositoryImpl,
    onOpenFile: (Uri) -> Unit
) {
    val allFiles by repository.getRecentFiles().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var activeFilter by remember { mutableStateOf(RecentFilter.ALL) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val filtered = remember(allFiles, activeFilter) {
        when (activeFilter) {
            RecentFilter.ALL       -> allFiles
            RecentFilter.FAVORITES -> allFiles.filter { it.isFavorite }
            RecentFilter.TODAY     -> allFiles.filter { isToday(it.timestamp) }
        }
    }

    // Agrupación: los 2 más recientes como "hero", luego por fecha
    val heroFiles   = filtered.take(2)
    val restByGroup = filtered.drop(2).groupBy { groupLabel(it.timestamp) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Recientes",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${filtered.size} documentos",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { /* search */ }) {
                        Icon(
                            Icons.Outlined.Refresh,
                            contentDescription = "Buscar",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(
                            Icons.Outlined.Delete,
                            contentDescription = "Eliminar todo",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(bottom = 90.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {

            // ── FILTER CHIPS ─────────────────────────────────────────────
            item {
                FilterChipsRow(
                    activeFilter = activeFilter,
                    onFilterChange = { activeFilter = it }
                )
                Spacer(Modifier.height(8.dp))
            }

            // ── HERO SECTION ─────────────────────────────────────────────
            if (heroFiles.isNotEmpty()) {
                item {
                    RecentSectionLabel(
                        label = "ABIERTOS RECIENTEMENTE",
                        modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 12.dp)
                    )
                }
                item {
                    HeroFilesRow(
                        files = heroFiles,
                        onOpenFile = onOpenFile,
                        onToggleFavorite = { scope.launch { repository.toggleFavorite(it) } },
                        onDelete = { scope.launch { repository.removeFile(it) } }
                    )
                    Spacer(Modifier.height(24.dp))
                }
            }

            // ── GRUPOS POR FECHA ─────────────────────────────────────────
            restByGroup.forEach { (label, files) ->
                item(key = "header_$label") {
                    RecentSectionLabel(
                        label = "HISTORIAL — ${label.uppercase()}",
                        modifier = Modifier.padding(
                            start = 24.dp, end = 24.dp,
                            bottom = 10.dp, top = 4.dp
                        )
                    )
                }
                items(files, key = { it.uri }) { file ->
                    RecentListItem(
                        file = file,
                        onOpenFile = { onOpenFile(Uri.parse(file.uri)) },
                        onToggleFavorite = { scope.launch { repository.toggleFavorite(file.uri) } },
                        onDelete = { scope.launch { repository.removeFile(file.uri) } },
                        modifier = Modifier.padding(
                            start = 24.dp, end = 24.dp, bottom = 8.dp
                        )
                    )
                }
                item(key = "spacer_$label") { Spacer(Modifier.height(12.dp)) }
            }

            // ── EMPTY STATE ───────────────────────────────────────────────
            if (filtered.isEmpty()) {
                item { RecentEmptyState(filter = activeFilter) }
            }
        }
    }

    // ── DELETE ALL DIALOG ─────────────────────────────────────────────────────
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = {
                Text(
                    "Limpiar historial",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    "Se eliminarán todos los documentos del historial. Esta acción no se puede deshacer.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch { repository.clearAll() }
                        showDeleteDialog = false
                    }
                ) {
                    Text(
                        "Eliminar",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancelar")
                }
            },
            shape = RoundedCornerShape(28.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    }
}

// ── FILTER CHIPS ROW ──────────────────────────────────────────────────────────

@Composable
private fun FilterChipsRow(
    activeFilter: RecentFilter,
    onFilterChange: (RecentFilter) -> Unit
) {
    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChipItem(
            label = "Todos",
            icon = Icons.Outlined.Refresh,
            selected = activeFilter == RecentFilter.ALL,
            onClick = { onFilterChange(RecentFilter.ALL) }
        )

        FilterChipItem(
            label = "Hoy",
            icon = Icons.Outlined.AccessTime,
            selected = activeFilter == RecentFilter.TODAY,
            onClick = { onFilterChange(RecentFilter.TODAY) }
        )
    }
}

@Composable
private fun FilterChipItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    selectedIcon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
            )
        },
        leadingIcon = {
            Icon(
                imageVector = if (selected && selectedIcon != null) selectedIcon else icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
        },
        shape = RoundedCornerShape(20.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onSecondaryContainer
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = MaterialTheme.colorScheme.outlineVariant,
            selectedBorderColor = MaterialTheme.colorScheme.secondaryContainer,
            borderWidth = 0.5.dp,
            selectedBorderWidth = 0.dp
        )
    )
}

// ── SECTION LABEL ─────────────────────────────────────────────────────────────

@Composable
private fun RecentSectionLabel(
    label: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.sp,
        modifier = modifier
    )
}

// ── HERO FILES ROW ────────────────────────────────────────────────────────────

@Composable
private fun HeroFilesRow(
    files: List<RecentFile>,
    onOpenFile: (Uri) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        files.forEach { file ->
            HeroFileCard(
                file = file,
                onClick = { onOpenFile(Uri.parse(file.uri)) },
                onToggleFavorite = { onToggleFavorite(file.uri) },
                onDelete = { onDelete(file.uri) }
            )
        }
    }
}

@Composable
private fun HeroFileCard(
    file: RecentFile,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit
) {
    val progress = if (file.pageCount > 0 && file.currentPage > 0)
        file.currentPage.toFloat() / file.pageCount else 0f

    Surface(
        onClick = onClick,
        modifier = Modifier.width(220.dp),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp
    ) {
        Column {
            // Thumbnail zone
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.PictureAsPdf,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )
                // Barra de progreso inferior del thumbnail
                if (progress > 0f) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .height(3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.outlineVariant)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress)
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                }
            }

            // Info zone
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = file.name.removeSuffix(".pdf"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.PictureAsPdf,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = buildString {
                            if (file.currentPage > 0 && file.pageCount > 0) {
                                append("Pág. ${file.currentPage} de ${file.pageCount}")
                                append(" · ${(progress * 100).toInt()}%")
                            } else if (file.pageCount > 0) {
                                append("${file.pageCount} págs.")
                            } else {
                                append(formatRelativeTime(file.timestamp))
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(Modifier.height(12.dp))

                // Actions row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Continuar / Abrir
                    Surface(
                        onClick = onClick,
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(vertical = 6.dp)
                        ) {
                            Text(
                                text = if (progress > 0f) "Continuar" else "Abrir",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    // Favorito
                    Surface(
                        onClick = onToggleFavorite,
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (file.isFavorite) Icons.Filled.Bookmark
                                              else Icons.Outlined.BookmarkBorder,
                                contentDescription = "Favorito",
                                modifier = Modifier.size(16.dp),
                                tint = if (file.isFavorite) MaterialTheme.colorScheme.primary
                                       else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    // Eliminar
                    Surface(
                        onClick = onDelete,
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Eliminar",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

// ── RECENT LIST ITEM ──────────────────────────────────────────────────────────

@Composable
private fun RecentListItem(
    file: RecentFile,
    onOpenFile: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = if (file.pageCount > 0 && file.currentPage > 0)
        file.currentPage.toFloat() / file.pageCount else 0f

    val favColor by animateColorAsState(
        targetValue = if (file.isFavorite) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(200),
        label = "favColor"
    )

    Surface(
        onClick = onOpenFile,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 0.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 10.dp, top = 14.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Icon container
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.PictureAsPdf,
                            contentDescription = null,
                            modifier = Modifier.size(26.dp),
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }

                // Text content
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = file.name.removeSuffix(".pdf"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = buildString {
                            if (file.pageCount > 0) append("${file.pageCount} págs.")
                            append(" · ")
                            append(formatRelativeTime(file.timestamp))
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Actions
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = if (file.isFavorite) Icons.Filled.Bookmark
                                      else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Favorito",
                        modifier = Modifier.size(18.dp),
                        tint = favColor
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "Eliminar",
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Progress bar inferior (solo si hay progreso)
            if (progress > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 74.dp, end = 14.dp)
                        .padding(bottom = 10.dp)
                        .height(2.dp)
                        .clip(RoundedCornerShape(1.dp))
                        .background(MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
            }
        }
    }
}

// ── EMPTY STATE ───────────────────────────────────────────────────────────────

@Composable
private fun RecentEmptyState(filter: RecentFilter) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 80.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.size(96.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = when (filter) {
                        RecentFilter.FAVORITES -> Icons.Outlined.BookmarkBorder
                        RecentFilter.TODAY     -> Icons.Outlined.AccessTime
                        else                   -> Icons.Outlined.PictureAsPdf
                    },
                    contentDescription = null,
                    modifier = Modifier.size(40.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
        Text(
            text = when (filter) {
                RecentFilter.FAVORITES -> "Sin favoritos aún"
                RecentFilter.TODAY     -> "Nada abierto hoy"
                else                   -> "Sin documentos recientes"
            },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = when (filter) {
                RecentFilter.FAVORITES -> "Marca documentos con ★ para verlos aquí"
                RecentFilter.TODAY     -> "Abre un PDF para empezar"
                else                   -> "Los PDFs que abras aparecerán aquí"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ── UTILS ─────────────────────────────────────────────────────────────────────

private fun formatRelativeTime(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    return when {
        diff < 60_000L      -> "Ahora"
        diff < 3_600_000L   -> "${diff / 60_000} min"
        diff < 86_400_000L  -> "${diff / 3_600_000} h"
        diff < 172_800_000L -> "Ayer"
        else -> SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(timestamp))
    }
}

private fun groupLabel(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    return when {
        diff < 86_400_000L  -> "Hoy"
        diff < 172_800_000L -> "Ayer"
        diff < 604_800_000L -> "Esta semana"
        else -> SimpleDateFormat("MMMM", Locale("es")).format(Date(timestamp))
            .replaceFirstChar { it.uppercase() }
    }
}

private fun isToday(timestamp: Long): Boolean {
    val diff = System.currentTimeMillis() - timestamp
    return diff < 86_400_000L
}
