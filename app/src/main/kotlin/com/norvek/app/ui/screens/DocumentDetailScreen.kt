package com.norvek.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.norvek.app.designsystem.ShadowTokens
import com.norvek.app.designsystem.Spacing

private val BannerShape = RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp, bottomEnd = 28.dp, bottomStart = 28.dp)
private val ButtonTopShape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomEnd = 24.dp, bottomStart = 24.dp)
private val ButtonBottomShape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomEnd = 24.dp, bottomStart = 24.dp)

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
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .height(56.dp)
                .padding(horizontal = Spacing.x4),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(AgColors.White)
                    .shadow(
                        elevation = ShadowTokens.LEVEL_1_Y.dp,
                        shape = RoundedCornerShape(14.dp),
                        ambientColor = AgColors.Black.copy(alpha = ShadowTokens.LEVEL_1_ALPHA),
                        spotColor = AgColors.Black.copy(alpha = ShadowTokens.LEVEL_1_ALPHA),
                    )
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

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(BannerShape)
                .background(AgColors.Gray100),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .shadow(
                        elevation = ShadowTokens.LEVEL_1_Y.dp,
                        shape = RoundedCornerShape(20.dp),
                        ambientColor = AgColors.Black.copy(alpha = ShadowTokens.LEVEL_1_ALPHA),
                        spotColor = AgColors.Black.copy(alpha = ShadowTokens.LEVEL_1_ALPHA),
                    )
                    .clip(RoundedCornerShape(20.dp))
                    .background(AgColors.White),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.PictureAsPdf,
                    contentDescription = null,
                    modifier = Modifier.size(36.dp),
                    tint = AgColors.Gray300,
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.x6)
                .padding(top = Spacing.x6),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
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
                        .shadow(
                            elevation = if (document.isFavorite) ShadowTokens.LEVEL_1_Y.dp else 0.dp,
                            shape = RoundedCornerShape(14.dp),
                            ambientColor = if (document.isFavorite) AgColors.Black.copy(alpha = ShadowTokens.LEVEL_1_ALPHA) else AgColors.Black.copy(alpha = 0f),
                            spotColor = if (document.isFavorite) AgColors.Black.copy(alpha = ShadowTokens.LEVEL_1_ALPHA) else AgColors.Black.copy(alpha = 0f),
                        )
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (document.isFavorite) AgColors.Black else AgColors.White)
                        .border(
                            width = if (document.isFavorite) 0.dp else 1.dp,
                            color = AgColors.Border,
                            shape = RoundedCornerShape(14.dp),
                        )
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
                        modifier = Modifier.size(18.dp),
                        tint = if (document.isFavorite) AgColors.White else AgColors.Gray500,
                    )
                    Text(
                        text = if (document.isFavorite) "Saved" else "Save",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (document.isFavorite) AgColors.White else AgColors.Gray500,
                    )
                }

                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(
                            width = 1.dp,
                            color = AgColors.Border,
                            shape = RoundedCornerShape(14.dp),
                        )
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
                        modifier = Modifier.size(18.dp),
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

        Spacer(Modifier.weight(1f))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = Spacing.x6)
                .padding(bottom = Spacing.x5),
            verticalArrangement = Arrangement.spacedBy(Spacing.x3),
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
                shape = ButtonTopShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AgColors.Black,
                    contentColor = AgColors.White,
                ),
            ) {
                Icon(
                    imageVector = Icons.Filled.PictureAsPdf,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(Spacing.x2))
                Text(
                    text = "Open document",
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(ButtonBottomShape)
                    .border(
                        width = 1.dp,
                        color = AgColors.Border,
                        shape = ButtonBottomShape,
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "application/pdf"
                            putExtra(Intent.EXTRA_STREAM, android.net.Uri.parse(document.uri))
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share PDF"))
                    },
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.x2),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = AgColors.Black,
                    )
                    Text(
                        text = "Share",
                        style = MaterialTheme.typography.labelLarge,
                        color = AgColors.Black,
                    )
                }
            }
        }
    }
}
