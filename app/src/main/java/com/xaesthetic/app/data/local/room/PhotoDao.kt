package com.xaesthetic.app.data.local.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PhotoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(photo: PhotoEntity)

    @Update
    suspend fun update(photo: PhotoEntity)

    @Query("SELECT * FROM photos WHERE id = :photoId")
    suspend fun getById(photoId: String): PhotoEntity?

    @Query("DELETE FROM photos WHERE id = :photoId")
    suspend fun deleteById(photoId: String)

    @Query("UPDATE photos SET isDownloaded = 1 WHERE id = :photoId")
    suspend fun markDownloaded(photoId: String)

    @Transaction
    @Query("SELECT * FROM photos WHERE isDeleted = 0 ORDER BY createdAt DESC")
    fun getAllWithDetails(): Flow<List<PhotoWithDetails>>

    @Transaction
    @Query("SELECT * FROM photos WHERE isDeleted = 0 ORDER BY createdAt DESC")
    suspend fun getAllWithDetailsOnce(): List<PhotoWithDetails>

    @Transaction
    @Query("SELECT * FROM photos WHERE isDeleted = 1 ORDER BY createdAt DESC")
    suspend fun getDeletedWithDetailsOnce(): List<PhotoWithDetails>

    @Transaction
    @Query("SELECT * FROM photos WHERE id = :photoId")
    suspend fun getWithDetails(photoId: String): PhotoWithDetails?
}
