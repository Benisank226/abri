package com.abri.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.abri.app.navigation.AbriNavGraph
import com.abri.app.ui.state.ContactsPermissionState
import com.abri.app.ui.theme.AbriTheme
import com.abri.app.ui.theme.Bg

class MainActivity : ComponentActivity() {

    // TODO : à terme, ce lanceur doit être déclenché juste après l'écran de Vérification réussie
    // (pas au démarrage brut de l'Activity) — voir intégration prévue avec VerifyScreen.onVerified.
    private val requestContactsPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        ContactsPermissionState.granted = granted
        if (granted) {
            (application as AbriApplication).startContactsSyncIfPermitted()
        }
        // Si refusé : ContactsPermissionState.granted reste à false, et PermissionRequiredNotice
        // (affiché depuis Dashboard/Contacts) prend le relais pour expliquer et proposer un recours.
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ensureContactsPermission()

        setContent {
            AbriTheme {
                Surface(modifier = Modifier.fillMaxSize().background(Bg)) {
                    AbriNavGraph(
                        onRequestContactsPermission = { requestContactsPermission.launch(Manifest.permission.READ_CONTACTS) }
                    )
                }
            }
        }
    }

    private fun ensureContactsPermission() {
        val granted = ContextCompat.checkSelfPermission(
            this, Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED

        ContactsPermissionState.granted = granted

        if (granted) {
            (application as AbriApplication).startContactsSyncIfPermitted()
        } else {
            requestContactsPermission.launch(Manifest.permission.READ_CONTACTS)
        }
    }
}
