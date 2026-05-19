package com.wea.dashboard.store

import com.wea.dashboard.domain.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DashboardReducerTest {

    private val sampleDashboard = Dashboard(
        balance = Money(563900),
        donut = listOf(DonutSegment("a", 100, "#000", "100%")),
        kpis = emptyList(),
        categories = emptyList(),
    )

    @Test fun `StartLoading sets isLoading true and clears error`() {
        val initial = DashboardState(isLoading = false, error = "oops")
        val next = DashboardReducer.reduce(initial, StartLoading)
        assertTrue(next.isLoading)
        assertNull(next.error)
    }

    @Test fun `LoadSuccess populates state`() {
        val state = DashboardReducer.reduce(DashboardState(), LoadSuccess(sampleDashboard))
        assertEquals(Money(563900), state.balance)
        assertEquals(1, state.donut.size)
        assertTrue(!state.isLoading)
    }

    @Test fun `LoadFailure sets error and clears loading`() {
        val state = DashboardReducer.reduce(DashboardState(isLoading = true), LoadFailure("fail"))
        assertEquals("fail", state.error)
        assertTrue(!state.isLoading)
    }
}
