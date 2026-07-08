package com.xaesthetic.app.data.local.fake

import com.xaesthetic.app.data.local.DashboardProgressCalculator
import com.xaesthetic.app.data.local.LocalPhotoStore
import com.xaesthetic.app.domain.DashboardProgressRepository
import com.xaesthetic.app.domain.DashboardProgressState

class FakeDashboardProgressRepository(
    private val localPhotoStore: LocalPhotoStore,
) : DashboardProgressRepository {
    override suspend fun getProgress(): DashboardProgressState {
        return DashboardProgressCalculator.calculate(localPhotoStore.getAll())
    }
}
