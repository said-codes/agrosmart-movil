package com.example.agrosmart.data.remote

import com.example.agrosmart.core.AppConstants
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface AgroSmartApiService {
    @POST("auth/register")
    suspend fun register(@Body req: AuthRegisterRequest): Response<AuthResponse>

    @POST("auth/login")
    suspend fun login(@Body req: AuthLoginRequest): Response<AuthResponse>

    @PUT("perfil")
    suspend fun updatePerfil(@Body req: PerfilDto): Response<PerfilDto>

    @DELETE("perfil")
    suspend fun deletePerfil(): Response<Unit>

    @GET("veredas")
    suspend fun getVeredas(): Response<List<VeredaDto>>

    @POST("sync/push")
    suspend fun syncPush(@Body req: SyncPushRequest): Response<SyncPushResponse>

    @GET("sync/pull")
    suspend fun syncPull(@Query("desde") desde: String?): Response<SyncPullResponse>

    @POST("dispositivos")
    suspend fun registerDevice(@Body req: DispositivoRequest): Response<Unit>

    @POST("raciones/calcular")
    suspend fun calcularRacion(@Body req: RacionCalculoRequest): Response<RacionCalculoResponse>
}

class SessionTokenStore {
    @Volatile
    var token: String? = null
}

object ApiClientFactory {
    val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    fun create(
        tokenStore: SessionTokenStore,
        baseUrl: String = AppConstants.DEFAULT_API_BASE_URL,
    ): AgroSmartApiService {
        val authInterceptor = Interceptor { chain ->
            val builder = chain.request().newBuilder()
                .addHeader("Accept", "application/json")
            val token = tokenStore.token
            if (!token.isNullOrBlank()) {
                builder.addHeader("Authorization", "Bearer $token")
            }
            chain.proceed(builder.build())
        }

        val logging = HttpLoggingInterceptor().apply {
            // Never log headers/bodies with personal data in production builds
            level = HttpLoggingInterceptor.Level.BASIC
        }

        val client = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AgroSmartApiService::class.java)
    }

    fun parseError(rawBody: String?): ApiErrorDto {
        if (rawBody.isNullOrBlank()) return ApiErrorDto()
        return try {
            moshi.adapter(ApiErrorDto::class.java).fromJson(rawBody) ?: ApiErrorDto()
        } catch (_: Exception) {
            ApiErrorDto(detalle = rawBody.take(160))
        }
    }
}
