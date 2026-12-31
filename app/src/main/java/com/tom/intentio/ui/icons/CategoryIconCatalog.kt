package com.tom.intentio.ui.icons

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bed
import androidx.compose.material.icons.outlined.DirectionsBike
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.LunchDining
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Park
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Sailing
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Terrain
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.ui.graphics.vector.ImageVector
import com.tom.intentio.domain.DEFAULT_CATEGORY_ICON_KEY

data class CategoryIconOption(
    val key: String,
    val label: String,
    val image: ImageVector
)

object CategoryIconCatalog {
    const val DEFAULT_KEY = DEFAULT_CATEGORY_ICON_KEY

    val options = listOf(
        CategoryIconOption("folder", "Folder", Icons.Outlined.Folder),
        CategoryIconOption("heart", "Heart", Icons.Outlined.FavoriteBorder),
        CategoryIconOption("restaurant", "Restaurant", Icons.Outlined.Restaurant),
        CategoryIconOption("food", "Food", Icons.Outlined.LunchDining),
        CategoryIconOption("leaf", "Leaf", Icons.Outlined.Eco),
        CategoryIconOption("fitness", "Fitness", Icons.Outlined.FitnessCenter),
        CategoryIconOption("running", "Running", Icons.Outlined.DirectionsRun),
        CategoryIconOption("bicycle", "Bicycle", Icons.Outlined.DirectionsBike),
        CategoryIconOption("mountain", "Mountain", Icons.Outlined.Terrain),
        CategoryIconOption("sailing", "Sailing", Icons.Outlined.Sailing),
        CategoryIconOption("park", "Park", Icons.Outlined.Park),
        CategoryIconOption("spa", "Spa", Icons.Outlined.Spa),
        CategoryIconOption("bed", "Bed", Icons.Outlined.Bed),
        CategoryIconOption("sun", "Sun", Icons.Outlined.WbSunny),
        CategoryIconOption("moon", "Moon", Icons.Outlined.NightsStay),
        CategoryIconOption("water", "Water", Icons.Outlined.WaterDrop),
        CategoryIconOption("fire", "Fire", Icons.Outlined.LocalFireDepartment),
        CategoryIconOption("star", "Star", Icons.Outlined.Star)
    )

    fun find(key: String): CategoryIconOption =
        options.firstOrNull { it.key == key } ?: options.first { it.key == DEFAULT_KEY }
}