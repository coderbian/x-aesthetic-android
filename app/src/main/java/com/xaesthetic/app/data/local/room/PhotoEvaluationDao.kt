package com.xaesthetic.app.data.local.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PhotoEvaluationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(evaluation: PhotoEvaluationEntity)

    @Query("SELECT * FROM photo_evaluations WHERE photoId = :photoId LIMIT 1")
    suspend fun getByPhotoId(photoId: String): PhotoEvaluationEntity?

    @Query("DELETE FROM photo_evaluations WHERE photoId = :photoId")
    suspend fun deleteByPhotoId(photoId: String)
}
