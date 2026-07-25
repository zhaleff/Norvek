@file:Suppress("UNUSED_PARAMETER")

package com.norvek.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import com.norvek.app.designsystem.AgColors
import com.norvek.app.designsystem.Motion
import com.norvek.app.designsystem.Radius
import com.norvek.app.designsystem.ShadowTokens
import com.norvek.app.designsystem.Spacing
import kotlinx.serialization.Serializable

@Serializable
data class Document(
    val id: String,
    val title: String,
    val lastOpened: String,
    val uri: String,
    val isFavorite: Boolean = false,
)

@Composable
internal fun NorvekTopBar(
    onSettingsClick: () -> Unit = {},
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .height(64.dp)
            .background(AgColors.Surface)
            .padding(horizontal = Spacing.x6),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = "Norvek",
            style = MaterialTheme.typography.titleLarge,
            color = AgColors.Black,
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.x2),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PillIconButton(
                icon = Icons.Filled.Search,
                onClick = { },
                contentDescription = "Search",
            )
            PillIconButton(
                icon = Icons.Filled.Notifications,
                onClick = { },
                contentDescription = "Notifications",
            )
            PillIconButton(
                icon = Icons.Filled.Settings,
                onClick = onSettingsClick,
                contentDescription = "Settings",
            )
            Box {
                PillIconButton(
                    icon = Icons.Filled.MoreVert,
                    onClick = { menuExpanded = true },
                    contentDescription = "Menu",
                )
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier.padding(horizontal = Spacing.x2),
                ) {
                    DropdownMenuItem(
                        text = { Text("Appearance") },
                        onClick = { menuExpanded = false },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Tune,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Help") },
                        onClick = { menuExpanded = false },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Description,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                    )
                }
            }
        }
    }
}

@Composable
internal fun PillIconButton(
    icon: ImageVector,
    onClick: () -> Unit,
    contentDescription: String,
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(Radius.pill))
            .background(AgColors.Gray100)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(20.dp),
            tint = AgColors.Black,
        )
    }
}

@Composable
internal fun NorvekExtendedFab(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .shadow(
                elevation = ShadowTokens.LEVEL_2_Y.dp,
                shape = RoundedCornerShape(Radius.pill),
                ambientColor = AgColors.Black.copy(alpha = ShadowTokens.LEVEL_2_ALPHA),
                spotColor = AgColors.Black.copy(alpha = ShadowTokens.LEVEL_2_ALPHA),
            )
            .clip(RoundedCornerShape(Radius.pill))
            .background(AgColors.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = Spacing.x5, vertical = Spacing.x4),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.x3),
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                tint = AgColors.White,
            )
            Text(
                text = "Import PDF",
                style = MaterialTheme.typography.labelLarge,
                color = AgColors.White,
            )
        }
    }
}

@Composable
internal fun SegmentedControl(
    segments: List<String>,
    selectedIndex: Int,
    onSegmentSelected: (Int) -> Unit,
) {
    val segmentCount = segments.size
    val fraction = 1f / segmentCount

    val animatedFraction by animateFloatAsState(
        targetValue = selectedIndex * fraction,
        animationSpec = tween(Motion.STANDARD),
        label = "segmentIndicator",
    )

    var containerWidth by remember { mutableIntStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(Radius.pill))
            .background(AgColors.Gray100)
            .padding(Spacing.x1)
            .onGloballyPositioned { containerWidth = it.size.width },
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction)
                .offset {
                    IntOffset(
                        x = (animatedFraction * containerWidth).roundToInt(),
                        y = 0,
                    )
                }
                .fillMaxSize()
                .clip(RoundedCornerShape(Radius.pill))
                .background(AgColors.Black),
        )

        Row(modifier = Modifier.fillMaxSize()) {
            segments.forEachIndexed { index, label ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .padding(horizontal = Spacing.x1)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onSegmentSelected(index) },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (index == selectedIndex) AgColors.White else AgColors.Gray500,
                    )
                }
            }
        }
    }
}

