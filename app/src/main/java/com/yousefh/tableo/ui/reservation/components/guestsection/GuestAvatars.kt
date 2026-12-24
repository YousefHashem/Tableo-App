package com.yousefh.tableo.ui.reservation.components.guestsection

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yousefh.tableo.R
import com.yousefh.tableo.ui.theme.TableoGlowAmber
import com.yousefh.tableo.ui.theme.TableoGlowBlue
import com.yousefh.tableo.ui.theme.TableoGlowCoral
import com.yousefh.tableo.ui.theme.TableoGlowGreen
import com.yousefh.tableo.ui.theme.TableoGlowOrange
import com.yousefh.tableo.ui.theme.TableoGlowPink
import com.yousefh.tableo.ui.theme.TableoGlowPurple
import com.yousefh.tableo.ui.theme.TableoGlowViolet

private val AvatarFallbacks = listOf(
    "👨🏻", "👩🏽", "👨🏽", "👩🏻", "👩🏼",
    "👨🏾", "👩🏾", "👨🏼", "👩🏿", "👨🏻"
)

private val AvatarGlowPalette = listOf(
    TableoGlowBlue,
    TableoGlowGreen,
    TableoGlowCoral,
    TableoGlowOrange,
    TableoGlowPurple,
    TableoGlowPink,
    TableoGlowAmber,
    TableoGlowViolet
)

@Composable
fun rememberGuestAvatarPainters(): List<Painter> {
    val avatar1 = painterResource(R.drawable.avatar1)
    val avatar2 = painterResource(R.drawable.avatar2)
    val avatar3 = painterResource(R.drawable.avatar3)
    val avatar4 = painterResource(R.drawable.avatar4)
    val avatar5 = painterResource(R.drawable.avatar5)
    val avatar6 = painterResource(R.drawable.avatar6)
    val avatar7 = painterResource(R.drawable.avatar7)
    val avatar8 = painterResource(R.drawable.avatar8)
    val avatar9 = painterResource(R.drawable.avatar9)
    val avatar10 = painterResource(R.drawable.avatar10)

    return remember(
        avatar1, avatar2, avatar3, avatar4, avatar5,
        avatar6, avatar7, avatar8, avatar9, avatar10
    ) {
        listOf(
            avatar1, avatar2, avatar3, avatar4, avatar5,
            avatar6, avatar7, avatar8, avatar9, avatar10
        )
    }
}

@Composable
internal fun AnimatedGuestAvatars(
    count: Int,
    maxGuests: Int,
    avatarPainters: List<Painter>,
    avatarSize: Dp,
    overlap: Dp,
    modifier: Modifier = Modifier
) {
    Layout(
        modifier = modifier.clipToBounds(),
        content = {
            repeat(maxGuests) { index ->
                key(index) {
                    GuestAvatarVisibility(
                        visible = index < count,
                        index = index,
                        painter = avatarPainters.getOrNull(index),
                        avatarSize = avatarSize
                    )
                }
            }
        }
    ) { measurables, constraints ->

        val childConstraints = constraints.copy(
            minWidth = 0,
            minHeight = 0
        )

        val placeables = measurables.map { measurable ->
            measurable.measure(childConstraints)
        }

        val visiblePlaceables = placeables.filter {
            it.width > 0 && it.height > 0
        }

        // Available layout dimensions.
        val layoutWidth = constraints.constrainWidth(
            if (constraints.hasBoundedWidth) {
                constraints.maxWidth
            } else {
                visiblePlaceables.sumOf { it.width }
            }
        )

        val layoutHeight = constraints.constrainHeight(
            if (constraints.hasBoundedHeight) {
                constraints.maxHeight
            } else {
                avatarSize.roundToPx()
            }
        )

        // Calculate the total width before overlapping.
        val avatarsWidth = visiblePlaceables.sumOf { it.width }

        // Increase overlap automatically when avatars exceed available width.
        val requiredOverlap = if (visiblePlaceables.size > 1) {
            val overflow = (avatarsWidth - layoutWidth).coerceAtLeast(0)
            val gaps = visiblePlaceables.size - 1

            (overflow + gaps - 1) / gaps
        } else {
            0
        }

        val effectiveOverlap = maxOf(
            overlap.roundToPx(),
            requiredOverlap
        )

        // Final width is guaranteed not to exceed the available width.
        val totalWidth = (
                avatarsWidth -
                        effectiveOverlap * (visiblePlaceables.size - 1)
                ).coerceAtLeast(0)

        val startX = ((layoutWidth - totalWidth) / 2)
            .coerceAtLeast(0)

        layout(
            width = layoutWidth,
            height = layoutHeight
        ) {
            var currentX = startX


            placeables.forEachIndexed { index, placeable ->
                if (placeable.width > 0 && placeable.height > 0) {

                    val staggerOffset = if (index % 2 == 1) {
                        5.dp.roundToPx()
                    } else {
                        0
                    }

                    val y = (
                            (layoutHeight - placeable.height) / 2 -
                                    staggerOffset
                            ).coerceAtLeast(0)

                    placeable.placeRelative(
                        x = currentX,
                        y = y
                    )

                    currentX += placeable.width - effectiveOverlap
                }
            }

        }
    }
}

    @Composable
private fun GuestAvatarVisibility(
    visible: Boolean,
    index: Int,
    painter: Painter?,
    avatarSize: Dp
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(
            animationSpec = tween(190)
        ) + slideInVertically(
            animationSpec = spring<IntOffset>(
                dampingRatio = 0.72f,
                stiffness = 520f
            )
        ) { height -> height / 2 } + scaleIn(
            initialScale = 0.78f,
            animationSpec = spring(
                dampingRatio = 0.72f,
                stiffness = 520f
            )
        ) + expandHorizontally(
            expandFrom = Alignment.CenterHorizontally,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = 520f
            )
        ),
        exit = fadeOut(
            animationSpec = tween(130)
        ) + slideOutVertically(
            animationSpec = tween<IntOffset>(180)
        ) { height -> height / 3 } + scaleOut(
            targetScale = 0.78f
        ) + shrinkHorizontally(
            shrinkTowards = Alignment.CenterHorizontally,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = 520f
            )
        ),
        label = "GuestAvatar_$index"
    ) {
        GuestAvatarItem(
            painter = painter,
            index = index,
            size = avatarSize
        )
    }
}

@Composable
private fun GuestAvatarItem(
    painter: Painter?,
    index: Int,
    size: Dp
) {
    val glowColor = AvatarGlowPalette[index % AvatarGlowPalette.size]

    Box(
        modifier = Modifier
            .size(size)
            .shadow(
                elevation = 10.dp,
                shape = CircleShape,
                ambientColor = glowColor.copy(alpha = 0.55f),
                spotColor = glowColor.copy(alpha = 0.22f)
            )
            .background(
                color = glowColor.copy(alpha = 0.22f),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (painter != null) {
            Image(
                painter = painter,
                contentDescription = stringResource(
                    R.string.cd_guest_avatar,
                    index + 1
                ),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        } else {
            Text(
                text = AvatarFallbacks[index % AvatarFallbacks.size],
                fontSize = 23.sp
            )
        }
    }
}
