package com.example.data

import android.content.Context
import com.squareup.moshi.Moshi
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LabRepository(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val moshi = Moshi.Builder().build()
    private val adapter = moshi.adapter(MissionState::class.java)

    fun loadState(): MissionState {
        val raw = prefs.getString(KEY_STATE, null)
        val loaded = if (!raw.isNullOrBlank()) {
            runCatching { adapter.fromJson(raw) }.getOrNull()
        } else {
            null
        }
        val base = loaded ?: MissionState()
        return if (base.student.tanggal.isBlank()) {
            base.copy(student = base.student.copy(tanggal = todayIndonesian()))
        } else {
            base
        }
    }

    fun saveState(state: MissionState) {
        runCatching {
            val json = adapter.toJson(state)
            prefs.edit().putString(KEY_STATE, json).apply()
        }
    }

    fun resetState(): MissionState {
        prefs.edit().remove(KEY_STATE).apply()
        val fresh = MissionState(student = StudentInfo(tanggal = todayIndonesian()))
        saveState(fresh)
        return fresh
    }

    fun todayIndonesian(): String {
        val locale = Locale("id", "ID")
        return SimpleDateFormat("dd MMMM yyyy", locale).format(Date())
    }

    companion object {
        private const val PREFS_NAME = "mpi_kompos_smpn3balung_prefs"
        private const val KEY_STATE = "mission_state_v2"
    }
}
