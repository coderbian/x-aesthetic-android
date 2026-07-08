package com.xaesthetic.app.data.local.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface AnalysisJobDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: AnalysisJobEntity)

    @Update
    suspend fun update(entity: AnalysisJobEntity)

    @Query("SELECT * FROM analysis_jobs WHERE photoId = :photoId LIMIT 1")
    suspend fun getByPhotoId(photoId: String): AnalysisJobEntity?

    @Query("SELECT * FROM analysis_jobs WHERE status = :status ORDER BY createdAt ASC")
    suspend fun getByStatus(status: String): List<AnalysisJobEntity>

    @Query("UPDATE analysis_jobs SET status = 'PENDING', updatedAt = :updatedAt WHERE status = 'RUNNING'")
    suspend fun resetRunningToPending(updatedAt: Long)

    @Query("DELETE FROM analysis_jobs WHERE photoId = :photoId")
    suspend fun deleteByPhotoId(photoId: String)
}
