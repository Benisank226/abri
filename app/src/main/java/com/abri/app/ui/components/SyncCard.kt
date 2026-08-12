package com.abri.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abri.app.ui.theme.*

/**
 * Reprend .sync-card / .sync-status / .pulse-dot / .sync-count de la maquette.
 *
 * @param syncedCount TODO : actuellement passé en statique depuis DashboardScreen —
 * à remplacer par ContactDao.observeSyncedCount() une fois ContactsReader connecté.
 */
@Composable
fun SyncCard(
    syncedCount: Int,
    lastSyncLabel: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(listOf(TealDim, TealDim.copy(alpha = 0.02f))),
                RoundedCornerShape(22.dp)
            )
            .border(1.dp, Teal.copy(alpha = 0.25f), RoundedCornerShape(22.dp))
            .padding(22.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PulseDot()
            Spacer(Modifier.width(9.dp))
            Text(
                "Synchronisé",
                color = Teal,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.5.sp,
                letterSpacing = 0.6.sp
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            "$syncedCount",
            color = TextPrimary,
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 38.sp
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "contacts sauvegardés · $lastSyncLabel",
            color = TextMuted,
            fontFamily = Inter,
            fontSize = 12.5.sp
        )
    }
}

@Composable
private fun PulseDot() {
    val transition = rememberInfiniteTransition(label = "pulse")
    val scale by transition.animateFloat(
        initialValue = 0.6f,
        targetValue = 2.1f,
        animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing)),
        label = "pulseScale"
    )
    val alpha by transition.animateFloat(
        initialValue = 0.9f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing)),
        label = "pulseAlpha"
    )

    Canvas(modifier = Modifier.size(18.dp)) {
        val center = Offset(size.width / 2, size.height / 2)
        drawCircle(color = Teal, radius = 4.5.dp.toPx(), center = center)
        drawCircle(
            color = Teal.copy(alpha = alpha),
            radius = 4.5.dp.toPx() * scale,
            center = center,
            style = Stroke(width = 1.2.dp.toPx())
        )
    }
}

