//package com.yousefh.tableo.ui.reservation.components
//
//import androidx.compose.animation.AnimatedContent
//import androidx.compose.animation.AnimatedVisibility
//import androidx.compose.animation.core.FastOutSlowInEasing
//import androidx.compose.animation.core.Spring
//import androidx.compose.animation.core.spring
//import androidx.compose.animation.core.tween
//import androidx.compose.animation.expandHorizontally
//import androidx.compose.animation.fadeIn
//import androidx.compose.animation.fadeOut
//import androidx.compose.animation.scaleIn
//import androidx.compose.animation.scaleOut
//import androidx.compose.animation.shrinkHorizontally
//import androidx.compose.animation.slideInVertically
//import androidx.compose.animation.slideOutVertically
//import androidx.compose.animation.togetherWith
//import androidx.compose.foundation.BorderStroke
//import androidx.compose.foundation.Image
//import androidx.compose.foundation.background
//import androidx.compose.foundation.border
//import androidx.compose.foundation.clickable
//import androidx.compose.foundation.interaction.MutableInteractionSource
//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.layout.BoxWithConstraints
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.Row
//import androidx.compose.foundation.layout.Spacer
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.height
//import androidx.compose.foundation.layout.padding
//import androidx.compose.foundation.layout.size
//import androidx.compose.foundation.layout.width
//import androidx.compose.foundation.shape.CircleShape
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material3.MaterialTheme
//import androidx.compose.material3.Surface
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.key
//import androidx.compose.runtime.remember
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.draw.clip
//import androidx.compose.ui.draw.clipToBounds
//import androidx.compose.ui.draw.shadow
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.graphics.painter.Painter
//import androidx.compose.ui.layout.ContentScale
//import androidx.compose.ui.layout.Layout
//import androidx.compose.ui.res.painterResource
//import androidx.compose.ui.res.pluralStringResource
//import androidx.compose.ui.res.stringResource
//import androidx.compose.ui.semantics.Role
//import androidx.compose.ui.semantics.contentDescription
//import androidx.compose.ui.semantics.semantics
//import androidx.compose.ui.text.font.FontFamily
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.text.style.TextAlign
//import androidx.compose.ui.text.style.TextOverflow
//import androidx.compose.ui.unit.Dp
//import androidx.compose.ui.unit.IntOffset
//import androidx.compose.ui.unit.constrainHeight
//import androidx.compose.ui.unit.constrainWidth
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import com.yousefh.feature.R
//
//private const val DEFAULT_MIN_GUESTS = 1
//private const val DEFAULT_MAX_GUESTS = 10
//
//private val AvatarFallbacks = listOf(
//    "👨🏻", "👩🏽", "👨🏽", "👩🏻", "👩🏼",
//    "👨🏾", "👩🏾", "👨🏼", "👩🏿", "👨🏻"
//)
//
//@Composable
//fun rememberGuestAvatarPainters(): List<Painter> {
//    val avatar1 = painterResource(R.drawable.avatar1)
//    val avatar2 = painterResource(R.drawable.avatar2)
//    val avatar3 = painterResource(R.drawable.avatar3)
//    val avatar4 = painterResource(R.drawable.avatar4)
//    val avatar5 = painterResource(R.drawable.avatar5)
//    val avatar6 = painterResource(R.drawable.avatar6)
//    val avatar7 = painterResource(R.drawable.avatar7)
//    val avatar8 = painterResource(R.drawable.avatar8)
//    val avatar9 = painterResource(R.drawable.avatar9)
//    val avatar10 = painterResource(R.drawable.avatar10)
//
//    return remember(
//        avatar1, avatar2, avatar3, avatar4, avatar5,
//        avatar6, avatar7, avatar8, avatar9, avatar10
//    ) {
//        listOf(
//            avatar1, avatar2, avatar3, avatar4, avatar5,
//            avatar6, avatar7, avatar8, avatar9, avatar10
//        )
//    }
//}
//
//@Composable
//fun GuestCounterSection(
//    guestCount: Int,
//    onGuestCountChanged: (Int) -> Unit,
//    modifier: Modifier = Modifier,
//    minGuests: Int = DEFAULT_MIN_GUESTS,
//    maxGuests: Int = DEFAULT_MAX_GUESTS,
//    avatarPainters: List<Painter> = emptyList()
//) {
//    require(maxGuests > 0) {
//        "maxGuests must be greater than zero"
//    }
//    val safeMin = minGuests.coerceIn(0, maxGuests)
//    val safeCount = guestCount.coerceIn(safeMin, maxGuests)
//
//    fun changeCount(delta: Int) {
//        val newCount = (safeCount + delta).coerceIn(safeMin, maxGuests)
//        if (newCount != safeCount) {
//            onGuestCountChanged(newCount)
//        }
//    }
//
//    Surface(
//        modifier = modifier.fillMaxWidth(),
//        shape = RoundedCornerShape(24.dp),
//        color = MaterialTheme.colorScheme.surface,
//        border = BorderStroke(
//            width = 1.dp,
//            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
//        ),
//        shadowElevation = 1.dp
//    ) {
//        BoxWithConstraints(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(horizontal = 12.dp, vertical = 18.dp)
//        ) {
//            val avatarSize = when {
//                maxWidth < 290.dp -> 32.dp
//                maxWidth < 340.dp -> 38.dp
//                else -> 44.dp
//            }
//
//            val avatarOverlap = avatarSize * 0.26f
//
//            Column(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalAlignment = Alignment.CenterHorizontally
//            ) {
//                Box(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .height(26.dp),
//                    contentAlignment = Alignment.Center
//                ) {
//                    Text(
//                        text = stringResource(R.string.reservation_guest_prompt),
//                        fontSize = 15.sp,
//                        fontWeight = FontWeight.Medium,
//                        color = MaterialTheme.colorScheme.onSurface,
//                        maxLines = 1
//                    )
//                }
//
//                Spacer(Modifier.height(6.dp))
//
//                Box(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .height(84.dp),
//                    contentAlignment = Alignment.Center
//                ) {
//                    Row(
//                        verticalAlignment = Alignment.CenterVertically,
//                        horizontalArrangement = Arrangement.spacedBy(22.dp)
//                    ) {
//                        GuestCounterButton(
//                            symbol = "−",
//                            enabled = safeCount > safeMin,
//                            description = stringResource(R.string.cd_remove_guest),
//                            onClick = { changeCount(-1) }
//                        )
//
//                        // Fixed container prevents counter digits from shifting +/- buttons.
//                        Box(
//                            modifier = Modifier
//                                .width(104.dp)
//                                .height(80.dp)
//                                .clipToBounds(),
//                            contentAlignment = Alignment.Center
//                        ) {
//                            AnimatedContent(
//                                targetState = safeCount,
//                                modifier = Modifier.fillMaxSize(),
//                                contentAlignment = Alignment.Center,
//                                transitionSpec = {
//                                    val direction = if (targetState > initialState) 1 else -1
//                                    (
//                                            slideInVertically(
//                                                animationSpec = tween<IntOffset>(
//                                                    durationMillis = 220,
//                                                    easing = FastOutSlowInEasing
//                                                )
//                                            ) { height -> direction * height / 3 } + fadeIn(
//                                                animationSpec = tween(160)
//                                            )
//                                            ) togetherWith (
//                                            slideOutVertically(
//                                                animationSpec = tween<IntOffset>(durationMillis = 160)
//                                            ) { height -> -direction * height / 3 } + fadeOut(
//                                                animationSpec = tween(100)
//                                            )
//                                            )
//                                },
//                                label = "GuestNumber"
//                            ) { count ->
//                                Text(
//                                    text = count.toString(),
//                                    modifier = Modifier.fillMaxWidth(),
//                                    textAlign = TextAlign.Center,
//                                    fontSize = 62.sp,
//                                    lineHeight = 68.sp,
//                                    fontWeight = FontWeight.SemiBold,
//                                    fontFamily = FontFamily.SansSerif,
//                                    color = MaterialTheme.colorScheme.onSurface,
//                                    maxLines = 1,
//                                    softWrap = false,
//                                    overflow = TextOverflow.Clip
//                                )
//                            }
//                        }
//
//                        GuestCounterButton(
//                            symbol = "+",
//                            enabled = safeCount < maxGuests,
//                            description = stringResource(R.string.cd_add_guest),
//                            onClick = { changeCount(1) }
//                        )
//                    }
//                }
//
//                Spacer(Modifier.height(6.dp))
//
//                AnimatedGuestAvatars(
//                    count = safeCount,
//                    maxGuests = maxGuests,
//                    avatarPainters = avatarPainters,
//                    avatarSize = avatarSize,
//                    overlap = avatarOverlap,
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .height(avatarSize + 16.dp)
//                )
//
//                Box(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .height(20.dp),
//                    contentAlignment = Alignment.Center
//                ) {
//                    MaximumGuestsMessage(
//                        visible = safeCount == maxGuests,
//                        maxGuests = maxGuests
//                    )
//                }
//            }
//        }
//    }
//}
//
//@Composable
//private fun GuestCounterButton(
//    symbol: String,
//    enabled: Boolean,
//    description: String,
//    onClick: () -> Unit
//) {
//    val interactionSource = remember { MutableInteractionSource() }
//    val surfaceColor = MaterialTheme.colorScheme.surface
//    val borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
//    val enabledContentColor = MaterialTheme.colorScheme.onSurface
//    val disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f)
//    val shadowColor = MaterialTheme.colorScheme.scrim
//
//    Box(
//        modifier = Modifier
//            .size(46.dp)
//            .shadow(
//                elevation = 2.dp,
//                shape = CircleShape,
//                ambientColor = shadowColor.copy(alpha = 0.08f),
//                spotColor = shadowColor.copy(alpha = 0.12f)
//            )
//            .background(
//                color = surfaceColor,
//                shape = CircleShape
//            )
//            .border(
//                width = 0.75.dp,
//                color = borderColor,
//                shape = CircleShape
//            )
//            .clip(CircleShape)
//            .clickable(
//                enabled = enabled,
//                interactionSource = interactionSource,
//                indication = null,
//                role = Role.Button,
//                onClick = onClick
//            )
//            .semantics {
//                contentDescription = description
//            },
//        contentAlignment = Alignment.Center
//    ) {
//        Text(
//            text = symbol,
//            fontSize = 22.sp,
//            lineHeight = 24.sp,
//            fontWeight = FontWeight.Medium,
//            color = if (enabled) enabledContentColor else disabledContentColor
//        )
//    }
//}
//
//// Separate composable avoids ColumnScope.AnimatedVisibility resolution inside Layout.
//@Composable
//private fun GuestAvatarVisibility(
//    visible: Boolean,
//    index: Int,
//    painter: Painter?,
//    avatarSize: Dp
//) {
//    AnimatedVisibility(
//        visible = visible,
//        enter = fadeIn(
//            animationSpec = tween(190)
//        ) + slideInVertically(
//            animationSpec = spring<IntOffset>(
//                dampingRatio = 0.72f,
//                stiffness = 520f
//            )
//        ) { height ->
//            height / 2
//        } + scaleIn(
//            initialScale = 0.78f,
//            animationSpec = spring(
//                dampingRatio = 0.72f,
//                stiffness = 520f
//            )
//        ) + expandHorizontally(
//            expandFrom = Alignment.CenterHorizontally,
//            animationSpec = spring(
//                dampingRatio = Spring.DampingRatioNoBouncy,
//                stiffness = 520f
//            )
//        ),
//        exit = fadeOut(
//            animationSpec = tween(130)
//        ) + slideOutVertically(
//            animationSpec = tween<IntOffset>(180)
//        ) { height ->
//            height / 3
//        } + scaleOut(
//            targetScale = 0.78f
//        ) + shrinkHorizontally(
//            shrinkTowards = Alignment.CenterHorizontally,
//            animationSpec = spring(
//                dampingRatio = Spring.DampingRatioNoBouncy,
//                stiffness = 520f
//            )
//        ),
//        label = "GuestAvatar_$index"
//    ) {
//        GuestAvatarItem(
//            painter = painter,
//            index = index,
//            size = avatarSize
//        )
//    }
//}
//
//@Composable
//private fun AnimatedGuestAvatars(
//    count: Int,
//    maxGuests: Int,
//    avatarPainters: List<Painter>,
//    avatarSize: Dp,
//    overlap: Dp,
//    modifier: Modifier = Modifier
//) {
//    Layout(
//        modifier = modifier.clipToBounds(),
//        content = {
//            repeat(maxGuests) { index ->
//                key(index) {
//                    GuestAvatarVisibility(
//                        visible = index < count,
//                        index = index,
//                        painter = avatarPainters.getOrNull(index),
//                        avatarSize = avatarSize
//                    )
//                }
//            }
//        }
//    ) { measurables, constraints ->
//        val childConstraints = constraints.copy(
//            minWidth = 0,
//            minHeight = 0
//        )
//
//        val placeables = measurables.map { measurable ->
//            measurable.measure(childConstraints)
//        }
//
//        val visiblePlaceables = placeables.filter {
//            it.width > 0 && it.height > 0
//        }
//
//        val overlapPx = overlap.roundToPx()
//
//        val totalWidth = if (visiblePlaceables.isEmpty()) {
//            0
//        } else {
//            (
//                    visiblePlaceables.sumOf { it.width } -
//                            overlapPx * (visiblePlaceables.size - 1)
//                    ).coerceAtLeast(0)
//        }
//
//        val layoutWidth = constraints.constrainWidth(
//            if (constraints.hasBoundedWidth) {
//                constraints.maxWidth
//            } else {
//                totalWidth
//            }
//        )
//
//        val layoutHeight = constraints.constrainHeight(
//            if (constraints.hasBoundedHeight) {
//                constraints.maxHeight
//            } else {
//                avatarSize.roundToPx()
//            }
//        )
//
//        val startX = ((layoutWidth - totalWidth) / 2).coerceAtLeast(0)
//
//        layout(
//            width = layoutWidth,
//            height = layoutHeight
//        ) {
//            var currentX = startX
//
//            placeables.forEach { placeable ->
//                if (placeable.width > 0 && placeable.height > 0) {
//                    val y = ((layoutHeight - placeable.height) / 2).coerceAtLeast(0)
//                    placeable.placeRelative(x = currentX, y = y)
//                    currentX += placeable.width - overlapPx
//                }
//            }
//        }
//    }
//}
//
//@Composable
//private fun avatarBackdropColor(index: Int): Color {
//    val scheme = MaterialTheme.colorScheme
//    return when (index % 3) {
//        0 -> scheme.secondary.copy(alpha = 0.38f)
//        1 -> scheme.surfaceVariant
//        else -> scheme.tertiary.copy(alpha = 0.28f)
//    }
//}
//
//@Composable
//private fun GuestAvatarItem(
//    painter: Painter?,
//    index: Int,
//    size: Dp
//) {
//    val borderColor = MaterialTheme.colorScheme.surface
//
//    Box(
//        modifier = Modifier
//            .size(size)
//            .shadow(
//                elevation = 2.dp,
//                shape = CircleShape
//            )
//            .clip(CircleShape)
//            .background(avatarBackdropColor(index))
//            .border(
//                width = 1.5.dp,
//                color = borderColor,
//                shape = CircleShape
//            ),
//        contentAlignment = Alignment.Center
//    ) {
//        if (painter != null) {
//            Image(
//                painter = painter,
//                contentDescription = stringResource(R.string.cd_guest_avatar, index + 1),
//                modifier = Modifier
//                    .fillMaxSize()
//                    .clip(CircleShape),
//                contentScale = ContentScale.Crop
//            )
//        } else {
//            Text(
//                text = AvatarFallbacks[index % AvatarFallbacks.size],
//                fontSize = 23.sp
//            )
//        }
//    }
//}
//
//@Composable
//private fun MaximumGuestsMessage(
//    visible: Boolean,
//    maxGuests: Int
//) {
//    AnimatedVisibility(
//        visible = visible,
//        enter = fadeIn(
//            animationSpec = tween(300)
//        ) + slideInVertically(
//            animationSpec = spring<IntOffset>(
//                dampingRatio = Spring.DampingRatioNoBouncy,
//                stiffness = Spring.StiffnessMedium
//            )
//        ) { height ->
//            height / 2
//        },
//        exit = fadeOut(
//            animationSpec = tween(160)
//        ) + slideOutVertically(
//            animationSpec = tween<IntOffset>(160)
//        ) { height ->
//            height / 3
//        },
//        label = "MaximumGuestsMessage"
//    ) {
//        Text(
//            text = pluralStringResource(
//                id = R.plurals.reservation_max_guests,
//                count = maxGuests,
//                maxGuests
//            ),
//            fontSize = 11.sp,
//            fontWeight = FontWeight.Normal,
//            color = MaterialTheme.colorScheme.onSurfaceVariant,
//            textAlign = TextAlign.Center,
//            maxLines = 1
//        )
//    }
//}
