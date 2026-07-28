package com.shanshan.diary.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class SupplementScheduleTest {
    private val created = LocalDate.of(2026, 7, 27)

    @Test
    fun `supplement never appears before creation date`() {
        val supplement = supplement(cycle = "每天")

        assertFalse(supplement.isScheduledOn(created.minusDays(1)))
        assertTrue(supplement.isScheduledOn(created))
        assertTrue(supplement.isScheduledOn(created.plusDays(1)))
    }

    @Test
    fun `weekday cycle skips weekend`() {
        val supplement = supplement(cycle = "工作日")

        assertTrue(supplement.isScheduledOn(LocalDate.of(2026, 7, 27)))
        assertFalse(supplement.isScheduledOn(LocalDate.of(2026, 8, 1)))
    }

    @Test
    fun `weekend cycle skips weekday`() {
        val supplement = supplement(cycle = "周末")

        assertFalse(supplement.isScheduledOn(LocalDate.of(2026, 7, 27)))
        assertTrue(supplement.isScheduledOn(LocalDate.of(2026, 8, 1)))
    }

    @Test
    fun `disabled supplement has no scheduled dates`() {
        val supplement = supplement(cycle = "每天").copy(enabled = false)

        assertFalse(supplement.isScheduledOn(created))
    }

    private fun supplement(cycle: String) = SupplementEntity(
        id = 1,
        name = "DHA",
        hour = 7,
        minute = 30,
        cycle = cycle,
        createdEpochDay = created.toEpochDay(),
    )
}
