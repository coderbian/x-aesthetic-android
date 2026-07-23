package com.xaesthetic.app.data.local.room

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "photos")
data class PhotoEntity(
    @PrimaryKey val id: String,
    val filePath: String,
    val thumbnailPath: String? = null,
    val createdAt: Long,
    val favorite: Boolean = false,
    val targetStyle: String? = null,
    val source: String? = "camera",
    val isDeleted: Boolean = false,
    @ColumnInfo(defaultValue = "0")
    val isDownloaded: Boolean = false,
)
