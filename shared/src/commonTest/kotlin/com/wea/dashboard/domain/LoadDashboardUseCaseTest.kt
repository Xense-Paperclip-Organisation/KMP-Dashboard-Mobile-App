package com.wea.dashboard.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class LoadDashboardUseCaseTest {

    private val repo = object : DashboardRepository {
        override suspend fun getDashboard(): Result<Dashboard> = Result.success(
            Dashboard(
                balance = Money(563900),
                donut = listOf(
                    DonutSegment("blue",   17, "#2F6FA6", "17%"),
                    DonutSegment("orange", 13, "#E6783A", "13%"),
                    DonutSegment("purple", 20, "#6E40C9", "20%"),
                    DonutSegment("yellow",  9, "#E8B935",  "9%"),
                    DonutSegment("red",    23, "#D33D4F", "23%"),
                    DonutSegment("teal",   18, "#3FA9A6", "18%"),
                ),
                kpis = emptyList(),
                categories = emptyList(),
            )
        )
    }

    @Test fun `returns dashboard with correct balance`() = runTest {
        val result = LoadDashboardUseCase(repo)()
        assertTrue(result.isSuccess)
        assertEquals(Money(563900), result.getOrThrow().balance)
    }

    @Test fun `donut segments sum to 100`() = runTest {
        val result = LoadDashboardUseCase(repo)()
        val sum = result.getOrThrow().donut.sumOf { it.percent }
        assertEquals(100, sum)
    }

    @Test fun `balance formats correctly`() {
        assertEquals("\$5,639", Money(563900).formatted)
    }

    @Test fun `propagates failure`() = runTest {
        val failingRepo = object : DashboardRepository {
            override suspend fun getDashboard() = Result.failure<Dashboard>(RuntimeException("net"))
        }
        val result = LoadDashboardUseCase(failingRepo)()
        assertTrue(result.isFailure)
    }
}
