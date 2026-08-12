package com.abri.app.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.abri.app.ui.theme.BorderColor
import com.abri.app.ui.theme.SurfaceStrong
import com.abri.app.ui.theme.Teal
import com.abri.app.ui.theme.TealDim
import com.abri.app.ui.theme.TextFaint

/**
 * Reprend .toggle / .toggle.off de la maquette.
 */
@Composable
fun AbriToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val trackColor = if (checked) TealDim else SurfaceStrong
    val borderColor = if (checked) Teal.copy(alpha = 0.35f) else BorderColor
    val thumbColor = if (checked) Teal else TextFaint
    val offsetX by animateDpAsState(if (checked) 20.dp else 2.dp, label = "toggleOffset")

    Box(
        modifier = modifier
            .size(width = 42.dp, height = 24.dp)
            .background(trackColor, RoundedCornerShape(20.dp))
            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { onCheckedChange(!checked) }
            )
    ) {
        Box(
            modifier = Modifier
                .offset(x = offsetX, y = 2.dp)
                .size(18.dp)
                .background(thumbColor, CircleShape)
        )
    }
}
