package com.xaesthetic.app.data.local.room

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "capture_metadata",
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
data class CaptureMetadataEntity(
    @PrimaryKey val photoId: String,
    val mode: String,
    val ratio: String,
    val gridMode: String? = null,
    val timer: String? = null,
    val lensZoom: String? = null,
    val flashMode: String? = null,
    val iso: Int? = null,
    val shutterSpeedNs: Long? = null,
    val whiteBalance: Int? = null,
    val ev: Float? = null,
    val focusMode: String? = null,
    val focusDistance: Float? = null,
    val deviceModel: String? = null,
    val contextLabel: String? = null,
)
