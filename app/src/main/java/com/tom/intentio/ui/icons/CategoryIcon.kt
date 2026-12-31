package com.tom.intentio.ui.icons

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.tom.intentio.domain.Category

@Composable
fun CategoryIcon(
    category: Category,
    modifier: Modifier = Modifier
) {
    Icon(
        imageVector = CategoryIconCatalog.find(category.iconKey).image,
        contentDescription = "${category.name} category icon",
        modifier = modifier,
        tint = MaterialTheme.colorScheme.primary
    )
}