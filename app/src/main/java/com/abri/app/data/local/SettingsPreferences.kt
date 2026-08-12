package com.abri.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "abri_settings")

private object PrefKeys {
    val AUTO_SYNC = booleanPreferencesKey("auto_sync")
    val WIFI_ONLY = booleanPreferencesKey("wifi_only")
}

/**
 * Petit repository de préférences, séparé du reste (pas encore de vraie couche repository générale —
 * voir TODO dans le prompt projet original). À fusionner avec un futur SettingsRepository plus complet
 * si d'autres préférences s'ajoutent.
 */
class SettingsPreferences(private val context: Context) {

    val autoSync: Flow<Boolean> = context.settingsDataStore.data.map { it[PrefKeys.AUTO_SYNC] ?: true }
    val wifiOnly: Flow<Boolean> = context.settingsDataStore.data.map { it[PrefKeys.WIFI_ONLY] ?: false }

    suspend fun setAutoSync(enabled: Boolean) {
        context.settingsDataStore.edit { it[PrefKeys.AUTO_SYNC] = enabled }
        // TODO : une fois l'upload réel (phase 2 de SyncWorker) en place, désactiver/réactiver
        // la sync périodique WorkManager en fonction de cette valeur plutôt que de juste la stocker.
    }

    suspend fun setWifiOnly(enabled: Boolean) {
        context.settingsDataStore.edit { it[PrefKeys.WIFI_ONLY] = enabled }
        // TODO : appliquer via Constraints(requiredNetworkType = UNMETERED) sur le PeriodicWorkRequest
        // de schedulePeriodicSync() une fois qu'il y a un vrai trafic réseau à contraindre (phase 2/3).
    }
}
