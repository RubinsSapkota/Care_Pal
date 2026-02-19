package com.example.carepal.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class WaterTrackerViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        private const val PREFS_NAME = "carepal_water"
        private const val KEY_DATE = "water_date"
        private const val KEY_COUNT = "water_count"
        const val DAILY_GOAL = 8
    }

    private val prefs = application.getSharedPreferences(PREFS_NAME, Application.MODE_PRIVATE)

    private val _glassCount = MutableStateFlow(getTodayCount())
    val glassCount: StateFlow<Int> = _glassCount.asStateFlow()

    private fun todayString(): String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    /** Returns today's count; resets to 0 when the calendar day changes (e.g. after midnight). */
    private fun getTodayCount(): Int {
        val savedDate = prefs.getString(KEY_DATE, "")
        val today = todayString()
        if (savedDate != today) {
            prefs.edit().putString(KEY_DATE, today).putInt(KEY_COUNT, 0).apply()
            return 0
        }
        return prefs.getInt(KEY_COUNT, 0).coerceIn(0, DAILY_GOAL)
    }

    fun addGlass() {
        viewModelScope.launch {
            val date = todayString()
            val savedDate = prefs.getString(KEY_DATE, "")
            val count = if (savedDate != date) {
                prefs.edit().putString(KEY_DATE, date).putInt(KEY_COUNT, 1).apply()
                1
            } else {
                val newCount = (prefs.getInt(KEY_COUNT, 0) + 1).coerceAtMost(DAILY_GOAL)
                prefs.edit().putInt(KEY_COUNT, newCount).apply()
                newCount
            }
            _glassCount.value = count
        }
    }

    fun removeGlass() {
        viewModelScope.launch {
            val savedDate = prefs.getString(KEY_DATE, "") ?: return@launch
            if (savedDate != todayString()) return@launch
            val newCount = (prefs.getInt(KEY_COUNT, 0) - 1).coerceAtLeast(0)
            prefs.edit().putInt(KEY_COUNT, newCount).apply()
            _glassCount.value = newCount
        }
    }

    fun refreshIfNewDay() {
        _glassCount.value = getTodayCount()
    }
}
