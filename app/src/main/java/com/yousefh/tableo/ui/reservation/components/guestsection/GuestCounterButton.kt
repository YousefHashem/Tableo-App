package com.yousefh.tableo.ui.reservation.components.guestsection

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yousefh.tableo.ui.theme.TableoInk
import com.yousefh.tableo.ui.theme.TableoOutline
import com.yousefh.tableo.ui.theme.TableoSurface

@Composable
internal fun GuestCounterButton(
    symbol: String,
    enabled: Boolean,
    description: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .size(46.dp)
            .shadow(
                elevation = 2.dp,
                shape = CircleShape,
                ambientColor = TableoInk.copy(alpha = 0.08f),
                spotColor = TableoInk.copy(alpha = 0.12f)
            )
            .background(
                color = TableoSurface,
                shape = CircleShape
            )
            .border(
                width = 0.75.dp,
                color = TableoOutline.copy(alpha = 0.7f),
                shape = CircleShape
            )
            .clip(CircleShape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
            .semantics {
                contentDescription = description
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol,
            fontSize = 22.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Medium,
            color = if (enabled) TableoInk else TableoInk.copy(alpha = 0.28f)
        )
    }
}
