package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [ModelEntity::class, ConversationEntity::class], version = 1, exportSchema = false)
abstract class LocalAIHubDatabase : RoomDatabase() {
    abstract fun modelDao(): ModelDao
    abstract fun conversationDao(): ConversationDao

    companion object {
        @Volatile
        private var INSTANCE: LocalAIHubDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): LocalAIHubDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LocalAIHubDatabase::class.java,
                    "local_ai_hub_db"
                )
                .addCallback(DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }

        // Return a pre-configured list of default HuggingFace models for our launch categories
        fun getPrepopulatedModels(): List<ModelEntity> {
            return listOf(
                ModelEntity(
                    id = "smollm2-360m-instruct-q4",
                    displayName = "SmolLM2-360M-Instruct",
                    hfRepoId = "HuggingFaceTB/SmolLM2-360M-Instruct",
                    hfFilename = "smollm2-360m-instruct-q4_k_m.gguf",
                    category = "text",
                    format = "gguf",
                    sizeBytes = 200 * 1024 * 1024,
                    paramCount = "360M",
                    checksumSha256 = "sha256-smollm2-360m",
                    createdAt = System.currentTimeMillis() - 7000
                ),
                ModelEntity(
                    id = "qwen2.5-0.5b-instruct-q4",
                    displayName = "Qwen2.5-0.5B-Instruct",
                    hfRepoId = "Qwen/Qwen2.5-0.5B-Instruct",
                    hfFilename = "qwen2.5-0.5b-instruct-q4_k_m.gguf",
                    category = "text",
                    format = "gguf",
                    sizeBytes = 350 * 1024 * 1024,
                    paramCount = "0.5B",
                    checksumSha256 = "sha256-qwen2.5-0.5b",
                    createdAt = System.currentTimeMillis() - 6000
                ),
                ModelEntity(
                    id = "gemma-3-1b-it-q4",
                    displayName = "Gemma-3-1B-it",
                    hfRepoId = "google/gemma-3-1b-it",
                    hfFilename = "gemma-3-1b-it-q4.gguf",
                    category = "text",
                    format = "gguf",
                    sizeBytes = 600 * 1024 * 1024,
                    paramCount = "1B",
                    checksumSha256 = "sha256-gemma-3-1b",
                    createdAt = System.currentTimeMillis() - 5000
                ),
                ModelEntity(
                    id = "moondream2-onnx",
                    displayName = "Moondream2 (ONNX)",
                    hfRepoId = "vikhyatk/moondream2",
                    hfFilename = "moondream2.onnx",
                    category = "vision",
                    format = "onnx",
                    sizeBytes = 450 * 1024 * 1024,
                    paramCount = "2B",
                    checksumSha256 = "sha256-moondream2",
                    createdAt = System.currentTimeMillis() - 4000
                ),
                ModelEntity(
                    id = "smolvlm-256m",
                    displayName = "SmolVLM-256M (ONNX)",
                    hfRepoId = "HuggingFaceTB/SmolVLM-256M-Instruct",
                    hfFilename = "smolvlm-256m.onnx",
                    category = "vision",
                    format = "onnx",
                    sizeBytes = 256 * 1024 * 1024,
                    paramCount = "256M",
                    checksumSha256 = "sha256-smolvlm-256m",
                    createdAt = System.currentTimeMillis() - 3000
                ),
                ModelEntity(
                    id = "whisper-tiny-onnx",
                    displayName = "Whisper-Tiny (ONNX)",
                    hfRepoId = "openai/whisper-tiny",
                    hfFilename = "whisper-tiny.onnx",
                    category = "speech",
                    format = "onnx",
                    sizeBytes = 75 * 1024 * 1024,
                    paramCount = "39M",
                    checksumSha256 = "sha256-whisper-tiny",
                    createdAt = System.currentTimeMillis() - 2000
                ),
                ModelEntity(
                    id = "whisper-base-onnx",
                    displayName = "Whisper-Base (ONNX)",
                    hfRepoId = "openai/whisper-base",
                    hfFilename = "whisper-base.onnx",
                    category = "speech",
                    format = "onnx",
                    sizeBytes = 145 * 1024 * 1024,
                    paramCount = "74M",
                    checksumSha256 = "sha256-whisper-base",
                    createdAt = System.currentTimeMillis() - 1000
                )
            )
        }
    }

    private class DatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    database.modelDao().insertModels(getPrepopulatedModels())
                }
            }
        }
    }
}
