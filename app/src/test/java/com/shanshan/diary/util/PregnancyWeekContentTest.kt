package com.shanshan.diary.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class PregnancyWeekContentTest {
    @Test
    fun containsAllFortyPregnancyWeeks() {
        assertEquals(40, pregnancyWeekContentCount())
        assertEquals((1..40).toList(), (1L..40L).map { pregnancyWeekInfo(it).week })
    }

    @Test
    fun clampsDatesOutsideTheConfiguredRange() {
        assertEquals(1, pregnancyWeekInfo(0).week)
        assertEquals(40, pregnancyWeekInfo(41).week)
    }

    @Test
    fun adjacentWeeksUseDifferentIllustrationsAndContent() {
        for (week in 1L until 40L) {
            val current = pregnancyWeekInfo(week)
            val next = pregnancyWeekInfo(week + 1)
            assertNotEquals(current.imageRes, next.imageRes)
            assertNotEquals(current.summary, next.summary)
        }
    }
}
