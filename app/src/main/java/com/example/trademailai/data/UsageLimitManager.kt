package com.example.trademailai.data

import android.content.Context
import android.content.SharedPreferences
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class UsageLimitManager internal constructor(
    private val storage: UsageLimitStorage,
    private val currentDateProvider: () -> LocalDate,
) {
    constructor(context: Context) : this(
        storage = SharedPreferencesStorage(
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE),
        ),
        currentDateProvider = { LocalDate.now() },
    )

    fun refreshForToday(): UsageStatus {
        syncDate()
        return readStatus()
    }

    fun canGenerate(): Boolean {
        return !refreshForToday().isLimitReached
    }

    fun recordSuccess(): UsageStatus {
        syncDate()
        val updatedCount = (storage.getInt(KEY_COUNT, 0) + 1).coerceAtMost(DAILY_LIMIT)
        storage.putInt(KEY_COUNT, updatedCount)
        return readStatus()
    }

    private fun syncDate() {
        val today = currentDateProvider().format(DATE_FORMATTER)
        val savedDate = storage.getString(KEY_LAST_DATE, "")
        if (savedDate != today) {
            storage.putString(KEY_LAST_DATE, today)
            storage.putInt(KEY_COUNT, 0)
        }
    }

    private fun readStatus(): UsageStatus {
        val count = storage.getInt(KEY_COUNT, 0).coerceIn(0, DAILY_LIMIT)
        return UsageStatus(
            count = count,
            remainingRequests = (DAILY_LIMIT - count).coerceAtLeast(0),
            isLimitReached = count >= DAILY_LIMIT,
        )
    }

    data class UsageStatus(
        val count: Int,
        val remainingRequests: Int,
        val isLimitReached: Boolean,
    )

    internal interface UsageLimitStorage {
        fun getString(key: String, defaultValue: String): String
        fun getInt(key: String, defaultValue: Int): Int
        fun putString(key: String, value: String)
        fun putInt(key: String, value: Int)
    }

    private class SharedPreferencesStorage(
        private val sharedPreferences: SharedPreferences,
    ) : UsageLimitStorage {
        override fun getString(key: String, defaultValue: String): String {
            return sharedPreferences.getString(key, defaultValue) ?: defaultValue
        }

        override fun getInt(key: String, defaultValue: Int): Int {
            return sharedPreferences.getInt(key, defaultValue)
        }

        override fun putString(key: String, value: String) {
            sharedPreferences.edit().putString(key, value).apply()
        }

        override fun putInt(key: String, value: Int) {
            sharedPreferences.edit().putInt(key, value).apply()
        }
    }

    companion object {
        const val DAILY_LIMIT = 3

        private const val PREFS_NAME = "trade_mail_usage"
        private const val KEY_LAST_DATE = "last_date"
        private const val KEY_COUNT = "count"
        private val DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE
    }
}
