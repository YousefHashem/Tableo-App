package com.yousefh.tableo.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val TableoCream = Color(0xFFFBF7F2)
val TableoSurface = Color(0xFFFFFFFF)
val TableoBeige = Color(0xFFF3ECE4)
val TableoOutline = Color(0xFFE6DDD4)
val TableoDark = Color(0xFF1E1B18)
val TableoInk = Color(0xFF1C1917)
val TableoMuted = Color(0xFF6B635B)
val TableoPeach = Color(0xFFF6A57E)
val TableoStarGold = Color(0xFFF4B400)
val TableoSoftLavender = Color(0xFFA7B4E8)
val TableoError = Color(0xFFC62828)
val TableoErrorContainer = Color(0xFFFDECEC)

private val TableoLightColorScheme = lightColorScheme(
    primary = TableoDark,
    onPrimary = Color.White,
    secondary = TableoPeach,
    onSecondary = TableoInk,
    tertiary = TableoSoftLavender,
    onTertiary = TableoInk,
    background = TableoCream,
    onBackground = TableoInk,
    surface = TableoSurface,
    onSurface = TableoInk,
    surfaceVariant = TableoBeige,
    onSurfaceVariant = TableoMuted,
    outline = TableoOutline,
    error = TableoError,
    errorContainer = TableoErrorContainer,
    onErrorContainer = TableoError,
)

private val TableoTypography = Typography(
    headlineLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        color = TableoInk,
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        color = TableoInk,
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        color = TableoInk,
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        color = TableoInk,
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = TableoMuted,
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
    ),
)

@Composable
fun TableoTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = TableoLightColorScheme,
        typography = TableoTypography,
        content = content,
    )
}