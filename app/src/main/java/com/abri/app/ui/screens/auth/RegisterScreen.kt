package com.abri.app.ui.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abri.app.ui.components.AbriBackButton
import com.abri.app.ui.components.AbriPrimaryButton
import com.abri.app.ui.components.AbriTextField
import com.abri.app.ui.theme.SpaceGrotesk
import com.abri.app.ui.theme.TextFaint
import com.abri.app.ui.theme.TextMuted
import com.abri.app.ui.theme.TextPrimary

/**
 * TODO : brancher sur AuthRepository.register(email) une fois la couche repository créée.
 */
@Composable
fun RegisterScreen(onBack: () -> Unit = {}, onCodeSent: (email: String) -> Unit) {
    var email by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 30.dp, vertical = 20.dp)) {
        AbriBackButton(onClick = onBack)

        Spacer(Modifier.height(28.dp))

        Text(
            "Créer ton compte",
            color = TextPrimary,
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.SemiBold,
            fontSize = 24.sp
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Ton adresse email est la seule clé nécessaire pour retrouver tes contacts, sur n'importe quel téléphone.",
            color = TextMuted,
            fontSize = 13.5.sp,
            lineHeight = 19.sp
        )

        Spacer(Modifier.height(34.dp))

        AbriTextField(
            label = "Adresse email",
            value = email,
            onValueChange = { email = it },
            placeholder = "ex. bienvenu@email.com",
            keyboardType = KeyboardType.Email
        )

        Spacer(Modifier.weight(1f))

        AbriPrimaryButton(text = "Recevoir le code", onClick = { onCodeSent(email) })

        Spacer(Modifier.height(14.dp))
        Text(
            "En continuant, tu acceptes que tes contacts soient stockés de façon chiffrée.",
            color = TextFaint,
            fontSize = 12.sp,
            lineHeight = 17.sp
        )
    }
}
