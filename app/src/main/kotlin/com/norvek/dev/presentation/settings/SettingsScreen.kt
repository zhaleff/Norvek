package com.norvek.dev.presentation.settings

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.material3.TopAppBarDefaults.pinnedScrollBehavior
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.ripple.rememberRipple
// ─────────────────────────────────────────────────────────────────────────────
// MODELOS
// ─────────────────────────────────────────────────────────────────────────────

sealed class SettingsItemTrailing {
    object Chevron : SettingsItemTrailing()
    data class Toggle(val checked: Boolean, val onCheckedChange: (Boolean) -> Unit) : SettingsItemTrailing()
    data class Value(val label: String) : SettingsItemTrailing()
    data class Badge(val text: String) : SettingsItemTrailing()
}

data class SettingsItemData(
    val icon: ImageVector,
    val iconTint: Color? = null,                     // null = usa primary
    val iconContainerColor: Color? = null,           // null = usa primaryContainer
    val title: String,
    val subtitle: String? = null,
    val trailing: SettingsItemTrailing = SettingsItemTrailing.Chevron,
    val enabled: Boolean = true,
    val onClick: () -> Unit = {}
)

data class SettingsSectionData(
    val title: String,
    val items: List<SettingsItemData>
)

// ─────────────────────────────────────────────────────────────────────────────
// PANTALLA PRINCIPAL
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onNavigateToLibrary: () -> Unit,
    onNavigateToAppearance: () -> Unit,
    onNavigateToReader: () -> Unit,
    onNavigateToGemini: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onNavigateToDev: () -> Unit
) {
    // Estado de scroll para la TopAppBar dinámica
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(
        state = rememberTopAppBarState()
    )
    val listState = rememberLazyListState()

    // Definición declarativa de las secciones
    val sections = rememberSettingsSections(
        onNavigateToLibrary = onNavigateToLibrary,
        onNavigateToAppearance = onNavigateToAppearance,
        onNavigateToReader = onNavigateToReader,
        onNavigateToGemini = onNavigateToGemini,
        onNavigateToAbout = onNavigateToAbout,
        onNavigateToDev = onNavigateToDev
    )

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        text = "Configuración",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { /* TODO: search settings */ }) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Buscar ajuste"
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(3.dp),
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 32.dp
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            sections.forEach { section ->
                item(key = section.title) {
                    SettingsSectionCard(section = section)
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// DEFINICIÓN DE SECCIONES (separada de la UI)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun rememberSettingsSections(
    onNavigateToLibrary: () -> Unit,
    onNavigateToAppearance: () -> Unit,
    onNavigateToReader: () -> Unit,
    onNavigateToGemini: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onNavigateToDev: () -> Unit
): List<SettingsSectionData> {
    // Ejemplo de toggle local (en prod esto vendría de ViewModel)
    var notificationsEnabled by remember { mutableStateOf(true) }

    return listOf(
        SettingsSectionData(
            title = "General",
            items = listOf(
                SettingsItemData(
                    icon = Icons.Rounded.LibraryBooks,
                    title = "Biblioteca",
                    subtitle = "Rutas de almacenamiento y escaneo",
                    onClick = onNavigateToLibrary
                ),
                SettingsItemData(
                    icon = Icons.Rounded.Palette,
                    title = "Apariencia",
                    subtitle = "Temas, colores y personalización visual",
                    onClick = onNavigateToAppearance
                ),
                SettingsItemData(
                    icon = Icons.Rounded.Notifications,
                    title = "Notificaciones",
                    subtitle = if (notificationsEnabled) "Activas" else "Desactivadas",
                    trailing = SettingsItemTrailing.Toggle(
                        checked = notificationsEnabled,
                        onCheckedChange = { notificationsEnabled = it }
                    )
                )
            )
        ),
        SettingsSectionData(
            title = "Lectura",
            items = listOf(
                SettingsItemData(
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    title = "Visor de PDF",
                    subtitle = "Modo noche, gestos y renderizado",
                    onClick = onNavigateToReader
                ),
                SettingsItemData(
                    icon = Icons.Rounded.FormatSize,
                    title = "Tipografía del lector",
                    subtitle = "Tamaño y familia de fuente",
                    trailing = SettingsItemTrailing.Value("Auto"),
                    onClick = { /* navigate */ }
                ),
                SettingsItemData(
                    icon = Icons.Rounded.BrightnessAuto,
                    title = "Brillo adaptativo",
                    subtitle = "Ajusta el brillo según el contenido",
                    trailing = SettingsItemTrailing.Toggle(
                        checked = true,
                        onCheckedChange = {}
                    )
                )
            )
        ),
        SettingsSectionData(
            title = "Inteligencia Artificial",
            items = listOf(
                SettingsItemData(
                    icon = Icons.Rounded.AutoAwesome,
                    title = "Gemini AI",
                    subtitle = "Resúmenes y análisis inteligente",
                    trailing = SettingsItemTrailing.Badge("Nuevo"),
                    onClick = onNavigateToGemini
                )
            )
        ),
        SettingsSectionData(
            title = "Aplicación",
            items = listOf(
                SettingsItemData(
                    icon = Icons.Rounded.Info,
                    title = "Sobre Norvek",
                    subtitle = "Versión, créditos y licencias",
                    trailing = SettingsItemTrailing.Value("v2.1.0"),
                    onClick = onNavigateToAbout
                ),
                SettingsItemData(
                    icon = Icons.Rounded.BugReport,
                    title = "Opciones de desarrollador",
                    subtitle = "Logs, depuración y modo experimental",
                    onClick = onNavigateToDev
                )
            )
        )
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// COMPONENTE: SECCIÓN CON CARD
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun SettingsSectionCard(section: SettingsSectionData) {
    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
        // Header de sección
        Text(
            text = section.title.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                letterSpacing = 1.2.sp,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 12.dp, bottom = 8.dp, top = 4.dp)
        )

        // Card contenedora de los items
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
            tonalElevation = 1.dp
        ) {
            Column {
                section.items.forEachIndexed { index, item ->
                    SettingsItem(data = item)

                    // Divider entre items (no al final)
                    if (index < section.items.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                            thickness = 0.5.dp
                        )
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// COMPONENTE: SETTINGS ITEM (reutilizable, todos los estados)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun SettingsItem(data: SettingsItemData) {
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }

    val isToggle = data.trailing is SettingsItemTrailing.Toggle

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (data.enabled) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = rememberRipple()
                    ) {
                        if (!isToggle) data.onClick()
                    }
                } else Modifier
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ── Icono con contenedor ──────────────────────────────────────────────
        SettingsItemIcon(
            icon = data.icon,
            tint = if (data.enabled)
                (data.iconTint ?: MaterialTheme.colorScheme.onPrimaryContainer)
            else
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
            containerColor = if (data.enabled)
                (data.iconContainerColor ?: MaterialTheme.colorScheme.primaryContainer)
            else
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
        )

        // ── Textos ────────────────────────────────────────────────────────────
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = data.title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Medium
                ),
                color = if (data.enabled)
                    MaterialTheme.colorScheme.onSurface
                else
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (data.subtitle != null) {
                Text(
                    text = data.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (data.enabled)
                        MaterialTheme.colorScheme.onSurfaceVariant
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // ── Trailing ─────────────────────────────────────────────────────────
        when (val trailing = data.trailing) {
            is SettingsItemTrailing.Chevron -> {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            }

            is SettingsItemTrailing.Toggle -> {
                Switch(
                    checked = trailing.checked,
                    onCheckedChange = { if (data.enabled) trailing.onCheckedChange(it) },
                    enabled = data.enabled,
                    modifier = Modifier.height(28.dp)
                )
            }

            is SettingsItemTrailing.Value -> {
                Text(
                    text = trailing.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
            }

            is SettingsItemTrailing.Badge -> {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Text(
                        text = trailing.text,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// COMPONENTE: ICONO CON CONTENEDOR
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun SettingsItemIcon(
    icon: ImageVector,
    tint: Color,
    containerColor: Color
) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(22.dp),
            tint = tint
        )
    }
}
