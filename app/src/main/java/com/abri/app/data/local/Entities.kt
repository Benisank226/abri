package com.abri.app.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Reflet local d'un contact du répertoire Android.
 * localContactId = l'ID retourné par ContentResolver sur CET appareil (peut changer après une fusion).
 * serverContactId = l'ID côté backend, null tant que le contact n'a pas encore été synchronisé une première fois.
 */
@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val localContactId: Long,
    val serverContactId: String?,
    val displayName: String,
    val contentHash: String,   // hash des champs (nom+numéros+emails) pour détecter les changements sans tout comparer
    val lastModifiedAt: Long,
    val lastSyncedAt: Long?,
    val pendingSync: Boolean = true // true tant que la dernière modif locale n'a pas été envoyée au serveur
)

@Entity(
    tableName = "contact_phones",
    foreignKeys = [ForeignKey(
        entity = ContactEntity::class,
        parentColumns = ["id"],
        childColumns = ["contactId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("contactId")]
)
data class ContactPhoneEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contactId: Long,
    val rawNumber: String,
    val normalizedNumber: String, // format +226XXXXXXXX — clé utilisée pour la détection de doublons à la fusion
    val type: String              // mobile / travail / maison / autre
)

@Entity(
    tableName = "contact_emails",
    foreignKeys = [ForeignKey(
        entity = ContactEntity::class,
        parentColumns = ["id"],
        childColumns = ["contactId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("contactId")]
)
data class ContactEmailEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contactId: Long,
    val email: String,
    val type: String
)

/**
 * État global de synchronisation (une seule ligne en pratique).
 * Sert à afficher le tableau de bord (nombre de contacts, dernière sync) sans recalculer à chaque fois.
 */
@Entity(tableName = "sync_state")
data class SyncStateEntity(
    @PrimaryKey val id: Int = 1,
    val lastSyncAt: Long?,
    val lastSyncSuccess: Boolean = true,
    val syncedContactsCount: Int = 0
)
