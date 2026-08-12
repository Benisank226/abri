package com.abri.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.abri.app.ui.theme.BorderColor
import com.abri.app.ui.theme.Gold
import com.abri.app.ui.theme.Teal
import kotlin.math.cos
import kotlin.math.sin

/**
 * Reconstruit l'animation .anchor-orbit de la maquette :
 * deux anneaux tournant en sens opposé, avec des points or/teal en orbite,
 * et une icône abri (toit stylisé) fixe au centre.
 */
@Composable
fun OrbitAnimation(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "orbit")

    val angleOuter by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart),
        label = "outer"
    )
    val angleInner by transition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(10000, easing = LinearEasing), RepeatMode.Restart),
        label = "inner"
    )

    Box(modifier = modifier.size(180.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(180.dp)) {
            val center = Offset(size.width / 2, size.height / 2)
            val outerRadius = size.width / 2
            val innerRadius = size.width * (130f / 180f) / 2

            // Anneaux (juste le contour, discret)
            drawCircle(color = BorderColor, radius = outerRadius, center = center, style = Stroke(width = 1.dp.toPx()))
            drawCircle(color = BorderColor, radius = innerRadius, center = center, style = Stroke(width = 1.dp.toPx()))

            fun dotOn(radius: Float, angleDeg: Float, color: Color) {
                val rad = Math.toRadians(angleDeg.toDouble())
                val x = center.x + radius * cos(rad).toFloat()
                val y = center.y + radius * sin(rad).toFloat()
                drawCircle(color = color, radius = 5.dp.toPx(), center = Offset(x, y))
            }

            // 3 points sur l'anneau extérieur, espacés de 120°, tournant avec angleOuter
            dotOn(outerRadius, angleOuter, Gold)
            dotOn(outerRadius, angleOuter + 120f, Teal)
            dotOn(outerRadius, angleOuter + 240f, Gold)

            // 2 points sur l'anneau intérieur, tournant en sens inverse
            dotOn(innerRadius, angleInner, Teal)
            dotOn(innerRadius, angleInner + 180f, Gold)
        }

        ShelterIcon()
    }
}

/**
 * Icône centrale : toit stylisé (silhouette d'abri), en accent or.
 * Dessinée en Canvas plutôt qu'en ImageVector pour rester légère et sans dépendance.
 */
@Composable
private fun ShelterIcon() {
    Canvas(modifier = Modifier.size(46.dp)) {
        val w = size.width
        val h = size.height
        val strokeWidth = 1.8.dp.toPx()

        val roofPath = Path().apply {
            moveTo(w * 0.08f, h * 0.52f)
            lineTo(w * 0.5f, h * 0.08f)
            lineTo(w * 0.92f, h * 0.52f)
        }
        drawPath(roofPath, color = Gold, style = Stroke(width = strokeWidth, cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))

        // Corps de l'abri
        drawLine(Gold, Offset(w * 0.22f, h * 0.5f), Offset(w * 0.22f, h * 0.92f), strokeWidth = strokeWidth, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        drawLine(Gold, Offset(w * 0.78f, h * 0.5f), Offset(w * 0.78f, h * 0.92f), strokeWidth = strokeWidth, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        drawLine(Gold, Offset(w * 0.22f, h * 0.92f), Offset(w * 0.78f, h * 0.92f), strokeWidth = strokeWidth, cap = androidx.compose.ui.graphics.StrokeCap.Round)

        // Petit point teal au centre = le contact protégé à l'intérieur
        drawCircle(color = Teal, radius = 3.5.dp.toPx(), center = Offset(w * 0.5f, h * 0.72f))
    }
}
