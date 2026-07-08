package com.xaesthetic.app.data.local.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface CaptureMetadataDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(metadata: CaptureMetadataEntity)

    @Query("DELETE FROM capture_metadata WHERE photoId = :photoId")
    suspend fun deleteByPhotoId(photoId: String)
}
