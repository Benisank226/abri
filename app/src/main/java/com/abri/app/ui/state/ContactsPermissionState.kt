package com.abri.app.ui.state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Petit état global, mis à jour par MainActivity à chaque vérification/réponse de permission.
 * Volontairement simple (pas de ViewModel/DI) pour rester cohérent avec l'état actuel du projet —
 * à migrer vers un vrai ViewModel partagé si l'app grossit encore.
 */
object ContactsPermissionState {
    var granted by mutableStateOf(false)
}
