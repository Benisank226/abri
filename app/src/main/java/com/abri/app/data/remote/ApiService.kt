package com.abri.app.data.remote

import com.abri.app.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("register")
    suspend fun register(@Body body: RegisterRequest): Response<RegisterResponse>

    @POST("verify-email")
    suspend fun verifyEmail(@Body body: VerifyRequest): Response<VerifyResponse>

    @POST("login")
    suspend fun login(@Body body: RegisterRequest): Response<RegisterResponse> // même flux : envoie un nouveau code

    @POST("contacts/sync")
    suspend fun syncContacts(
        @Header("Authorization") bearerToken: String,
        @Body body: SyncUploadRequest
    ): Response<SyncUploadResponse>

    @GET("contacts")
    suspend fun getContacts(
        @Header("Authorization") bearerToken: String
    ): Response<ContactsDownloadResponse>
}
