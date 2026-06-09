package com.example.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ModelDao {
    @Query("SELECT * FROM models ORDER BY created_at ASC")
    fun getAllModels(): Flow<List<ModelEntity>>

    @Query("SELECT * FROM models WHERE category = :category ORDER BY created_at ASC")
    fun getModelsByCategory(category: String): Flow<List<ModelEntity>>

    @Query("SELECT * FROM models WHERE id = :id LIMIT 1")
    suspend fun getModelById(id: String): ModelEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertModel(model: ModelEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertModels(models: List<ModelEntity>)

    @Update
    suspend fun updateModel(model: ModelEntity)

    @Query("UPDATE models SET download_progress = :progress, download_status = :status WHERE id = :id")
    suspend fun updateDownloadStatus(id: String, progress: Float, status: String)

    @Query("UPDATE models SET is_downloaded = :isDownloaded, local_path = :localPath, download_status = :status, download_progress = :progress WHERE id = :id")
    suspend fun updateDownloadComplete(id: String, isDownloaded: Boolean, localPath: String?, status: String, progress: Float)

    @Query("UPDATE models SET last_used_at = :timestamp WHERE id = :id")
    suspend fun updateLastUsed(id: String, timestamp: Long)

    @Query("UPDATE models SET is_downloaded = 0, local_path = null, download_status = 'idle', download_progress = 0.0 WHERE id = :id")
    suspend fun deleteModelWeights(id: String)

    @Query("UPDATE models SET is_downloaded = 0, local_path = null, download_status = 'idle', download_progress = 0.0")
    suspend fun deleteAllModelWeights()
}

@Dao
interface ConversationDao {
    @Query("SELECT * FROM conversations WHERE model_id = :modelId ORDER BY timestamp ASC")
    fun getConversationsByModel(modelId: String): Flow<List<ConversationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversation(conversation: ConversationEntity)

    @Query("DELETE FROM conversations WHERE model_id = :modelId")
    suspend fun clearConversationsForModel(modelId: String)
}
