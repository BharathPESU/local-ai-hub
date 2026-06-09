package com.example.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "models")
data class ModelEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "display_name") val displayName: String,
    @ColumnInfo(name = "hf_repo_id") val hfRepoId: String,
    @ColumnInfo(name = "hf_filename") val hfFilename: String,
    @ColumnInfo(name = "category") val category: String, // "text", "vision", "speech"
    @ColumnInfo(name = "format") val format: String, // "gguf", "onnx", "vosk"
    @ColumnInfo(name = "size_bytes") val sizeBytes: Long,
    @ColumnInfo(name = "param_count") val paramCount: String, // "360M", "0.5B", etc.
    @ColumnInfo(name = "local_path") val localPath: String? = null,
    @ColumnInfo(name = "is_downloaded") val isDownloaded: Boolean = false,
    @ColumnInfo(name = "checksum_sha256") val checksumSha256: String? = null,
    @ColumnInfo(name = "download_progress") val downloadProgress: Float = 0f,
    @ColumnInfo(name = "download_status") val downloadStatus: String = "idle", // "idle", "queued", "downloading", "paused", "completed", "failed"
    @ColumnInfo(name = "last_used_at") val lastUsedAt: Long? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)
