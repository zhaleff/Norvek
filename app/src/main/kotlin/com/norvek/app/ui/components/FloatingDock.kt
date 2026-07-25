package com.norvek.app.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.norvek.app.designsystem.AgColors
import com.norvek.app.designsystem.Motion
import com.norvek.app.designsystem.Radius
import com.norvek.app.designsystem.ShadowTokens
import com.norvek.app.designsystem.Spacing
import com.norvek.app.ui.navigation.DockTab


@Composable
fun FloatingDock(
    selectedTab: DockTab,
    onTabSelected: (DockTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.x5)
            .padding(bottom = Spacing.x4)
            .shadow(
                elevation = ShadowTokens.LEVEL_2_Y.dp,
                shape = RoundedCornerShape(percent = 50),
                ambientColor = AgColors.Black.copy(alpha = ShadowTokens.LEVEL_2_ALPHA),
                spotColor = AgColors.Black.copy(alpha = ShadowTokens.LEVEL_2_ALPHA),
            )
            .clip(RoundedCornerShape(percent = 50))
            .background(AgColors.Surface)
            .padding(horizontal = Spacing.x3, vertical = Spacing.x2),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DockTab.entries.forEach { tab ->
                DockTabItem(
                    tab = tab,
                    isSelected = tab == selectedTab,
                    onClick = { onTabSelected(tab) },
                )
            }
        }
    }
}

@Composable
private fun DockTabItem(
    tab: DockTab,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val iconSize by animateDpAsState(
        targetValue = if (isSelected) 24.dp else 22.dp,
        animationSpec = androidx.compose.animation.core.tween(Motion.MICRO),
        label = "iconSize",
    )

    val containerColor = if (isSelected) AgColors.Black else AgColors.White
    val iconColor = if (isSelected) AgColors.White else AgColors.Gray500

    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(RoundedCornerShape(percent = 50))
            .background(containerColor)
            .semantics { role = Role.Tab }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (isSelected) tab.selectedIcon else tab.icon,
            contentDescription = tab.label,
            modifier = Modifier.size(iconSize),
            tint = iconColor,
        )
    }
}
