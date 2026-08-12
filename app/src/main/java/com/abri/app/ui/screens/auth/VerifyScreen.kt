package com.abri.app.ui.screens.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abri.app.ui.components.AbriBackButton
import com.abri.app.ui.components.AbriOtpInput
import com.abri.app.ui.components.AbriPrimaryButton
import com.abri.app.ui.theme.Gold
import com.abri.app.ui.theme.SpaceGrotesk
import com.abri.app.ui.theme.TextFaint
import com.abri.app.ui.theme.TextMuted
import com.abri.app.ui.theme.TextPrimary
import kotlinx.coroutines.delay

private const val RESEND_COOLDOWN_SECONDS = 60

/**
 * TODO : brancher sur AuthRepository.verifyEmail(email, code) -> stockage du token dans DataStore.
 * TODO : brancher onResend sur AuthRepository.register(email) une fois le backend prêt —
 * pour l'instant le bouton relance juste le décompte, sans réel renvoi d'email.
 */
@Composable
fun VerifyScreen(email: String, onBack: () -> Unit = {}, onVerified: () -> Unit) {
    var code by remember { mutableStateOf("") }
    var remainingSeconds by remember { mutableStateOf(RESEND_COOLDOWN_SECONDS) }
    var resendTrigger by remember { mutableStateOf(0) }

    LaunchedEffect(resendTrigger) {
        remainingSeconds = RESEND_COOLDOWN_SECONDS
        while (remainingSeconds > 0) {
            delay(1000)
            remainingSeconds--
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 30.dp, vertical = 20.dp)) {
        AbriBackButton(onClick = onBack)

        Spacer(Modifier.height(28.dp))

        Text(
            "Vérifie ton email",
            color = TextPrimary,
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.SemiBold,
            fontSize = 24.sp
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Un code à 6 chiffres a été envoyé à $email",
            color = TextMuted,
            fontSize = 13.5.sp,
            lineHeight = 19.sp
        )

        Spacer(Modifier.height(28.dp))

        AbriOtpInput(code = code, onCodeChange = { code = it })

        Spacer(Modifier.weight(1f))

        AbriPrimaryButton(
            text = "Vérifier",
            onClick = onVerified // TODO : n'appeler qu'après succès de l'appel API
        )

        Spacer(Modifier.height(18.dp))
        ResendRow(
            remainingSeconds = remainingSeconds,
            onResend = {
                // TODO : appeler AuthRepository.register(email) ici pour un vrai renvoi
                resendTrigger++
            }
        )
    }
}

@Composable
private fun ResendRow(remainingSeconds: Int, onResend: () -> Unit) {
    if (remainingSeconds > 0) {
        val minutes = remainingSeconds / 60
        val seconds = remainingSeconds % 60
        Text(
            "Pas reçu de code ? Renvoyer dans %d:%02d".format(minutes, seconds),
            color = TextFaint,
            fontSize = 12.5.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    } else {
        Text(
            "Renvoyer le code",
            color = Gold,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.5.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onResend
                )
        )
    }
}
