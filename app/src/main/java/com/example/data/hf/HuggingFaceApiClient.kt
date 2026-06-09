package com.example.data.hf

import android.util.Log
import com.example.data.prefs.PrefsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException

class AuthInterceptor(private val prefs: PrefsRepository) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val requestBuilder = request.newBuilder()
        
        // Only attach auth token to huggingface.co requests
        if (request.url.host.contains("huggingface.co")) {
            val token = prefs.getHfToken()
            if (!token.isNullOrEmpty()) {
                requestBuilder.header("Authorization", "Bearer $token")
            }
        }
        return chain.proceed(requestBuilder.build())
    }
}

class HuggingFaceApiClient(
    private val prefs: PrefsRepository,
    private val client: OkHttpClient
) {
    suspend fun validateToken(token: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("https://huggingface.co/api/whoami")
                .header("Authorization", "Bearer $token")
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                when (response.code) {
                    200 -> {
                        val body = response.body?.string() ?: ""
                        Log.d("HuggingFaceApiClient", "Token valid: $body")
                        Result.success(body)
                    }
                    401 -> {
                        Result.failure(Exception("Unauthorized: Token is invalid, expired, or doesn't exist."))
                    }
                    else -> {
                        Result.failure(Exception("Error validating token: Server responded with status ${response.code}"))
                    }
                }
            }
        } catch (e: IOException) {
            Log.e("HuggingFaceApiClient", "Network failure validating token", e)
            Result.failure(Exception("Network error: Please check your internet connection."))
        }
    }

    suspend fun checkModelFileExists(repoId: String, filename: String): Result<Long> = withContext(Dispatchers.IO) {
        try {
            // Check availability of file in HuggingFace repo via HTTP HEAD
            val url = "https://huggingface.co/$repoId/resolve/main/$filename"
            val request = Request.Builder()
                .url(url)
                .head()
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val contentLength = response.header("Content-Length")?.toLongOrNull() ?: 0L
                    Log.d("HuggingFaceApiClient", "Model file exists. Size: $contentLength bytes")
                    Result.success(contentLength)
                } else {
                    Result.failure(Exception("Model file not found in repository (HTTP ${response.code})"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
