package com.abri.app.ui.components

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abri.app.ui.theme.TextMuted

/**
 * Affiché à la place de la liste de contacts quand la permission READ_CONTACTS n'est pas accordée.
 *
 * Le bouton s'adapte au cas :
 * - Permission jamais demandée / refusée une fois : relance le popup système (onRequestPermission).
 * - Refusée définitivement ("ne plus demander" ou refus répété) : le popup système ne réapparaît plus,
 *   donc on redirige directement vers l'écran des paramètres de l'app.
 */
@Composable
fun PermissionRequiredNotice(
    onRequestPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val permanentlyDenied = activity != null &&
        !activity.shouldShowRequestPermissionRationale(android.Manifest.permission.READ_CONTACTS)

    Column(modifier = modifier.fillMaxWidth().padding(vertical = 24.dp)) {
        Text(
            "Accès aux contacts requis",
            color = com.abri.app.ui.theme.TextPrimary,
            fontFamily = com.abri.app.ui.theme.SpaceGrotesk,
            fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
            fontSize = 16.sp
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Abri a besoin d'accéder à ton répertoire pour pouvoir le sauvegarder et le restaurer plus tard.",
            color = TextMuted,
            fontFamily = com.abri.app.ui.theme.Inter,
            fontSize = 13.5.sp,
            lineHeight = 19.sp
        )
        Spacer(Modifier.height(18.dp))
        AbriPrimaryButton(
            text = if (permanentlyDenied) "Ouvrir les paramètres" else "Autoriser l'accès",
            onClick = {
                if (permanentlyDenied) {
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", context.packageName, null)
                    }
                    context.startActivity(intent)
                } else {
                    onRequestPermission()
                }
            }
        )
    }
}
