package com.norvek.app.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Left-side [NavigationRail] for medium+ screens.
 *
 * Grouped by [NavSection] with section labels on expanded mode.
 * Uses tonal surface and smooth indicator colour transitions.
 */
@Composable
fun NorvekNavigationRail(
    selectedDestination: RailDestination,
    onDestinationSelected: (RailDestination) -> Unit,
    modifier: Modifier = Modifier,
    showLabels: Boolean = true,
) {
    NavigationRail(
        modifier = modifier
            .fillMaxHeight()
            .padding(top = 8.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        header = {
            FloatingActionButton(
                onClick = { /* branding — no action */ },
                modifier = Modifier.padding(top = 8.dp, bottom = 12.dp),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = "Norvek",
                )
            }
        },
    ) {
        Spacer(Modifier.weight(1f))

        railSectionedDestinations.forEach { (section, items) ->
            // Section label — only when showing labels
            if (showLabels) {
                Text(
                    text = section.label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .padding(start = 12.dp, top = 16.dp, bottom = 4.dp)
                        .align(Alignment.Start),
                )
            }

            items.forEach { destination ->
                val isSelected = destination == selectedDestination
                NavigationRailItem(
                    selected = isSelected,
                    onClick = { onDestinationSelected(destination) },
                    icon = {
                        Icon(
                            imageVector = if (isSelected) destination.selectedIcon
                            else destination.icon,
                            contentDescription = destination.label,
                            modifier = Modifier.size(24.dp),
                        )
                    },
                    label = if (showLabels) {
                        {
                            Text(
                                text = destination.label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.SemiBold
                                else FontWeight.Normal,
                            )
                        }
                    } else null,
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor   = MaterialTheme.colorScheme.onSecondaryContainer,
                        selectedTextColor   = MaterialTheme.colorScheme.onSecondaryContainer,
                        indicatorColor      = MaterialTheme.colorScheme.secondaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }

            if (showLabels && section != NavSection.Personal) {
                // Subtle divider between sections
                HorizontalDivider(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .width(24.dp)
                        .align(Alignment.CenterHorizontally),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                )
            }
        }

        Spacer(Modifier.weight(1f))
    }
}
