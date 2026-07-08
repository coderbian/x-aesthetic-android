package com.xaesthetic.app.data.local.room

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "photo_evaluations",
    foreignKeys = [
        ForeignKey(
            entity = PhotoEntity::class,
            parentColumns = ["id"],
            childColumns = ["photoId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("photoId")],
)
data class PhotoEvaluationEntity(
    @PrimaryKey val id: String,
    val photoId: String,
    val overallScore: Float,
    val lightingScore: Float,
    val compositionScore: Float,
    val subjectScore: Float,
    val backgroundScore: Float,
    val shortComment: String,
    val detailedComment: String,
    val mainSuggestion: String? = null,
    val analysisStatus: String,
    val createdAt: Long,
    val provider: String? = null,
)
