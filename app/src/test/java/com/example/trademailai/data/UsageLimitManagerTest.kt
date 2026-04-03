package com.example.trademailai.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class UsageLimitManagerTest {
    @Test
    fun sameDaySuccessesReduceRemainingRequests() {
        var currentDate = LocalDate.parse("2026-04-03")
        val manager = UsageLimitManager(FakeStorage()) { currentDate }

        assertEquals(3, manager.refreshForToday().remainingRequests)

        manager.recordSuccess()
        manager.recordSuccess()

        val status = manager.refreshForToday()
        assertEquals(2, status.count)
        assertEquals(1, status.remainingRequests)
        assertFalse(status.isLimitReached)
    }

    @Test
    fun newDayResetsCount() {
        var currentDate = LocalDate.parse("2026-04-03")
        val manager = UsageLimitManager(FakeStorage()) { currentDate }

        manager.recordSuccess()
        currentDate = currentDate.plusDays(1)

        val status = manager.refreshForToday()
        assertEquals(0, status.count)
        assertEquals(3, status.remainingRequests)
        assertFalse(status.isLimitReached)
    }

    @Test
    fun threeSuccessfulRequestsReachDailyLimit() {
        val manager = UsageLimitManager(FakeStorage()) { LocalDate.parse("2026-04-03") }

        repeat(3) {
            manager.recordSuccess()
        }

        val status = manager.refreshForToday()
        assertEquals(3, status.count)
        assertEquals(0, status.remainingRequests)
        assertTrue(status.isLimitReached)
        assertFalse(manager.canGenerate())
    }

    private class FakeStorage : UsageLimitManager.UsageLimitStorage {
        private val values = mutableMapOf<String, Any>()

        override fun getString(key: String, defaultValue: String): String {
            return values[key] as? String ?: defaultValue
        }

        override fun getInt(key: String, defaultValue: Int): Int {
            return values[key] as? Int ?: defaultValue
        }

        override fun putString(key: String, value: String) {
            values[key] = value
        }

        override fun putInt(key: String, value: Int) {
            values[key] = value
        }
    }
}
