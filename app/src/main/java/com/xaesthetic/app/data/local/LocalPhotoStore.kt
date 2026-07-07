package com.xaesthetic.app.data.local

import com.xaesthetic.app.domain.CapturedPhoto

interface LocalPhotoStore {
    suspend fun save(photo: CapturedPhoto): CapturedPhoto

    suspend fun getAll(): List<CapturedPhoto>
    suspend fun delete(id: String)
}
