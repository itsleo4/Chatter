package com.example.data.network

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.*

// ----------------------
// AUTH REQUESTS & RESPONSES
// ----------------------
data class SignUpRequest(
    val email: String,
    val password: String,
    val data: Map<String, Any>
)

data class SignInRequest(
    val email: String,
    val password: String
)

data class OtpRequest(
    val email: String,
    val create_user: Boolean = true
)

data class AuthResponse(
    val access_token: String?,
    val refresh_token: String?,
    val user: UserResponse?
)

data class UserResponse(
    val id: String,
    val email: String?,
    val user_metadata: Map<String, Any>?
)

interface SupabaseAuthApi {
    @POST("auth/v1/signup")
    suspend fun signUp(
        @Header("apikey") apiKey: String,
        @Body request: SignUpRequest
    ): Response<AuthResponse>

    @POST("auth/v1/token")
    suspend fun signInWithPassword(
        @Header("apikey") apiKey: String,
        @Query("grant_type") grantType: String = "password",
        @Body request: SignInRequest
    ): Response<AuthResponse>

    @POST("auth/v1/otp")
    suspend fun signInWithOtp(
        @Header("apikey") apiKey: String,
        @Body request: OtpRequest
    ): Response<Unit>

    @GET("auth/v1/user")
    suspend fun getCurrentUser(
        @Header("apikey") apiKey: String,
        @Header("Authorization") bearerToken: String
    ): Response<UserResponse>
}

// ----------------------
// DATABASE DTOS & RESPONSES
// ----------------------
data class ProfileDto(
    val id: String,
    val username: String,
    val display_name: String?,
    val bio: String?,
    val avatar_url: String?,
    val instagram: String?,
    val avatar_id: String? = "minimal",
    val avatar_config: String? = "{}"
)

data class UsernameDto(
    val username: String
)

data class MessageDto(
    val id: String? = null,
    val conversation_id: String,
    val sender_id: String,
    val sender_name: String? = null,
    val content: String,
    val created_at: String? = null
)

data class SupportConfigDto(
    val id: Int,
    val developer_upi: String,
    val developer_paypal: String,
    val is_premium_enabled: Boolean
)

interface SupabaseDbApi {
    // Profiles
    @GET("rest/v1/profiles")
    suspend fun getProfiles(
        @Header("apikey") apiKey: String,
        @Header("Authorization") token: String,
        @Query("select") select: String = "*"
    ): Response<List<ProfileDto>>

    @GET("rest/v1/profiles")
    suspend fun getProfileById(
        @Header("apikey") apiKey: String,
        @Header("Authorization") token: String,
        @Query("id") idFilter: String,
        @Query("select") select: String = "*"
    ): Response<List<ProfileDto>>

    @GET("rest/v1/profiles")
    suspend fun checkUsername(
        @Header("apikey") apiKey: String,
        @Query("username") usernameFilter: String,
        @Query("select") select: String = "username"
    ): Response<List<UsernameDto>>

    @POST("rest/v1/profiles")
    suspend fun upsertProfile(
        @Header("apikey") apiKey: String,
        @Header("Authorization") token: String,
        @Header("Prefer") prefer: String = "return=representation",
        @Body profile: ProfileDto
    ): Response<List<ProfileDto>>

    @PATCH("rest/v1/profiles")
    suspend fun updateProfile(
        @Header("apikey") apiKey: String,
        @Header("Authorization") token: String,
        @Query("id") idFilter: String,
        @Body profile: Map<String, String>
    ): Response<Unit>

    @GET("rest/v1/profiles")
    suspend fun searchProfiles(
        @Header("apikey") apiKey: String,
        @Header("Authorization") token: String,
        @Query("or") orFilter: String,
        @Query("select") select: String = "*"
    ): Response<List<ProfileDto>>

    // Messages
    @GET("rest/v1/messages")
    suspend fun getMessages(
        @Header("apikey") apiKey: String,
        @Header("Authorization") token: String,
        @Query("conversation_id") conversationIdFilter: String,
        @Query("order") order: String = "created_at.asc"
    ): Response<List<MessageDto>>

    @POST("rest/v1/messages")
    suspend fun sendMessage(
        @Header("apikey") apiKey: String,
        @Header("Authorization") token: String,
        @Header("Prefer") prefer: String = "return=representation",
        @Body message: MessageDto
    ): Response<List<MessageDto>>

    // Support config
    @GET("rest/v1/support_config")
    suspend fun getSupportConfig(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String = "eq.1"
    ): Response<List<SupportConfigDto>>
}

// ----------------------
// CLIENT BUILDER
// ----------------------
object SupabaseClient {
    private val moshi = com.squareup.moshi.Moshi.Builder()
        .addLast(com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory())
        .build()

    fun getAuthApi(baseUrl: String): SupabaseAuthApi {
        val sanitizedUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        return Retrofit.Builder()
            .baseUrl(sanitizedUrl)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(SupabaseAuthApi::class.java)
    }

    fun getDbApi(baseUrl: String): SupabaseDbApi {
        val sanitizedUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        return Retrofit.Builder()
            .baseUrl(sanitizedUrl)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(SupabaseDbApi::class.java)
    }
}
