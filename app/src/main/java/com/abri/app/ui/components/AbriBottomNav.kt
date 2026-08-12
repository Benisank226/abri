package com.abri.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abri.app.ui.theme.Bg
import com.abri.app.ui.theme.BorderColor
import com.abri.app.ui.theme.Gold
import com.abri.app.ui.theme.Inter
import com.abri.app.ui.theme.TextFaint
import kotlin.math.cos
import kotlin.math.sin

enum class AbriTab { HOME, CONTACTS, SETTINGS }

/**
 * Reprend .bottom-nav de la maquette. "Contacts" est un onglet de destination future
 * (pas encore d'écran dédié — TODO à créer si on veut une vue dédiée à la liste complète).
 */
@Composable
fun AbriBottomNav(
    active: AbriTab,
    onHome: () -> Unit,
    onContacts: () -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Bg.copy(alpha = 0.92f))
            .drawBehind {
                drawLine(
                    color = BorderColor,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx()
                )
            }
            .padding(horizontal = 26.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        NavItem("Accueil", active == AbriTab.HOME, onHome) { color, s -> drawHomeIcon(color, s) }
        NavItem("Contacts", active == AbriTab.CONTACTS, onContacts) { color, s -> drawContactsIcon(color, s) }
        NavItem("Paramètres", active == AbriTab.SETTINGS, onSettings) { color, s -> drawSettingsIcon(color, s) }
    }
}

@Composable
private fun RowScope.NavItem(
    label: String,
    isActive: Boolean,
    onClick: () -> Unit,
    icon: DrawScope.(color: Color, size: Float) -> Unit
) {
    val color = if (isActive) Gold else TextFaint
    Column(
        modifier = Modifier
            .weight(1f)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(modifier = Modifier.size(19.dp)) { icon(color, size.minDimension) }
        Spacer(Modifier.height(5.dp))
        Text(label, color = color, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 10.5.sp)
    }
}

private fun DrawScope.drawHomeIcon(color: Color, s: Float) {
    val stroke = Stroke(width = s * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val roof = Path().apply {
        moveTo(s * 0.15f, s * 0.5f); lineTo(s * 0.5f, s * 0.15f); lineTo(s * 0.85f, s * 0.5f)
    }
    drawPath(roof, color, style = stroke)
    val body = Path().apply {
        moveTo(s * 0.25f, s * 0.45f); lineTo(s * 0.25f, s * 0.9f)
        lineTo(s * 0.75f, s * 0.9f); lineTo(s * 0.75f, s * 0.45f)
    }
    drawPath(body, color, style = stroke)
}

private fun DrawScope.drawContactsIcon(color: Color, s: Float) {
    drawCircle(color, radius = s * 0.18f, center = Offset(s * 0.5f, s * 0.32f), style = Stroke(width = s * 0.09f))
    val shoulders = Path().apply {
        moveTo(s * 0.18f, s * 0.92f)
        cubicTo(s * 0.18f, s * 0.65f, s * 0.82f, s * 0.65f, s * 0.82f, s * 0.92f)
    }
    drawPath(shoulders, color, style = Stroke(width = s * 0.09f, cap = StrokeCap.Round))
}

private fun DrawScope.drawSettingsIcon(color: Color, s: Float) {
    drawCircle(color, radius = s * 0.16f, center = Offset(s * 0.5f, s * 0.5f), style = Stroke(width = s * 0.09f))
    for (i in 0 until 6) {
        val angle = Math.toRadians((i * 60).toDouble())
        val cx = s * 0.5f + (s * 0.38f) * cos(angle).toFloat()
        val cy = s * 0.5f + (s * 0.38f) * sin(angle).toFloat()
        drawCircle(color, radius = s * 0.045f, center = Offset(cx, cy))
    }
}
