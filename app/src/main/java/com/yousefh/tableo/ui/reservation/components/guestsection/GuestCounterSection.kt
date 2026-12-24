package com.yousefh.tableo.ui.reservation.components.guestsection

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.yousefh.tableo.R
import com.yousefh.tableo.ui.theme.TableoInk
import com.yousefh.tableo.ui.theme.TableoOutline
import com.yousefh.tableo.ui.theme.TableoSurface
import com.yousefh.tableo.ui.theme.TableoTheme

private const val DEFAULT_MIN_GUESTS = 1
private const val DEFAULT_MAX_GUESTS = 10

@Composable
fun GuestCounterSection(
    guestCount: Int,
    onGuestCountChanged: (Int) -> Unit,
    modifier: Modifier = Modifier,
    minGuests: Int = DEFAULT_MIN_GUESTS,
    maxGuests: Int = DEFAULT_MAX_GUESTS,
    avatarPainters: List<Painter> = emptyList()
) {
    require(maxGuests > 0) {
        "maxGuests must be greater than zero"
    }

    val safeMin = minGuests.coerceIn(0, maxGuests)
    val safeCount = guestCount.coerceIn(safeMin, maxGuests)
    val resolvedAvatarPainters = if (avatarPainters.isEmpty()) {
        rememberGuestAvatarPainters()
    } else {
        avatarPainters
    }

    fun changeCount(delta: Int) {
        val newCount = (safeCount + delta).coerceIn(safeMin, maxGuests)
        if (newCount != safeCount) {
            onGuestCountChanged(newCount)
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = TableoSurface,
        border = BorderStroke(
            width = 1.dp,
            color = TableoOutline.copy(alpha = 0.55f)
        ),
        shadowElevation = 1.dp
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 18.dp)
        ) {
            val avatarSize = when {
                maxWidth < 300.dp -> 38.dp
                maxWidth < 360.dp -> 42.dp
                else -> 44.dp
            }
            val avatarOverlap = avatarSize * 0.18f

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(26.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.reservation_guest_prompt),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = TableoInk,
                        maxLines = 1
                    )
                }

                Spacer(Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(84.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(22.dp)
                    ) {
                        GuestCounterButton(
                            symbol = "−",
                            enabled = safeCount > safeMin,
                            description = stringResource(R.string.cd_remove_guest),
                            onClick = { changeCount(-1) }
                        )

                        Box(
                            modifier = Modifier
                                .width(104.dp)
                                .height(80.dp)
                                .clipToBounds(),
                            contentAlignment = Alignment.Center
                        ) {
                            AnimatedContent(
                                targetState = safeCount,
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center,
                                transitionSpec = {
                                    val direction = if (targetState > initialState) 1 else -1
                                    (
                                        slideInVertically(
                                            animationSpec = tween<IntOffset>(
                                                durationMillis = 220,
                                                easing = FastOutSlowInEasing
                                            )
                                        ) { height -> direction * height / 3 } + fadeIn(
                                            animationSpec = tween(160)
                                        )
                                    ) togetherWith (
                                        slideOutVertically(
                                            animationSpec = tween<IntOffset>(durationMillis = 160)
                                        ) { height -> -direction * height / 3 } + fadeOut(
                                            animationSpec = tween(100)
                                        )
                                    )
                                },
                                label = "GuestNumber"
                            ) { count ->
                                Text(
                                    text = count.toString(),
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center,
                                    fontSize = 62.sp,
                                    lineHeight = 68.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = FontFamily.SansSerif,
                                    color = TableoInk,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Clip
                                )
                            }
                        }

                        GuestCounterButton(
                            symbol = "+",
                            enabled = safeCount < maxGuests,
                            description = stringResource(R.string.cd_add_guest),
                            onClick = { changeCount(1) }
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                AnimatedGuestAvatars(
                    count = safeCount,
                    maxGuests = maxGuests,
                    avatarPainters = resolvedAvatarPainters,
                    avatarSize = avatarSize,
                    overlap = avatarOverlap,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(avatarSize + 16.dp)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    MaximumGuestsMessage(
                        visible = safeCount == maxGuests,
                        maxGuests = maxGuests
                    )
                }
            }
        }
    }
}

@Preview(
    name = "Guest Counter - Tableo",
    showBackground = true,
    widthDp = 360,
    heightDp = 360
)
@Composable
private fun GuestCounterSectionPreview() {
    TableoTheme {
        GuestCounterSection(
            guestCount = 7,
            onGuestCountChanged = {}
        )
    }
}
