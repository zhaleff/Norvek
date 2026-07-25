package com.norvek.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.automirrored.filled.TextSnippet
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

/**
 * Premium MD3 [ExtendedFloatingActionButton] labelled "Open Document".
 *
 * Tapping the FAB reveals an animated [DropdownMenu] (via a [Card]) with
 * grouped document types.  The menu uses tonal surfaces, proper elevation,
 * generous touch targets, and Material motion.
 */
@Composable
fun NorvekExtendedFab(
    modifier: Modifier = Modifier,
    onDocumentTypeSelected: (type: String) -> Unit = {},
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        ExtendedFloatingActionButton(
            onClick = { expanded = true },
            icon = {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                )
            },
            text = {
                Text(
                    text = "Open Document",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
            },
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor   = MaterialTheme.colorScheme.onPrimaryContainer,
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = 3.dp,
                pressedElevation = 6.dp,
            ),
        )

        // ── Premium Material dropdown anchored to the FAB ──
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(bottom = 8.dp),
        ) {
            AnimatedVisibility(
                visible = expanded,
                enter = scaleIn(
                    initialScale = 0.85f,
                    animationSpec = tween(250),
                ) + fadeIn(animationSpec = tween(200)),
                exit = scaleOut(
                    targetScale = 0.9f,
                    animationSpec = tween(200),
                ) + fadeOut(animationSpec = tween(150)),
            ) {
                Card(
                    onClick = { /* capture clicks — dismiss handled per-item */ },
                    shape = RoundedCornerShape(
                        topStart = 12.dp,
                        topEnd = 12.dp,
                        bottomStart = 16.dp,
                        bottomEnd = 16.dp,
                    ),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 8.dp,
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp),
                    ) {
                        // ── Group: Structured formats ──
                        MenuLabel("Documents")

                        MenuItem(
                            icon = Icons.Filled.PictureAsPdf,
                            text = "Open PDF",
                            onClick = { expanded = false; onDocumentTypeSelected("pdf") },
                        )
                        MenuItem(
                            icon = Icons.Filled.Book,
                            text = "Open EPUB",
                            onClick = { expanded = false; onDocumentTypeSelected("epub") },
                        )
                        MenuItem(
                            icon = Icons.Filled.Description,
                            text = "Open DOCX",
                            onClick = { expanded = false; onDocumentTypeSelected("docx") },
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        )

                        // ── Group: Plain / Scan ──
                        MenuLabel("Other")

                        MenuItem(
                            icon = Icons.AutoMirrored.Filled.TextSnippet,
                            text = "Open TXT",
                            onClick = { expanded = false; onDocumentTypeSelected("txt") },
                        )
                        MenuItem(
                            icon = Icons.Filled.DocumentScanner,
                            text = "Scan Document",
                            onClick = { expanded = false; onDocumentTypeSelected("scan") },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 4.dp),
    )
}

@Composable
private fun MenuItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier
            .padding(horizontal = 8.dp, vertical = 2.dp)
            .padding(start = 8.dp),
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 12.dp)
                .padding(end = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.size(16.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
