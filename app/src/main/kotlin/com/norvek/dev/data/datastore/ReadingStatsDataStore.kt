package com.norvek.dev.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.norvek.dev.domain.model.ReadingStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.time.format.DateTimeFormatter

// DataStore singleton
private val Context.statsDataStore: DataStore<Preferences>
    by preferencesDataStore(name = "norvek_reading_stats")

class ReadingStatsDataStore(private val context: Context) {

    private val STATS_KEY = stringPreferencesKey("reading_stats")
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    // Flow que emite el estado actual de lectura
    val statsFlow: Flow<ReadingStats> = context.statsDataStore.data.map { prefs ->
        val raw = prefs[STATS_KEY] ?: return@map ReadingStats()
        runCatching { json.decodeFromString<ReadingStats>(raw) }.getOrElse { ReadingStats() }
    }

    // Registra las páginas leídas hoy
    suspend fun recordPagesRead(pages: Int) {
        val today = LocalDate.now().format(dateFormatter)

        // 🔹 Obtiene el último estado correctamente
        val current = statsFlow.first()

        val isNewDay = current.lastReadDate != today
        val newPagesToday = if (isNewDay) pages else current.pagesToday + pages

        // Actualiza el array semanal (7 días)
        val newWeekly = current.weeklyPages.toMutableList()
        val todayIndex = (LocalDate.now().dayOfWeek.value - 1) % 7
        newWeekly[todayIndex] = if (isNewDay) pages else (newWeekly[todayIndex] + pages)

        val prevWeekTotal = current.weeklyPages.sum()
        val newWeekTotal = newWeekly.sum()
        val changePercent = if (prevWeekTotal > 0)
            ((newWeekTotal - prevWeekTotal) * 100f / prevWeekTotal).toInt()
        else 0

        val newStreak = if (isNewDay) current.streakDays + 1 else current.streakDays
        val totalDays = (current.streakDays + 1).coerceAtLeast(1)
        val newAvg = newWeekly.sum().toFloat() / totalDays

        val updated = current.copy(
            pagesToday = newPagesToday,
            streakDays = newStreak,
            avgPagesPerDay = newAvg,
            weeklyPages = newWeekly,
            weeklyChangePercent = changePercent,
            lastReadDate = today
        )

        save(updated)
    }

    // Guarda en DataStore
    private suspend fun save(stats: ReadingStats) {
        context.statsDataStore.edit {
            it[STATS_KEY] = json.encodeToString(stats)
        }
    }
}
