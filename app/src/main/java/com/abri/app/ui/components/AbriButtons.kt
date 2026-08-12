package com.abri.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abri.app.ui.theme.BorderColor
import com.abri.app.ui.theme.Gold
import com.abri.app.ui.theme.Inter
import com.abri.app.ui.theme.TextMuted

/**
 * Bouton principal — fond or plein, texte sombre. Reprend .btn-primary de la maquette.
 */
@Composable
fun AbriPrimaryButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(52.dp),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = androidx.compose.ui.graphics.Color(0xFF1A140A)),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(text, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp)
    }
}

/**
 * Bouton secondaire — transparent, bordure discrète. Reprend .btn-ghost de la maquette.
 */
@Composable
fun AbriGhostButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(52.dp),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, BorderColor),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextMuted),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(text, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 14.5.sp)
    }
}
