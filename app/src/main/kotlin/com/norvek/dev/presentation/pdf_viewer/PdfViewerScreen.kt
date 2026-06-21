package com.norvek.dev.presentation.pdf_viewer

import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.text.format.Formatter
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.compose.ui.viewinterop.AndroidView
import com.github.barteksc.pdfviewer.PDFView
import com.github.barteksc.pdfviewer.util.FitPolicy
import com.shockwave.pdfium.PdfDocument
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

// ─────────────────────────────────────────────────────────────────────────────
// MODELOS DE ESTADO
// ─────────────────────────────────────────────────────────────────────────────

data class PdfReaderState(
    val currentPage: Int = 0,
    val totalPages: Int = 0,
    val isNightMode: Boolean = false,
    val isHorizontal: Boolean = false,
    val isPageSnap: Boolean = true,
    val keepScreenOn: Boolean = true,
    val controlsVisible: Boolean = true,
    val topBarScrolled: Boolean = false,
    val showSearch: Boolean = false,
    val showToc: Boolean = false,
    val showMenu: Boolean = false,
    val showJumpDialog: Boolean = false,
    val showInfoDialog: Boolean = false,
    val searchQuery: String = "",
) {
    val progress: Float get() =
        if (totalPages > 0) (currentPage + 1).toFloat() / totalPages.toFloat() else 0f
    val progressPercent: Int get() = (progress * 100).roundToInt()
    val estimatedMinutes: Int get() =
        if (totalPages > 0) ((totalPages - currentPage - 1) * 1.5f).roundToInt() else 0
}

