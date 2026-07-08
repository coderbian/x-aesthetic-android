package com.xaesthetic.app.data.local.room

import androidx.room.Embedded
import androidx.room.Relation

data class PhotoWithDetails(
    @Embedded val photo: PhotoEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "photoId",
    )
    val metadata: CaptureMetadataEntity?,
    @Relation(
        parentColumn = "id",
        entityColumn = "photoId",
    )
    val evaluations: List<PhotoEvaluationEntity>,
)
