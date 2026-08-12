package com.abri.app.ui.screens.contacts

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abri.app.data.local.AbriDatabase
import com.abri.app.ui.components.AbriBottomNav
import com.abri.app.ui.components.AbriContactRow
import com.abri.app.ui.components.AbriSearchField
import com.abri.app.ui.components.AbriTab
import com.abri.app.ui.components.PermissionRequiredNotice
import com.abri.app.ui.state.ContactsPermissionState
import com.abri.app.ui.theme.*

@Composable
fun ContactsScreen(
    onOpenHome: () -> Unit,
    onOpenSettings: () -> Unit,
    onRequestContactsPermission: () -> Unit = {}
) {
    val context = LocalContext.current
    val dao = remember { AbriDatabase.getInstance(context).contactDao() }
    val allContacts by dao.observeAllWithPrimaryPhone().collectAsState(initial = emptyList())

    var query by remember { mutableStateOf("") }
    val filtered = remember(allContacts, query) {
        if (query.isBlank()) allContacts
        else allContacts.filter {
            it.displayName.contains(query, ignoreCase = true) ||
                (it.phone?.contains(query, ignoreCase = true) == true)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {

        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 26.dp, vertical = 16.dp)) {
            Text("CONTACTS", color = TextFaint, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp, letterSpacing = 0.8.sp)
            Spacer(Modifier.height(3.dp))
            Text(
                "${allContacts.size} contact${if (allContacts.size > 1) "s" else ""}",
                color = TextPrimary,
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp
            )
            Spacer(Modifier.height(14.dp))
            AbriSearchField(query = query, onQueryChange = { query = it })
        }

        if (!ContactsPermissionState.granted) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 26.dp)) {
                PermissionRequiredNotice(onRequestPermission = onRequestContactsPermission)
            }
        } else if (filtered.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 26.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text(
                    if (allContacts.isEmpty())
                        "Aucun contact détecté pour l'instant."
                    else
                        "Aucun résultat pour \"$query\".",
                    color = TextMuted,
                    fontFamily = Inter,
                    fontSize = 13.5.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 26.dp, vertical = 4.dp)
            ) {
                items(filtered, key = { it.id }) { contact ->
                    AbriContactRow(displayName = contact.displayName, phone = contact.phone ?: "Aucun numéro")
                }
            }
        }

        AbriBottomNav(
            active = AbriTab.CONTACTS,
            onHome = onOpenHome,
            onContacts = { /* déjà sur Contacts */ },
            onSettings = onOpenSettings
        )
    }
}
