package com.yousefh.tableo.ui.reservation.components.guestsection

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yousefh.tableo.R
import com.yousefh.tableo.ui.theme.TableoMuted

@Composable
internal fun MaximumGuestsMessage(
    visible: Boolean,
    maxGuests: Int
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(
            animationSpec = tween(300)
        ) + slideInVertically(
            animationSpec = spring<IntOffset>(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium
            )
        ) { height -> height / 2 },
        exit = fadeOut(
            animationSpec = tween(160)
        ) + slideOutVertically(
            animationSpec = tween<IntOffset>(160)
        ) { height -> height / 3 },
        label = "MaximumGuestsMessage"
    ) {
        Text(
            text = pluralStringResource(
                id = R.plurals.reservation_max_guests,
                count = maxGuests,
                maxGuests
            ),
            fontSize = 11.sp,
            fontWeight = FontWeight.Normal,
            color = TableoMuted,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}
