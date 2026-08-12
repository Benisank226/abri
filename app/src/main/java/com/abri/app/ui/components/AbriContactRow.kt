package com.abri.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abri.app.ui.theme.Inter
import com.abri.app.ui.theme.PlexMono
import com.abri.app.ui.theme.SpaceGrotesk
import com.abri.app.ui.theme.SurfaceStrong
import com.abri.app.ui.theme.Teal
import com.abri.app.ui.theme.TextFaint
import com.abri.app.ui.theme.TextMuted
import com.abri.app.ui.theme.TextPrimary

/**
 * Reprend .contact-row / .c-avatar de la maquette.
 * TODO : remplacer displayName/phone par les vraies données une fois ContactDao branché.
 */
@Composable
fun AbriContactRow(displayName: String, phone: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(40.dp).background(SurfaceStrong, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(initialsOf(displayName), color = TextMuted, fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
        }
        Spacer(Modifier.width(13.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(displayName, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Text(phone, color = TextFaint, fontFamily = PlexMono, fontSize = 12.sp)
        }
        CheckMark()
    }
}

private fun initialsOf(name: String): String =
    name.trim().split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }

@Composable
private fun CheckMark() {
    Canvas(modifier = Modifier.size(17.dp)) {
        val path = Path().apply {
            moveTo(size.width * 0.05f, size.height * 0.55f)
            lineTo(size.width * 0.4f, size.height * 0.9f)
            lineTo(size.width * 0.95f, size.height * 0.15f)
        }
        drawPath(
            path,
            color = Teal,
            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}
