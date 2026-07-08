package com.xaesthetic.app.data.local

import com.xaesthetic.app.domain.DashboardProgressRepository
import com.xaesthetic.app.domain.DashboardProgressState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RoomDashboardProgressRepository(
    private val localPhotoStore: LocalPhotoStore,
) : DashboardProgressRepository {

    override suspend fun getProgress(): DashboardProgressState = withContext(Dispatchers.IO) {
        val photos = localPhotoStore.getAll()
        DashboardProgressCalculator.calculate(photos)
    }
}
