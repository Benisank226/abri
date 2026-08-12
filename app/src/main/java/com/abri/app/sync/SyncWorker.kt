package com.abri.app.sync

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.abri.app.data.local.AbriDatabase
import com.abri.app.data.local.ContactEmailEntity
import com.abri.app.data.local.ContactEntity
import com.abri.app.data.local.ContactPhoneEntity
import java.security.MessageDigest

/**
 * Point d'entrée unique de la synchronisation, déclenché soit par ContactsObserver
 * (changement local détecté), soit par la sync périodique de sécurité, soit une fois
 * immédiatement après l'octroi de la permission (voir AbriApplication).
 *
 * Phase 1 (implémentée) : lecture du répertoire local -> stockage/mise à jour dans Room.
 * Phase 2 (TODO)        : uploadPending() -> envoi des contacts pendingSync=true vers /contacts/sync.
 * Phase 3 (TODO)        : downloadAndMerge() -> GET /contacts puis fusion silencieuse locale.
 */
class SyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val granted = ContextCompat.checkSelfPermission(
            applicationContext, Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED

        if (!granted) return Result.success() // rien à faire tant que la permission n'est pas accordée

        return try {
            readAndStoreLocalContacts()
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    private suspend fun readAndStoreLocalContacts() {
        val dao = AbriDatabase.getInstance(applicationContext).contactDao()
        val rawContacts = ContactsReader(applicationContext).readAll()

        for (raw in rawContacts) {
            val hash = computeHash(raw)
            val existing = dao.findByLocalContactId(raw.localContactId)

            // Rien n'a changé depuis la dernière lecture : on ne touche à rien (évite le travail inutile)
            if (existing != null && existing.contentHash == hash) continue

            val entity = ContactEntity(
                id = existing?.id ?: 0,
                localContactId = raw.localContactId,
                serverContactId = existing?.serverContactId, // conservé si déjà connu du serveur
                displayName = raw.displayName,
                contentHash = hash,
                lastModifiedAt = System.currentTimeMillis(),
                lastSyncedAt = existing?.lastSyncedAt,
                pendingSync = true // TODO : remis à false uniquement après upload réussi (phase 2)
            )

            val insertedId = dao.upsert(entity)
            val contactId = if (entity.id != 0L) entity.id else insertedId

            if (existing != null) {
                dao.deletePhonesFor(contactId)
                dao.deleteEmailsFor(contactId)
            }

            dao.upsertPhones(raw.phones.map {
                ContactPhoneEntity(
                    contactId = contactId,
                    rawNumber = it.number,
                    normalizedNumber = PhoneNormalizer.normalize(it.number),
                    type = it.type
                )
            })
            dao.upsertEmails(raw.emails.map {
                ContactEmailEntity(contactId = contactId, email = it.email, type = it.type)
            })
        }
    }

    /**
     * Empreinte du contenu d'un contact (nom + numéros + emails), utilisée pour détecter
     * si quelque chose a réellement changé sans comparer champ par champ à chaque fois.
     */
    private fun computeHash(raw: RawContact): String {
        val content = buildString {
            append(raw.displayName)
            raw.phones.sortedBy { it.number }.forEach { append(it.number) }
            raw.emails.sortedBy { it.email }.forEach { append(it.email) }
        }
        val digest = MessageDigest.getInstance("SHA-256").digest(content.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }
}
