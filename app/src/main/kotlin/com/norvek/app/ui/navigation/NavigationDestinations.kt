package com.norvek.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector

enum class DockTab(
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
) {
    Home("Home", Icons.Outlined.Home, Icons.Filled.Home),
    Favorites("Favorites", Icons.Outlined.FavoriteBorder, Icons.Filled.Favorite),
    Recent("Recent", Icons.Outlined.History, Icons.Filled.History),
    Files("Files", Icons.Outlined.Folder, Icons.Filled.Folder),
}

enum class RailDestination(
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    val section: NavSection,
) {
    Library("Library", Icons.AutoMirrored.Outlined.LibraryBooks, Icons.AutoMirrored.Filled.LibraryBooks, NavSection.Library),
    Recent("Recent", Icons.Outlined.History, Icons.Filled.History, NavSection.Browse),
    Favorites("Favorites", Icons.Outlined.FavoriteBorder, Icons.Filled.Favorite, NavSection.Personal),
    Files("Files", Icons.Outlined.Folder, Icons.Filled.Folder, NavSection.Personal),
    Settings("Settings", Icons.Outlined.Settings, Icons.Filled.Settings, NavSection.Personal),
}

enum class NavSection(val label: String) {
    Library("Library"),
    Browse("Browse"),
    Personal("Personal"),
}

val railSectionedDestinations: List<Pair<NavSection, List<RailDestination>>> = NavSection.entries.map { section ->
    section to RailDestination.entries.filter { it.section == section }
}

enum class DrawerDestination(
    val label: String,
    val icon: ImageVector,
    val section: NavSection,
) {
    Library("Library", Icons.AutoMirrored.Outlined.LibraryBooks, NavSection.Library),
    Recent("Recent", Icons.Outlined.History, NavSection.Browse),
    Favorites("Favorites", Icons.Outlined.FavoriteBorder, NavSection.Personal),
    Files("Files", Icons.Outlined.Folder, NavSection.Personal),
    Settings("Settings", Icons.Outlined.Settings, NavSection.Personal),
}

val drawerSectionedDestinations: List<Pair<NavSection, List<DrawerDestination>>> = NavSection.entries.map { section ->
    section to DrawerDestination.entries.filter { it.section == section }
}
