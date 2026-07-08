package com.xaesthetic.app.data.local.room

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "analysis_jobs",
    foreignKeys = [
        ForeignKey(
            entity = PhotoEntity::class,
            parentColumns = ["id"],
            childColumns = ["photoId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["photoId"], unique = true)],
)
data class AnalysisJobEntity(
    @PrimaryKey val id: String,
    val photoId: String,
    val status: String,
    val retryCount: Int,
    val createdAt: Long,
    val updatedAt: Long,
    val errorMessage: String? = null,
)
