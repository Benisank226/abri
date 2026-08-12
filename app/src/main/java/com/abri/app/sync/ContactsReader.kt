package com.abri.app.sync

import android.content.Context
import android.provider.ContactsContract

data class RawPhone(val number: String, val type: String)
data class RawEmail(val email: String, val type: String)
data class RawContact(
    val localContactId: Long,
    val displayName: String,
    val phones: List<RawPhone>,
    val emails: List<RawEmail>
)

/**
 * Lit le répertoire Android en UNE SEULE requête large sur ContactsContract.Data
 * (plutôt qu'une requête par contact), pour rester performant même avec plusieurs
 * centaines de contacts — décision validée le 12/08.
 *
 * L'appelant est responsable de vérifier READ_CONTACTS avant d'appeler readAll().
 */
class ContactsReader(private val context: Context) {

    fun readAll(): List<RawContact> {
        val namesByContact = mutableMapOf<Long, String>()
        val phonesByContact = mutableMapOf<Long, MutableList<RawPhone>>()
        val emailsByContact = mutableMapOf<Long, MutableList<RawEmail>>()

        val projection = arrayOf(
            ContactsContract.Data.CONTACT_ID,
            ContactsContract.Data.DISPLAY_NAME_PRIMARY,
            ContactsContract.Data.MIMETYPE,
            ContactsContract.CommonDataKinds.Phone.NUMBER,
            ContactsContract.CommonDataKinds.Phone.TYPE,
            ContactsContract.CommonDataKinds.Email.ADDRESS,
            ContactsContract.CommonDataKinds.Email.TYPE
        )

        context.contentResolver.query(
            ContactsContract.Data.CONTENT_URI,
            projection,
            "${ContactsContract.Data.MIMETYPE} IN (?, ?)",
            arrayOf(
                ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE,
                ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE
            ),
            null
        )?.use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow(ContactsContract.Data.CONTACT_ID)
            val nameIdx = cursor.getColumnIndexOrThrow(ContactsContract.Data.DISPLAY_NAME_PRIMARY)
            val mimeIdx = cursor.getColumnIndexOrThrow(ContactsContract.Data.MIMETYPE)
            val phoneNumIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
            val phoneTypeIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.TYPE)
            val emailAddrIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Email.ADDRESS)
            val emailTypeIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Email.TYPE)

            while (cursor.moveToNext()) {
                val contactId = cursor.getLong(idIdx)
                val name = cursor.getString(nameIdx) ?: "Sans nom"
                namesByContact[contactId] = name

                when (cursor.getString(mimeIdx)) {
                    ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE -> {
                        val number = cursor.getString(phoneNumIdx)
                        if (number != null) {
                            val type = phoneTypeLabel(cursor.getInt(phoneTypeIdx))
                            phonesByContact.getOrPut(contactId) { mutableListOf() }.add(RawPhone(number, type))
                        }
                    }
                    ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE -> {
                        val address = cursor.getString(emailAddrIdx)
                        if (address != null) {
                            val type = emailTypeLabel(cursor.getInt(emailTypeIdx))
                            emailsByContact.getOrPut(contactId) { mutableListOf() }.add(RawEmail(address, type))
                        }
                    }
                }
            }
        }

        return namesByContact.map { (id, name) ->
            RawContact(
                localContactId = id,
                displayName = name,
                phones = phonesByContact[id].orEmpty(),
                emails = emailsByContact[id].orEmpty()
            )
        }
    }

    private fun phoneTypeLabel(type: Int) = when (type) {
        ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE -> "mobile"
        ContactsContract.CommonDataKinds.Phone.TYPE_WORK -> "travail"
        ContactsContract.CommonDataKinds.Phone.TYPE_HOME -> "maison"
        else -> "autre"
    }

    private fun emailTypeLabel(type: Int) = when (type) {
        ContactsContract.CommonDataKinds.Email.TYPE_WORK -> "travail"
        ContactsContract.CommonDataKinds.Email.TYPE_HOME -> "maison"
        else -> "autre"
    }
}
