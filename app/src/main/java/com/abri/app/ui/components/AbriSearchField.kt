package com.abri.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abri.app.ui.theme.BorderColor
import com.abri.app.ui.theme.Gold
import com.abri.app.ui.theme.Inter
import com.abri.app.ui.theme.Surface
import com.abri.app.ui.theme.TextFaint
import com.abri.app.ui.theme.TextPrimary

@Composable
fun AbriSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Rechercher un contact"
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Surface, RoundedCornerShape(12.dp))
            .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Canvas(modifier = Modifier.size(16.dp)) {
            val strokeW = 1.6.dp.toPx()
            drawCircle(color = TextFaint, radius = size.width * 0.32f, style = Stroke(width = strokeW))
            drawLine(
                color = TextFaint,
                start = androidx.compose.ui.geometry.Offset(size.width * 0.72f, size.height * 0.72f),
                end = androidx.compose.ui.geometry.Offset(size.width * 0.98f, size.height * 0.98f),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
        }
        Row(modifier = Modifier.padding(start = 10.dp).fillMaxWidth()) {
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(fontFamily = Inter, fontSize = 14.sp, color = TextPrimary),
                cursorBrush = SolidColor(Gold),
                decorationBox = { inner ->
                    if (query.isEmpty()) {
                        Text(placeholder, color = TextFaint, fontFamily = Inter, fontSize = 14.sp)
                    }
                    inner()
                }
            )
        }
    }
}
