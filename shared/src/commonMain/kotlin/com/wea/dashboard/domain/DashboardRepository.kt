package com.wea.dashboard.domain

interface DashboardRepository {
    suspend fun getDashboard(): Result<Dashboard>
}