@Composable
internal fun DocumentCard(
    document: Document,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isPressed by interactionSource.collectIsPressedAsState()

    val currentShadow = when {
        isPressed -> ShadowTokens.LEVEL_2_Y.dp
        isHovered -> ShadowTokens.LEVEL_2_Y.dp
        else -> ShadowTokens.LEVEL_1_Y.dp
    }

    val currentShadowAlpha = when {
        isPressed -> ShadowTokens.LEVEL_2_ALPHA
        isHovered -> ShadowTokens.LEVEL_2_ALPHA
        else -> ShadowTokens.LEVEL_1_ALPHA
    }

    val containerBackground = when {
        isHovered && !isPressed -> AgColors.Gray100
        isPressed -> AgColors.Gray100
        else -> AgColors.White
    }

    Column(
        modifier = Modifier
            .shadow(
                elevation = currentShadow,
                shape = RoundedCornerShape(Radius.card),
                ambientColor = AgColors.Black.copy(alpha = currentShadowAlpha),
                spotColor = AgColors.Black.copy(alpha = currentShadowAlpha),
            )
            .clip(RoundedCornerShape(Radius.card))
            .background(containerBackground)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(Spacing.x6),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .clip(RoundedCornerShape(Radius.sm))
                .background(AgColors.Gray100),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.PictureAsPdf,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = AgColors.Gray300,
            )
        }

        Spacer(Modifier.height(Spacing.x3))

        Text(
            text = document.title,
            style = MaterialTheme.typography.titleMedium,
            color = AgColors.Black,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(Modifier.height(Spacing.x1))

        Text(
            text = document.lastOpened,
            style = MaterialTheme.typography.bodySmall,
            color = AgColors.Gray400,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun FavoriteDocumentCard(
    document: Document,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val borderColor = if (isPressed) AgColors.Gray300 else AgColors.Border

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(Radius.card))
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(Radius.card),
            )
            .background(AgColors.White)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(Spacing.x5),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .clip(RoundedCornerShape(Radius.sm))
                .background(AgColors.Gray100),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.PictureAsPdf,
                contentDescription = null,
                modifier = Modifier.size(36.dp),
                tint = AgColors.Gray300,
            )
        }

        Spacer(Modifier.height(Spacing.x4))

        Text(
            text = document.title,
            style = MaterialTheme.typography.titleMedium,
            color = AgColors.Black,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(Modifier.height(Spacing.x1))

        Text(
            text = document.lastOpened,
            style = MaterialTheme.typography.bodySmall,
            color = AgColors.Gray400,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun DocumentLoadingSkeleton() {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        horizontalArrangement = Arrangement.spacedBy(Spacing.x4),
        verticalArrangement = Arrangement.spacedBy(Spacing.x4),
    ) {
        items(6) {
            SkeletonCard()
        }
    }
}

@Composable
private fun SkeletonCard() {
    Column(
        modifier = Modifier
            .shadow(
                elevation = ShadowTokens.LEVEL_1_Y.dp,
                shape = RoundedCornerShape(Radius.card),
                ambientColor = AgColors.Black.copy(alpha = ShadowTokens.LEVEL_1_ALPHA),
                spotColor = AgColors.Black.copy(alpha = ShadowTokens.LEVEL_1_ALPHA),
            )
            .clip(RoundedCornerShape(Radius.card))
            .background(AgColors.White)
            .padding(Spacing.x6),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .clip(RoundedCornerShape(Radius.sm))
                .background(AgColors.Gray100),
        )

        Spacer(Modifier.height(Spacing.x3))

        Box(
            modifier = Modifier
                .fillMaxWidth(0.75f)
                .height(16.dp)
                .clip(RoundedCornerShape(Radius.sm))
                .background(AgColors.Gray100),
        )

        Spacer(Modifier.height(Spacing.x2))

        Box(
            modifier = Modifier
                .fillMaxWidth(0.5f)
                .height(12.dp)
                .clip(RoundedCornerShape(Radius.sm))
                .background(AgColors.Gray100),
        )
    }
}

@Composable
internal fun EmptyState(
    icon: ImageVector = Icons.Filled.Description,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = AgColors.Gray200,
        )

        Spacer(Modifier.height(Spacing.x8))

        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = AgColors.Black,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(Spacing.x3))

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyLarge,
            color = AgColors.Gray500,
            textAlign = TextAlign.Center,
        )

        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(Spacing.x10))

            androidx.compose.material3.Button(
                onClick = onAction,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(Radius.button),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = AgColors.Black,
                    contentColor = AgColors.White,
                ),
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
