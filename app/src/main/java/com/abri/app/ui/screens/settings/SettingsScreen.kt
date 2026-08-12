package com.abri.app.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abri.app.data.local.SettingsPreferences
import com.abri.app.ui.components.AbriBottomNav
import com.abri.app.ui.components.AbriTab
import com.abri.app.ui.components.AbriToggle
import com.abri.app.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    onBackToHome: () -> Unit,
    onOpenContacts: () -> Unit = {}
) {
    val context = LocalContext.current
    val prefs = remember { SettingsPreferences(context) }
    val scope = rememberCoroutineScope()

    // Lues depuis DataStore (persistées) au lieu d'un simple remember{} qui se réinitialisait à chaque visite.
    val autoSync by prefs.autoSync.collectAsState(initial = true)
    val wifiOnly by prefs.wifiOnly.collectAsState(initial = false)

    Column(modifier = Modifier.fillMaxSize()) {

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 26.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("PARAMÈTRES", color = TextFaint, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp, letterSpacing = 0.8.sp)
                Spacer(Modifier.height(3.dp))
                Text("Gérer ton compte", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            }
            Box(
                modifier = Modifier.size(38.dp).background(SurfaceStrong, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("B", color = Gold, fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 26.dp)
        ) {
            SettingsSectionLabel("Synchronisation")
            SettingsCard {
                ToggleRow(
                    label = "Sync automatique",
                    sub = "En arrière-plan, sans intervention",
                    checked = autoSync,
                    onCheckedChange = { value -> scope.launch { prefs.setAutoSync(value) } }
                )
                Divider()
                ToggleRow(
                    label = "Sync uniquement en Wi-Fi",
                    sub = "Économise ta connexion data",
                    checked = wifiOnly,
                    onCheckedChange = { value -> scope.launch { prefs.setWifiOnly(value) } }
                )
            }

            Spacer(Modifier.height(22.dp))
            SettingsSectionLabel("Compte")
            SettingsCard {
                InfoRow(label = "bienvenu@email.com", sub = "Adresse vérifiée")
                Divider()
                InfoRow(label = "Appareils connectés", sub = "1 appareil actif")
            }

            Spacer(Modifier.height(22.dp))
            SettingsSectionLabel("Zone sensible")
            SettingsCard {
                InfoRow(label = "Se déconnecter", sub = null)
                Divider()
                InfoRow(label = "Supprimer mon compte et mes données", sub = null, danger = true)
            }

            Spacer(Modifier.height(20.dp))
        }

        AbriBottomNav(
            active = AbriTab.SETTINGS,
            onHome = onBackToHome,
            onContacts = onOpenContacts,
            onSettings = { /* déjà sur paramètres */ }
        )
    }
}

@Composable
private fun SettingsSectionLabel(text: String) {
    Text(
        text.uppercase(),
        color = TextFaint,
        fontFamily = Inter,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.5.sp,
        letterSpacing = 0.8.sp,
        modifier = Modifier.padding(bottom = 12.dp)
    )
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Surface, RoundedCornerShape(16.dp)),
        content = content
    )
}

@Composable
private fun ToggleRow(label: String, sub: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 17.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(label, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 13.5.sp)
            Spacer(Modifier.height(2.dp))
            Text(sub, color = TextFaint, fontFamily = Inter, fontSize = 11.5.sp)
        }
        AbriToggle(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun InfoRow(label: String, sub: String?, danger: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 17.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                label,
                color = if (danger) Danger else TextPrimary,
                fontFamily = Inter,
                fontWeight = FontWeight.Medium,
                fontSize = 13.5.sp
            )
            sub?.let {
                Spacer(Modifier.height(2.dp))
                Text(it, color = TextFaint, fontFamily = Inter, fontSize = 11.5.sp)
            }
        }
    }
}

@Composable
private fun Divider() {
    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(BorderColor.copy(alpha = 0.6f)))
}
