package com.abri.app.data.remote.dto

data class RegisterRequest(val email: String)
data class RegisterResponse(val message: String)

data class VerifyRequest(val email: String, val code: String)
data class VerifyResponse(val token: String, val userId: String)

data class ContactDto(
    val serverContactId: String?,   // null si jamais synchronisé encore
    val displayName: String,
    val phones: List<PhoneDto>,
    val emails: List<EmailDto>,
    val lastModifiedAt: Long
)

data class PhoneDto(val number: String, val normalizedNumber: String, val type: String)
data class EmailDto(val email: String, val type: String)

data class SyncUploadRequest(val deviceId: String, val contacts: List<ContactDto>)
data class SyncUploadResponse(val syncedCount: Int, val serverIds: Map<String, String>) // clé = id local temporaire

data class ContactsDownloadResponse(val contacts: List<ContactDto>)
