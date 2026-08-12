package com.abri.app.ui.screens.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abri.app.ui.components.AbriGhostButton
import com.abri.app.ui.components.AbriPrimaryButton
import com.abri.app.ui.components.OrbitAnimation
import com.abri.app.ui.theme.Gold
import com.abri.app.ui.theme.SpaceGrotesk
import com.abri.app.ui.theme.TextMuted
import com.abri.app.ui.theme.TextPrimary

@Composable
fun OnboardingScreen(
    onStart: () -> Unit,
    onAlreadyHaveAccount: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        OrbitAnimation()

        Spacer(Modifier.height(44.dp))

        Text(
            text = "Abri",
            color = Gold,
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Tes contacts, à l'abri — quel que soit le téléphone.",
            color = TextMuted,
            fontSize = 14.5.sp,
            lineHeight = 21.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 270.dp)
        )

        Spacer(Modifier.height(44.dp))

        AbriPrimaryButton(text = "Commencer", onClick = onStart)
        Spacer(Modifier.height(10.dp))
        AbriGhostButton(text = "J'ai déjà un compte", onClick = onAlreadyHaveAccount)
    }
}
