package com.xaesthetic.app.data.local

import com.xaesthetic.app.domain.CapturedPhoto

interface LocalPhotoStore {
    suspend fun save(photo: CapturedPhoto): CapturedPhoto

    suspend fun getAll(): List<CapturedPhoto>
    suspend fun getDeleted(): List<CapturedPhoto>
    suspend fun markDownloaded(id: String)
    suspend fun delete(id: String)
    suspend fun restore(id: String)
    suspend fun deletePermanently(id: String)
}
