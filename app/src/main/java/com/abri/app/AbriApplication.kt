package com.abri.app

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.abri.app.sync.ContactsObserver
import com.abri.app.sync.SyncWorker
import java.util.concurrent.TimeUnit

class AbriApplication : Application() {

    private var contactsObserver: ContactsObserver? = null

    override fun onCreate() {
        super.onCreate()

        // IMPORTANT : ne plus toucher READ_CONTACTS ici, sans savoir si la permission est accordée.
        // C'est exactement ce qui causait le crash au lancement (SecurityException dans registerContentObserver).
        // Application.onCreate() s'exécute AVANT toute Activity, donc AVANT toute demande de permission possible —
        // il ne doit jamais rien y avoir ici qui dépende d'une permission runtime.

        // TODO : une fois DataStore branché, vérifier ici la présence d'un token de session valide
        // avant d'appeler startContactsSyncIfPermitted() automatiquement au démarrage.
    }

    /**
     * À appeler explicitement depuis MainActivity une fois la permission READ_CONTACTS confirmée
     * accordée (juste après la demande runtime, ou à chaque démarrage si déjà accordée précédemment).
     */
    fun startContactsSyncIfPermitted() {
        val granted = ContextCompat.checkSelfPermission(
            this, Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED

        if (!granted) return // ne rien faire tant que l'utilisateur n'a pas accordé la permission

        if (contactsObserver == null) {
            contactsObserver = ContactsObserver(this).also { it.register() }
        }
        triggerImmediateRead()
        schedulePeriodicSync()
    }

    /**
     * Lance une première lecture du répertoire tout de suite après l'octroi de la permission,
     * plutôt que d'attendre le prochain cycle périodique (jusqu'à 6h) ou un changement détecté.
     */
    private fun triggerImmediateRead() {
        val request = OneTimeWorkRequestBuilder<SyncWorker>().build()
        WorkManager.getInstance(this).enqueueUniqueWork(
            "initial_contacts_read",
            ExistingWorkPolicy.KEEP, // ne relance pas si une lecture est déjà en cours
            request
        )
    }

    private fun schedulePeriodicSync() {
        // Sync de sécurité toutes les 6h, en complément du ContentObserver quasi temps réel
        val request = PeriodicWorkRequestBuilder<SyncWorker>(6, TimeUnit.HOURS).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "periodic_safety_sync",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}