// ─────────────────────────────────────────────────────────────────────────────
// PANTALLA PRINCIPAL
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfViewerScreen(uri: Uri, onBack: () -> Unit) {
    val context = LocalContext.current
    val currentView = LocalView.current
    val scope = rememberCoroutineScope()

    var state by remember { mutableStateOf(PdfReaderState()) }
    var pdfViewRef by remember { mutableStateOf<PDFView?>(null) }
    var pdfMeta by remember { mutableStateOf<PdfDocument.Meta?>(null) }
    var pdfBookmarks by remember { mutableStateOf<List<PdfDocument.Bookmark>>(emptyList()) }

    val fileDetails = remember(uri) {
        var name = "Documento"
        var size = ""
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (cursor.moveToFirst()) {
                if (nameIdx >= 0) name = cursor.getString(nameIdx)
                if (sizeIdx >= 0) size = Formatter.formatShortFileSize(context, cursor.getLong(sizeIdx))
            }
        }
        name to size
    }

    // Auto-hide: reinicia el timer cada vez que controlsVisible se pone en true
    LaunchedEffect(state.controlsVisible) {
        if (state.controlsVisible) {
            delay(4000L)
            state = state.copy(controlsVisible = false)
        }
    }

    // Mantener pantalla encendida
    DisposableEffect(state.keepScreenOn) {
        currentView.keepScreenOn = state.keepScreenOn
        onDispose { currentView.keepScreenOn = false }
    }

    // Bottom Sheet states para TOC y Menú
    val tocSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    val menuSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                if (state.isNightMode) Color.Black
                else MaterialTheme.colorScheme.surfaceVariant
            )
    ) {
        // ── Capa 1: PDF ──────────────────────────────────────────────────────
        PdfBaseLayer(
            uri = uri,
            state = state,
            onPdfViewCreated = { pdfViewRef = it },
            onPagesLoaded = { pages, meta, bookmarks ->
                totalPages@ state = state.copy(totalPages = pages)
                pdfMeta = meta
                pdfBookmarks = bookmarks
            },
            onPageChanged = { page -> state = state.copy(currentPage = page) },
            onTap = {
                state = state.copy(controlsVisible = !state.controlsVisible)
            }
        )

        // ── Capa 2: Top App Bar ───────────────────────────────────────────────
        AnimatedVisibility(
            visible = state.controlsVisible,
            enter = fadeIn(tween(200)) + slideInVertically(
                tween(400, easing = FastOutSlowInEasing),
                initialOffsetY = { -it }
            ),
            exit = fadeOut(tween(200)) + slideOutVertically(
                tween(300, easing = LinearOutSlowInEasing),
                targetOffsetY = { -it }
            ),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            AdaptiveTopAppBar(
                fileName = fileDetails.first,
                fileSize = fileDetails.second,
                isScrolled = state.topBarScrolled,
                onBack = onBack,
                onSearch = { state = state.copy(showSearch = true) },
                onMenu = { state = state.copy(showMenu = true) }
            )
        }

        // ── Capa 3: Progress Strip ────────────────────────────────────────────
        AnimatedVisibility(
            visible = state.controlsVisible,
            enter = fadeIn(tween(250, delayMillis = 50)) + slideInVertically(
                tween(420, easing = FastOutSlowInEasing),
                initialOffsetY = { -it }
            ),
            exit = fadeOut(tween(200)) + slideOutVertically(
                tween(280, easing = LinearOutSlowInEasing),
                targetOffsetY = { -it }
            ),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(
                    top = if (state.topBarScrolled) 56.dp else 64.dp
                )
        ) {
            ReadingProgressStrip(state = state)
        }

        // ── Capa 4: Page Scroll Indicator (lateral) ───────────────────────────
        AnimatedVisibility(
            visible = state.controlsVisible && state.totalPages > 1,
            enter = fadeIn(tween(300, delayMillis = 100)) + slideInHorizontally(
                tween(400, easing = FastOutSlowInEasing),
                initialOffsetX = { it }
            ),
            exit = fadeOut(tween(200)) + slideOutHorizontally(
                tween(280),
                targetOffsetX = { it }
            ),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 8.dp)
        ) {
            PageScrollIndicator(
                currentPage = state.currentPage,
                totalPages = state.totalPages
            )
        }

        // ── Capa 5: Floating Navigation Controls ─────────────────────────────
        AnimatedVisibility(
            visible = state.controlsVisible,
            enter = fadeIn(tween(200, delayMillis = 80)) + slideInVertically(
                tween(420, easing = FastOutSlowInEasing),
                initialOffsetY = { it }
            ),
            exit = fadeOut(tween(200)) + slideOutVertically(
                tween(300, easing = LinearOutSlowInEasing),
                targetOffsetY = { it }
            ),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            FloatingNavigationControls(
                currentPage = state.currentPage,
                totalPages = state.totalPages,
                onPrevious = {
                    val target = (state.currentPage - 1).coerceAtLeast(0)
                    pdfViewRef?.jumpTo(target, true)
                },
                onNext = {
                    val target = (state.currentPage + 1).coerceAtMost(state.totalPages - 1)
                    pdfViewRef?.jumpTo(target, true)
                },
                onJumpToPage = { state = state.copy(showJumpDialog = true) },
                onOpenToc = { state = state.copy(showToc = true) }
            )
        }

        // ── Capa 6: Search Overlay ────────────────────────────────────────────
        AnimatedVisibility(
            visible = state.showSearch,
            enter = fadeIn(tween(200)) + slideInVertically(
                tween(450, easing = FastOutSlowInEasing),
                initialOffsetY = { -it / 3 }
            ),
            exit = fadeOut(tween(200)) + slideOutVertically(
                tween(300),
                targetOffsetY = { -it / 3 }
            )
        ) {
            SearchOverlay(
                query = state.searchQuery,
                totalPages = state.totalPages,
                onQueryChange = { state = state.copy(searchQuery = it) },
                onClose = { state = state.copy(showSearch = false, searchQuery = "") },
                onJumpToPage = { pdfViewRef?.jumpTo(it, true) }
            )
        }
    }

    // ── Sheets ────────────────────────────────────────────────────────────────
    if (state.showToc) {
        TableOfContentsSheet(
            bookmarks = pdfBookmarks,
            currentPage = state.currentPage,
            sheetState = tocSheetState,
            onDismiss = { state = state.copy(showToc = false) },
            onBookmarkClick = { page ->
                pdfViewRef?.jumpTo(page, true)
                state = state.copy(showToc = false)
            }
        )
    }

    if (state.showMenu) {
        OptionsMenuSheet(
            state = state,
            fileName = fileDetails.first,
            fileSize = fileDetails.second,
            sheetState = menuSheetState,
            onDismiss = { state = state.copy(showMenu = false) },
            onNightModeChange = { state = state.copy(isNightMode = it, showMenu = false) },
            onScreenOnChange = { state = state.copy(keepScreenOn = it) },
            onHorizontalChange = { state = state.copy(isHorizontal = it, showMenu = false) },
            onShowToc = { state = state.copy(showMenu = false, showToc = true) },
            onShowInfo = { state = state.copy(showMenu = false, showInfoDialog = true) },
            onShare = {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                }
                context.startActivity(Intent.createChooser(intent, "Compartir PDF"))
                state = state.copy(showMenu = false)
            }
        )
    }

    if (state.showJumpDialog) {
        JumpToPageDialog(
            totalPages = state.totalPages,
            onDismiss = { state = state.copy(showJumpDialog = false) },
            onConfirm = { page ->
                pdfViewRef?.jumpTo(page, true)
                state = state.copy(showJumpDialog = false)
            }
        )
    }

    if (state.showInfoDialog) {
        DocumentInfoDialog(
            fileName = fileDetails.first,
            fileSize = fileDetails.second,
            pages = state.totalPages,
            meta = pdfMeta,
            onDismiss = { state = state.copy(showInfoDialog = false) }
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// CAPA 1 — PDF BASE LAYER
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun PdfBaseLayer(
    uri: Uri,
    state: PdfReaderState,
    onPdfViewCreated: (PDFView) -> Unit,
    onPagesLoaded: (Int, PdfDocument.Meta?, List<PdfDocument.Bookmark>) -> Unit,
    onPageChanged: (Int) -> Unit,
    onTap: () -> Unit
) {
    var isLoaded by remember { mutableStateOf(false) }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            PDFView(ctx, null).apply {
                onPdfViewCreated(this)
            }
        },
        update = { view ->
            if (!isLoaded) {
                isLoaded = true

                view.fromUri(uri)
                    .enableSwipe(true)
                    .swipeHorizontal(state.isHorizontal)
                    .pageSnap(state.isPageSnap)
                    .pageFling(state.isPageSnap)
                    .autoSpacing(true)
                    .spacing(12)
                    .nightMode(state.isNightMode)
                    .pageFitPolicy(FitPolicy.WIDTH)
                    .onLoad { pages ->
                        onPagesLoaded(pages, view.documentMeta, view.tableOfContents)
                    }
                    .onPageChange { page, _ -> onPageChanged(page) }
                    .onTap { onTap(); true }
                    .load()
            }
        }
    )
}
// ─────────────────────────────────────────────────────────────────────────────
// CAPA 2 — ADAPTIVE TOP APP BAR
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdaptiveTopAppBar(
    fileName: String,
    fileSize: String,
    isScrolled: Boolean,
    onBack: () -> Unit,
    onSearch: () -> Unit,
    onMenu: () -> Unit
) {
    val barHeight by animateDpAsState(
        targetValue = if (isScrolled) 56.dp else 64.dp,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "barHeight"
    )

    val elevation by animateDpAsState(
        targetValue = if (isScrolled) 3.dp else 0.dp,
        animationSpec = tween(200),
        label = "elevation"
    )

    val subtitleAlpha by animateFloatAsState(
        targetValue = if (isScrolled) 0f else 1f,
        animationSpec = tween(200),
        label = "subtitleAlpha"
    )

    val titleSize by animateFloatAsState(
        targetValue = if (isScrolled) 16f else 22f,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "titleSize"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(barHeight),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        tonalElevation = elevation,
        shadowElevation = elevation
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Back
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Volver",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            // Title + Subtitle
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp)
            ) {
                Text(
                    text = fileName.removeSuffix(".pdf"),
                    fontSize = titleSize.sp,
                    fontWeight = if (isScrolled) FontWeight.Medium else FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitleAlpha > 0f) {
                    Text(
                        text = fileSize,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = subtitleAlpha),
                        maxLines = 1
                    )
                }
            }

            // Actions
            IconButton(onClick = onSearch) {
                Icon(Icons.Rounded.Search, "Buscar", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onMenu) {
                Icon(Icons.Rounded.MoreVert, "Opciones", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// CAPA 3 — READING PROGRESS STRIP
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun ReadingProgressStrip(state: PdfReaderState) {
    val animatedProgress by animateFloatAsState(
        targetValue = state.progress,
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label = "readingProgress"
    )

    // Animación de wave en la cabeza del fill
    val waveOffset by rememberInfiniteTransition(label = "wave").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveOffset"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp).copy(alpha = 0.94f),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Row superior: label + chip de porcentaje
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PROGRESO DE LECTURA",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 0.8.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Chip de porcentaje
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    tonalElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoStories,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "${state.progressPercent}% completado",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            // Progress bar con wave animado
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
            ) {
                val primaryColor = MaterialTheme.colorScheme.primary
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fraction = animatedProgress.coerceIn(0f, 1f))
                        .clip(CircleShape)
                        .drawWithContent {
                            drawContent()
                            // Wave shimmer en la punta
                            val waveWidth = 24.dp.toPx()
                            val startX = size.width - waveWidth * (1f - waveOffset)
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        primaryColor.copy(alpha = 0.5f),
                                        Color.Transparent
                                    ),
                                    startX = startX,
                                    endX = startX + waveWidth
                                )
                            )
                        }
                        .background(MaterialTheme.colorScheme.primary)
                )
            }

            // Row inferior: páginas + tiempo estimado + capítulo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                    )
                    Text(
                        text = "Pág. ${state.currentPage + 1} de ${state.totalPages}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (state.estimatedMinutes > 0) {
                        Text(
                            text = "· ~${state.estimatedMinutes} min restantes",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// CAPA 4 — PAGE SCROLL INDICATOR (lateral)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun PageScrollIndicator(currentPage: Int, totalPages: Int) {
    val dotsCount = minOf(totalPages, 9)
    val activeDotIndex = if (totalPages > 1)
        (currentPage.toFloat() / (totalPages - 1) * (dotsCount - 1)).roundToInt()
    else 0

    Surface(
        modifier = Modifier.padding(end = 4.dp),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceColorAtElevation(4.dp).copy(alpha = 0.85f),
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            repeat(dotsCount) { index ->
                val isActive = index == activeDotIndex
                val dotHeight by animateDpAsState(
                    targetValue = if (isActive) 16.dp else 5.dp,
                    animationSpec = tween(250, easing = FastOutSlowInEasing),
                    label = "dotHeight$index"
                )
                val dotColor by animateColorAsState(
                    targetValue = if (isActive)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.outlineVariant,
                    animationSpec = tween(200),
                    label = "dotColor$index"
                )
                Box(
                    modifier = Modifier
                        .size(width = 5.dp, height = dotHeight)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// CAPA 5 — FLOATING NAVIGATION CONTROLS
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun FloatingNavigationControls(
    currentPage: Int,
    totalPages: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onJumpToPage: () -> Unit,
    onOpenToc: () -> Unit
) {
    val hasPrev = currentPage > 0
    val hasNext = currentPage < totalPages - 1

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Jump to Index pill
        Surface(
            onClick = onOpenToc,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceColorAtElevation(3.dp).copy(alpha = 0.92f),
            shadowElevation = 2.dp,
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.FormatListBulleted,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Ir al índice",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }

        // Navigation FABs row
        Row(
            modifier = Modifier.padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // ← Anterior
            FilledTonalIconButton(
                onClick = onPrevious,
                modifier = Modifier.size(56.dp),
                enabled = hasPrev,
                shape = RoundedCornerShape(16.dp),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                )
            ) {
                Icon(
                    Icons.Rounded.ChevronLeft,
                    contentDescription = "Página anterior",
                    modifier = Modifier.size(28.dp)
                )
            }

            // ● Jump FAB (centro, más grande)
            FloatingActionButton(
                onClick = onJumpToPage,
                modifier = Modifier.size(64.dp),
                shape = RoundedCornerShape(20.dp),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 4.dp,
                    pressedElevation = 2.dp,
                    hoveredElevation = 8.dp
                )
            ) {
                Icon(
                    Icons.Rounded.SwipeVertical,
                    contentDescription = "Saltar a página",
                    modifier = Modifier.size(28.dp)
                )
            }

            // → Siguiente
            FilledTonalIconButton(
                onClick = onNext,
                modifier = Modifier.size(56.dp),
                enabled = hasNext,
                shape = RoundedCornerShape(16.dp),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                )
            ) {
                Icon(
                    Icons.Rounded.ChevronRight,
                    contentDescription = "Siguiente página",
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// CAPA 6 — SEARCH OVERLAY
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun SearchOverlay(
    query: String,
    totalPages: Int,
    onQueryChange: (String) -> Unit,
    onClose: () -> Unit,
    onJumpToPage: (Int) -> Unit
) {
    // Resultados simulados — integrar con PDFView.findFocus() según librería
    val mockResults = remember(query) {
        if (query.isBlank()) emptyList()
        else listOf(
            Triple(3, "Cap. 1", "...referencia a '$query' en el contexto de introducción..."),
            Triple(9, "Cap. 3", "...uso de '$query' como patrón de arquitectura clave..."),
            Triple(15, "Cap. 4", "...'$query' en el contexto de consistencia eventual...")
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Search bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 3.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 4.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Cerrar búsqueda")
                    }
                    OutlinedTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        modifier = Modifier.weight(1f),
                        placeholder = {
                            Text(
                                "Buscar en el documento...",
                                style = MaterialTheme.typography.bodyLarge
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(28.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { /* trigger search */ }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        )
                    )
                    Spacer(Modifier.width(4.dp))
                }
            }

            // Results
            if (mockResults.isEmpty() && query.isNotBlank()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Rounded.SearchOff,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                        Text(
                            "Sin resultados para \"$query\"",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                if (mockResults.isNotEmpty()) {
                    Text(
                        text = "${mockResults.size} resultados",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.6.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                    )
                }
                LazyColumn {
                    items(mockResults) { (page, chapter, context) ->
                        SearchResultItem(
                            page = page,
                            chapter = chapter,
                            context = context,
                            query = query,
                            onClick = {
                                onJumpToPage(page - 1)
                                onClose()
                            }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultItem(
    page: Int,
    chapter: String,
    context: String,
    query: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Chip de página
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "Pág.\n$page",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = context,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = chapter,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// BOTTOM SHEET — TABLA DE CONTENIDOS
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TableOfContentsSheet(
    bookmarks: List<PdfDocument.Bookmark>,
    currentPage: Int,
    sheetState: SheetState,
    onDismiss: () -> Unit,
    onBookmarkClick: (Int) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp),
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Índice del documento",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            IconButton(onClick = onDismiss) {
                Icon(Icons.Rounded.Close, "Cerrar")
            }
        }

        // Tabs: Contenido / Marcadores
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Contenido") },
                icon = { Icon(Icons.Rounded.FormatListBulleted, null, Modifier.size(18.dp)) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Marcadores") },
                icon = { Icon(Icons.Rounded.Bookmark, null, Modifier.size(18.dp)) }
            )
        }

        Spacer(Modifier.height(8.dp))

        if (bookmarks.isEmpty()) {
            // Estado vacío
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Rounded.MenuBook,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    )
                    Text(
                        "Este documento no tiene índice",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 450.dp)
                    .padding(bottom = 24.dp)
            ) {
                items(bookmarks) { bookmark ->
                    val isCurrentChapter = bookmark.pageIdx.toInt() == currentPage
                    ListItem(
                        headlineContent = {
                            Text(
                                text = bookmark.title,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = if (isCurrentChapter) FontWeight.SemiBold else FontWeight.Normal
                                ),
                                color = if (isCurrentChapter)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.onSurface
                            )
                        },
                        supportingContent = {
                            Text(
                                "Pág. ${bookmark.pageIdx + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isCurrentChapter)
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                                else
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        leadingContent = {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isCurrentChapter)
                                            MaterialTheme.colorScheme.primary
                                        else
                                            MaterialTheme.colorScheme.primaryContainer
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Article,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = if (isCurrentChapter)
                                        MaterialTheme.colorScheme.onPrimary
                                    else
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        },
                        trailingContent = if (isCurrentChapter) ({
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    "Leyendo",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }) else null,
                        modifier = Modifier
                            .clickable { onBookmarkClick(bookmark.pageIdx.toInt()) }
                            .background(
                                if (isCurrentChapter)
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                                else Color.Transparent
                            )
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// BOTTOM SHEET — OPCIONES / MENÚ
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OptionsMenuSheet(
    state: PdfReaderState,
    fileName: String,
    fileSize: String,
    sheetState: SheetState,
    onDismiss: () -> Unit,
    onNightModeChange: (Boolean) -> Unit,
    onScreenOnChange: (Boolean) -> Unit,
    onHorizontalChange: (Boolean) -> Unit,
    onShowToc: () -> Unit,
    onShowInfo: () -> Unit,
    onShare: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp),
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Opciones", style = MaterialTheme.typography.headlineSmall)
            IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, "Cerrar") }
        }

        Spacer(Modifier.height(4.dp))

        // Toggles
        MenuToggleItem(
            icon = Icons.Rounded.DarkMode,
            label = "Modo nocturno",
            subtitle = "Invierte los colores del documento",
            checked = state.isNightMode,
            onCheckedChange = onNightModeChange
        )
        MenuToggleItem(
            icon = Icons.Rounded.LightMode,
            label = "Pantalla siempre activa",
            subtitle = "Evita que se apague mientras lees",
            checked = state.keepScreenOn,
            onCheckedChange = onScreenOnChange
        )
        MenuToggleItem(
            icon = Icons.Rounded.SwapHoriz,
            label = "Desplazamiento horizontal",
            subtitle = "Cambia entre scroll vertical y horizontal",
            checked = state.isHorizontal,
            onCheckedChange = onHorizontalChange
        )

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )

        // Acciones
        MenuActionItem(
            icon = Icons.Rounded.FormatListBulleted,
            label = "Ver índice del documento",
            onClick = onShowToc
        )
        MenuActionItem(
            icon = Icons.Rounded.Info,
            label = "Información del documento",
            subtitle = "$fileName · $fileSize",
            onClick = onShowInfo
        )
        MenuActionItem(
            icon = Icons.Rounded.Share,
            label = "Compartir PDF",
            onClick = onShare
        )

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun MenuToggleItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    ListItem(
        headlineContent = {
            Text(label, style = MaterialTheme.typography.bodyLarge)
        },
        supportingContent = subtitle?.let {
            { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        },
        leadingContent = {
            Icon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        },
        trailingContent = {
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        },
        modifier = Modifier.clickable { onCheckedChange(!checked) }
    )
}

@Composable
private fun MenuActionItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    subtitle: String? = null,
    onClick: () -> Unit
) {
    ListItem(
        headlineContent = {
            Text(label, style = MaterialTheme.typography.bodyLarge)
        },
        supportingContent = subtitle?.let {
            { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis) }
        },
        leadingContent = {
            Icon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        },
        modifier = Modifier.clickable(onClick = onClick)
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// DIALOGS
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun JumpToPageDialog(
    totalPages: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var pageInput by remember { mutableStateOf("") }
    val pageNum = pageInput.toIntOrNull()
    val isValid = pageNum != null && pageNum in 1..totalPages

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                Icons.Rounded.SwipeVertical,
                null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(
                "Ir a página",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Introduce un número entre 1 y $totalPages",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = pageInput,
                    onValueChange = { if (it.all(Char::isDigit) && it.length <= 5) pageInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Número de página") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (isValid) onConfirm(pageNum!! - 1)
                        }
                    ),
                    singleLine = true,
                    isError = pageInput.isNotEmpty() && !isValid,
                    shape = RoundedCornerShape(12.dp),
                    supportingText = if (pageInput.isNotEmpty() && !isValid) ({
                        Text("Ingresa un número válido entre 1 y $totalPages")
                    }) else null
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (isValid) onConfirm(pageNum!! - 1) },
                enabled = isValid
            ) {
                Text("Ir")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
fun DocumentInfoDialog(
    fileName: String,
    fileSize: String,
    pages: Int,
    meta: PdfDocument.Meta?,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                Icons.Rounded.Description,
                null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text("Detalles del documento", style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                InfoRow(label = "Nombre", value = fileName)
                InfoRow(label = "Tamaño", value = fileSize)
                InfoRow(label = "Páginas", value = pages.toString())
                meta?.let {
                    if (it.author.isNotBlank()) InfoRow(label = "Autor", value = it.author)
                    if (it.title.isNotBlank()) InfoRow(label = "Título", value = it.title)
                    if (it.subject.isNotBlank()) InfoRow(label = "Asunto", value = it.subject)
                    if (it.creator.isNotBlank()) InfoRow(label = "Creado con", value = it.creator)
                    if (it.producer.isNotBlank()) InfoRow(label = "Productor", value = it.producer)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cerrar") }
        }
    )
}

@Composable
private fun InfoRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        HorizontalDivider(
            modifier = Modifier.padding(top = 4.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        )
    }
}
