package com.example

import android.app.Application
import android.content.Context
import com.example.data.db.LocalAIHubDatabase
import com.example.data.download.ModelDownloadManager
import com.example.data.hf.AuthInterceptor
import com.example.data.hf.HuggingFaceApiClient
import com.example.data.prefs.PrefsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import okhttp3.OkHttpClient

class AppContainer(val context: Context) {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    val database: LocalAIHubDatabase by lazy {
        LocalAIHubDatabase.getDatabase(context, scope)
    }

    val prefsRepository: PrefsRepository by lazy {
        PrefsRepository(context)
    }

    val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(prefsRepository))
            .build()
    }

    val hfApiClient: HuggingFaceApiClient by lazy {
        HuggingFaceApiClient(prefsRepository, okHttpClient)
    }

    val downloadManager: ModelDownloadManager by lazy {
        ModelDownloadManager(context, database.modelDao(), prefsRepository, okHttpClient)
    }
}

class LocalAIHubApp : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
