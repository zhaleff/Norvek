package com.norvek.app.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Content shown inside the modal [ModalDrawerSheet].
 *
 * Grouped by [NavSection] to mirror Google Drive's sidebar density.
 * Used on compact (mobile) screens where the rail doesn't fit.
 */
@Composable
fun NorvekNavigationDrawerContent(
    selectedDestination: DrawerDestination,
    onDestinationSelected: (DrawerDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    ModalDrawerSheet(modifier = modifier) {
        Spacer(Modifier.height(24.dp))

        // ── Brand header ──
        Column(
            modifier = Modifier
                .padding(horizontal = 28.dp, vertical = 8.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Norvek",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "Document Reader",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(Modifier.height(16.dp))

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 28.dp),
            color = MaterialTheme.colorScheme.outlineVariant,
        )

        Spacer(Modifier.height(8.dp))

        // ── Sectioned items ──
        drawerSectionedDestinations.forEach { (section, items) ->
            // Section label
            Text(
                text = section.label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .padding(start = 28.dp, top = 20.dp, bottom = 4.dp)
                    .fillMaxWidth(),
            )

            items.forEach { destination ->
                val isSelected = destination == selectedDestination
                NavigationDrawerItem(
                    selected = isSelected,
                    onClick = { onDestinationSelected(destination) },
                    icon = {
                        Icon(
                            imageVector = destination.icon,
                            contentDescription = destination.label,
                            modifier = Modifier.size(24.dp),
                        )
                    },
                    label = {
                        Text(
                            text = destination.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) FontWeight.SemiBold
                            else FontWeight.Normal,
                        )
                    },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor   = MaterialTheme.colorScheme.secondaryContainer,
                        selectedIconColor        = MaterialTheme.colorScheme.onSecondaryContainer,
                        selectedTextColor        = MaterialTheme.colorScheme.onSecondaryContainer,
                        unselectedIconColor      = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor      = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp),
                )
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}
