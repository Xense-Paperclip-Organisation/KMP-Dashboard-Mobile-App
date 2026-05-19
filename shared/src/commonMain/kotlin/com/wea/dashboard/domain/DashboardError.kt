package com.wea.dashboard.domain

sealed class DashboardError(val message: String) {
    class Network(cause: String) : DashboardError(cause)
    class Unknown(cause: String) : DashboardError(cause)
}
