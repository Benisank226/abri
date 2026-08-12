package com.abri.app.sync

import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.ContactsContract
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/**
 * Écoute le ContentProvider des contacts. Dès qu'un changement est détecté,
 * déclenche une sync via WorkManager après un court délai de "debounce"
 * (évite de lancer une sync à chaque caractère tapé pendant l'édition d'un contact).
 *
 * Enregistré dans AbriApplication.onCreate(), voir TODO associé.
 */
class ContactsObserver(
    private val context: Context,
    handler: Handler = Handler(Looper.getMainLooper())
) : ContentObserver(handler) {

    override fun onChange(selfChange: Boolean) {
        super.onChange(selfChange)

        val request = OneTimeWorkRequestBuilder<SyncWorker>()
            .setInitialDelay(15, TimeUnit.SECONDS) // debounce
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "contact_change_sync",
            ExistingWorkPolicy.REPLACE, // un changement récent annule/remplace la sync précédente en attente
            request
        )
    }

    fun register() {
        context.contentResolver.registerContentObserver(
            ContactsContract.Contacts.CONTENT_URI,
            true,
            this
        )
    }

    fun unregister() {
        context.contentResolver.unregisterContentObserver(this)
    }
}
