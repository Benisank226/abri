package com.abri.app.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abri.app.data.local.AbriDatabase
import com.abri.app.ui.components.AbriBottomNav
import com.abri.app.ui.components.AbriContactRow
import com.abri.app.ui.components.AbriTab
import com.abri.app.ui.components.PermissionRequiredNotice
import com.abri.app.ui.components.SyncCard
import com.abri.app.ui.state.ContactsPermissionState
import com.abri.app.ui.theme.*

@Composable
fun DashboardScreen(
    onOpenSettings: () -> Unit,
    onOpenContacts: () -> Unit = {}, // TODO : pas d'écran dédié pour l'instant
    onRequestContactsPermission: () -> Unit = {}
) {
    val context = LocalContext.current
    val dao = remember { AbriDatabase.getInstance(context).contactDao() }

    // Lecture réelle depuis Room — remplie par SyncWorker/ContactsReader dès que la permission est accordée.
    val contacts by dao.observeAllWithPrimaryPhone().collectAsState(initial = emptyList())
    val totalCount by dao.observeTotalCount().collectAsState(initial = 0)

    Column(modifier = Modifier.fillMaxSize()) {

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 26.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("BONJOUR", color = TextFaint, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp, letterSpacing = 0.8.sp)
                Spacer(Modifier.height(3.dp))
                // TODO : remplacer par l'email réel une fois AuthRepository/DataStore branchés
                Text("bienvenu@email.com", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 14.sp)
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
            SyncCard(
                syncedCount = totalCount,
                // TODO : "lecture locale" pour l'instant, honnête tant qu'il n'y a pas de vrai backend —
                // deviendra "dernière sync il y a X" une fois l'upload réel (phase 2) branché.
                lastSyncLabel = "lecture locale effectuée"
            )

            Spacer(Modifier.height(22.dp))
            Text(
                "TES CONTACTS",
                color = TextFaint,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.5.sp,
                letterSpacing = 0.8.sp
            )
            Spacer(Modifier.height(6.dp))

            if (!ContactsPermissionState.granted) {
                PermissionRequiredNotice(onRequestPermission = onRequestContactsPermission)
            } else if (contacts.isEmpty()) {
                Text(
                    "Aucun contact détecté pour l'instant. Si tu viens d'accorder la permission, la lecture peut prendre quelques secondes.",
                    color = TextMuted,
                    fontFamily = Inter,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                contacts.forEach { contact ->
                    AbriContactRow(
                        displayName = contact.displayName,
                        phone = contact.phone ?: "Aucun numéro"
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
        }

        AbriBottomNav(
            active = AbriTab.HOME,
            onHome = { /* déjà sur l'accueil */ },
            onContacts = onOpenContacts,
            onSettings = onOpenSettings
        )
    }
}
