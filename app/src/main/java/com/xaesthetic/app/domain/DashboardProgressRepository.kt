package com.xaesthetic.app.domain

interface DashboardProgressRepository {
    suspend fun getProgress(): DashboardProgressState
}
