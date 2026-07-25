package com.norvek.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.norvek.app.designsystem.AgColors
import com.norvek.app.designsystem.Radius
import com.norvek.app.designsystem.ShadowTokens
import com.norvek.app.designsystem.Spacing

@Composable
fun DocumentDetailScreen(
    document: Document,
    onBack: () -> Unit,
    onToggleFavorite: (Document) -> Unit,
    onDelete: (Document) -> Unit = {},
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AgColors.White),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .height(56.dp)
                .padding(horizontal = Spacing.x4),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(Radius.pill))
                    .background(AgColors.Gray100)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onBack,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    modifier = Modifier.size(20.dp),
                    tint = AgColors.Black,
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = Spacing.x6),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(Spacing.x8))

            Box(
                modifier = Modifier
                    .size(120.dp)
                    .shadow(
                        elevation = ShadowTokens.LEVEL_1_Y.dp,
                        shape = RoundedCornerShape(Radius.card),
                        ambientColor = AgColors.Black.copy(alpha = ShadowTokens.LEVEL_1_ALPHA),
                        spotColor = AgColors.Black.copy(alpha = ShadowTokens.LEVEL_1_ALPHA),
                    )
                    .clip(RoundedCornerShape(Radius.card))
                    .background(AgColors.Gray100),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.PictureAsPdf,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = AgColors.Gray300,
                )
            }

            Spacer(Modifier.height(Spacing.x6))

            Text(
                text = document.title,
                style = MaterialTheme.typography.headlineMedium,
                color = AgColors.Black,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(Spacing.x2))

            Text(
                text = "Opened ${document.lastOpened}",
                style = MaterialTheme.typography.bodyMedium,
                color = AgColors.Gray500,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(Spacing.x6))

            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.x3),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(Radius.pill))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onToggleFavorite(document) },
                        )
                        .padding(horizontal = Spacing.x4),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.x2),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (document.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = if (document.isFavorite) AgColors.Black else AgColors.Gray500,
                    )
                    Text(
                        text = if (document.isFavorite) "Saved" else "Save",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (document.isFavorite) AgColors.Black else AgColors.Gray500,
                    )
                }

                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(Radius.pill))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onDelete(document) },
                        )
                        .padding(horizontal = Spacing.x4),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.x2),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = AgColors.Gray400,
                    )
                    Text(
                        text = "Delete",
                        style = MaterialTheme.typography.labelLarge,
                        color = AgColors.Gray400,
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = Spacing.x6)
                .padding(bottom = Spacing.x4),
        ) {
            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(android.net.Uri.parse(document.uri), "application/pdf")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(intent)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(Radius.pill),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AgColors.Black,
                    contentColor = AgColors.White,
                ),
            ) {
                Text(
                    text = "Open document",
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            Spacer(Modifier.height(Spacing.x3))

            OutlinedButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/pdf"
                        putExtra(Intent.EXTRA_STREAM, android.net.Uri.parse(document.uri))
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(intent, "Share PDF"))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(Radius.pill),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = AgColors.Black,
                ),
            ) {
                Icon(
                    imageVector = Icons.Filled.Share,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(Spacing.x2))
                Text(
                    text = "Share",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
