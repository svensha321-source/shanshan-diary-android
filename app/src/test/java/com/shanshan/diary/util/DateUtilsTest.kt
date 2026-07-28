package com.shanshan.diary.util

import com.shanshan.diary.data.ProfileEntity
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class DateUtilsTest {
    @Test
    fun `due date calculates forty weeks`() {
        val dueDate = LocalDate.of(2027, 3, 20)
        val profile = ProfileEntity(dueDateEpochDay = dueDate.toEpochDay())

        val progress = profile.progress(dueDate)

        assertEquals(40, progress.weeks)
        assertEquals(0, progress.days)
        assertEquals(0, progress.remainingDays)
    }

    @Test
    fun `six weeks and two days matches reference scenario`() {
        val lastPeriod = LocalDate.of(2026, 6, 13)
        val profile = ProfileEntity(
            dueDateEpochDay = lastPeriod.plusDays(280).toEpochDay(),
            lastPeriodEpochDay = lastPeriod.toEpochDay(),
        )

        val progress = profile.progress(lastPeriod.plusDays(44))

        assertEquals(6, progress.weeks)
        assertEquals(2, progress.days)
        assertEquals(236, progress.remainingDays)
        assertEquals("孕 6 周 + 2 天", progress.label)
    }

    @Test
    fun `month grid always starts on Sunday and has six weeks`() {
        val grid = LocalDate.of(2026, 7, 27).monthGrid()

        assertEquals(42, grid.size)
        assertEquals(LocalDate.of(2026, 6, 28), grid.first())
        assertEquals(LocalDate.of(2026, 8, 8), grid.last())
    }
}
