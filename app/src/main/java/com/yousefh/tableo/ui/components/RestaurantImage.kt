package com.yousefh.tableo.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.yousefh.tableo.R

@DrawableRes
fun fallbackRestaurantDrawable(
    restaurantName: String,
    isCover: Boolean = false,
): Int {
    val normalized = restaurantName.lowercase()
    return when {
        normalized.contains("garden") -> R.drawable.placeholder
        isCover -> R.drawable.placeholder
        else -> R.drawable.placeholder
    }
}

@Composable
fun RestaurantImage(
    imageUrl: String?,
    restaurantName: String,
    modifier: Modifier = Modifier,
    isCover: Boolean = false,
) {
    val fallbackRes = fallbackRestaurantDrawable(
        restaurantName = restaurantName,
        isCover = isCover,
    )
    val fallbackPainter = painterResource(id = fallbackRes)

    AsyncImage(
        model = imageUrl?.takeIf { it.isNotBlank() },
        contentDescription = restaurantName,
        placeholder = fallbackPainter,
        error = fallbackPainter,
        fallback = fallbackPainter,
        contentScale = ContentScale.Crop,
        modifier = modifier,
    )
}