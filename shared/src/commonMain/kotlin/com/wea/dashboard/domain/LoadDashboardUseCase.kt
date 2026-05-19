package com.wea.dashboard.domain

class LoadDashboardUseCase(private val repository: DashboardRepository) {
    suspend operator fun invoke(): Result<Dashboard> = repository.getDashboard()
}
