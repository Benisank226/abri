package com.abri.app.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * Projection légère (nom + premier numéro) utilisée uniquement pour l'affichage
 * du Tableau de bord — pas une vraie entité Room, juste un résultat de requête.
 */
data class ContactWithPrimaryPhone(
    val id: Long,
    val displayName: String,
    val phone: String?
)

@Dao
interface ContactDao {

    @Query("SELECT * FROM contacts ORDER BY displayName ASC")
    fun observeAll(): Flow<List<ContactEntity>>

    @Query("SELECT * FROM contacts WHERE pendingSync = 1")
    suspend fun getPendingSync(): List<ContactEntity>

    @Query("SELECT COUNT(*) FROM contacts WHERE serverContactId IS NOT NULL")
    fun observeSyncedCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(contact: ContactEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPhones(phones: List<ContactPhoneEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEmails(emails: List<ContactEmailEntity>)

    @Query("SELECT * FROM contacts WHERE localContactId = :localId LIMIT 1")
    suspend fun findByLocalContactId(localId: Long): ContactEntity?

    @Query("DELETE FROM contact_phones WHERE contactId = :contactId")
    suspend fun deletePhonesFor(contactId: Long)

    @Query("DELETE FROM contact_emails WHERE contactId = :contactId")
    suspend fun deleteEmailsFor(contactId: Long)

    @Query("SELECT COUNT(*) FROM contacts")
    fun observeTotalCount(): Flow<Int>

    // Projection légère pour l'affichage du Tableau de bord : nom + premier numéro seulement,
    // sans avoir à faire une requête séparée par contact.
    @Query("""
        SELECT contacts.id AS id, contacts.displayName AS displayName,
        (SELECT normalizedNumber FROM contact_phones WHERE contact_phones.contactId = contacts.id LIMIT 1) AS phone
        FROM contacts
        ORDER BY displayName ASC
    """)
    fun observeAllWithPrimaryPhone(): Flow<List<ContactWithPrimaryPhone>>

    @Query("SELECT * FROM contact_phones WHERE contactId = :contactId")
    suspend fun getPhonesFor(contactId: Long): List<ContactPhoneEntity>

    // Utilisé par la logique de fusion : retrouver un contact local via un numéro normalisé
    @Query("""
        SELECT contacts.* FROM contacts
        INNER JOIN contact_phones ON contact_phones.contactId = contacts.id
        WHERE contact_phones.normalizedNumber = :normalizedNumber
        LIMIT 1
    """)
    suspend fun findByNormalizedPhone(normalizedNumber: String): ContactEntity?

    @Query("DELETE FROM contacts WHERE id = :id")
    suspend fun delete(id: Long)
}

@Dao
interface SyncStateDao {
    @Query("SELECT * FROM sync_state WHERE id = 1")
    fun observe(): Flow<SyncStateEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(state: SyncStateEntity)
}
