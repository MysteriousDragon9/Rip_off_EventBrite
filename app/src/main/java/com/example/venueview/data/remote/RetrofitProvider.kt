package com.example.venueview.data.remote

import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import okhttp3.MediaType.Companion.toMediaType
import java.util.concurrent.TimeUnit

private const val BASE_URL = "https://www.eventbriteapi.com/v3/"
private val JSON_MEDIA_TYPE = "application/json".toMediaType()

/** Interceptor to attach the Eventbrite token when provided. */
class AuthInterceptor(private val token: String) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .addHeader("Authorization", "Bearer $token")
            .build()
        return chain.proceed(request)
    }
}

/** Interceptor that adds common headers (User-Agent, Accept). */
class CommonHeadersInterceptor(private val userAgent: String = "VenueView/1.0") : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .addHeader("Accept", "application/json")
            .addHeader("User-Agent", userAgent)
            .build()
        return chain.proceed(request)
    }
}

/** Configure Kotlinx Serialization */
private val json = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
}

/**
 * Provide a Retrofit instance.
 *
 * @param token optional Eventbrite token; if null the Authorization header is not added.
 * @param isDebug when true enables HTTP body logging.
 */
fun provideRetrofit(token: String? = null, isDebug: Boolean = false): Retrofit {
    val logging = HttpLoggingInterceptor().apply {
        level = if (isDebug) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
    }

    val clientBuilder = OkHttpClient.Builder()
        .addInterceptor(CommonHeadersInterceptor())
        .addInterceptor(logging)
        .retryOnConnectionFailure(true)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)

    // Only add auth interceptor when a token is provided
    if (!token.isNullOrBlank()) {
        clientBuilder.addInterceptor(AuthInterceptor(token))
    }

    val client = clientBuilder.build()

    return Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(json.asConverterFactory(JSON_MEDIA_TYPE))
        .build()
}
