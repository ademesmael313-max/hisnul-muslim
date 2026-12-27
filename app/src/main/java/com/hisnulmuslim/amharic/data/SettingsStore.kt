package com.hisnulmuslim.amharic.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

data class AppSettings(
    val themeMode: String = "system",
    val arabicSize: Float = 26f,
    val amharicSize: Float = 16f,
    val showArabic: Boolean = true,
    val showTranslation: Boolean = true,
    val showTransliteration: Boolean = true,
    val favorites: Set<Int> = emptySet(),
    val counters: Map<Int, Int> = emptyMap(),
    val tasbihCount: Int = 0,
    /** Today's azkar session: dua id -> how many times it has been said. */
    val azkarCounts: Map<Int, Int> = emptyMap(),
    /** Where reading stopped: chapter id and dua index, for the resume card. */
    val lastChapterId: Int = 0,
    val lastChapterIndex: Int = 0,
) {
    companion object {
        const val THEME_SYSTEM = "system"
        const val THEME_LIGHT = "light"
        const val THEME_DARK = "dark"
    }
}

class SettingsStore(context: Context) {

    private val store = context.applicationContext.settingsDataStore

    val settings: Flow<AppSettings> = store.data
        .catch { emit(emptyPreferences()) }
        .map { prefs ->
            AppSettings(
                themeMode = prefs[Keys.THEME] ?: AppSettings.THEME_SYSTEM,
                arabicSize = prefs[Keys.ARABIC_SIZE] ?: 26f,
                amharicSize = prefs[Keys.AMHARIC_SIZE] ?: 16f,
                showArabic = prefs[Keys.SHOW_ARABIC] ?: true,
                showTranslation = prefs[Keys.SHOW_TRANSLATION] ?: true,
                showTransliteration = prefs[Keys.SHOW_TRANSLITERATION] ?: true,
                favorites = prefs[Keys.FAVORITES]?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet(),
                counters = decodeCounters(prefs[Keys.COUNTERS]),
                tasbihCount = prefs[Keys.TASBIH] ?: 0,
                // A session belongs to one day: yesterday's ticks are not shown
                // today, and they are not carried over either.
                lastChapterId = prefs[Keys.LAST_CHAPTER] ?: 0,
                lastChapterIndex = prefs[Keys.LAST_INDEX] ?: 0,
                azkarCounts = if (prefs[Keys.AZKAR_DAY] == todayKey()) {
                    decodeCounters(prefs[Keys.AZKAR_COUNTS])
                } else {
                    emptyMap()
                },
            )
        }

    suspend fun setThemeMode(mode: String) = store.edit { it[Keys.THEME] = mode }

    suspend fun setArabicSize(size: Float) = store.edit { it[Keys.ARABIC_SIZE] = size }

    suspend fun setAmharicSize(size: Float) = store.edit { it[Keys.AMHARIC_SIZE] = size }

    suspend fun setShowArabic(show: Boolean) = store.edit { it[Keys.SHOW_ARABIC] = show }

    suspend fun setShowTranslation(show: Boolean) = store.edit { it[Keys.SHOW_TRANSLATION] = show }

    suspend fun setShowTransliteration(show: Boolean) = store.edit { it[Keys.SHOW_TRANSLITERATION] = show }

    suspend fun toggleFavorite(duaId: Int) = store.edit { prefs ->
        val favorites = prefs[Keys.FAVORITES]?.toMutableSet() ?: mutableSetOf()
        if (!favorites.add(duaId.toString())) favorites.remove(duaId.toString())
        prefs[Keys.FAVORITES] = favorites
    }

    suspend fun clearFavorites() = store.edit { it.remove(Keys.FAVORITES) }

    /** Increments the tap counter of a dua, capped at [target]. */
    suspend fun incrementCounter(duaId: Int, target: Int) = store.edit { prefs ->
        val counters = decodeCounters(prefs[Keys.COUNTERS]).toMutableMap()
        val next = ((counters[duaId] ?: 0) + 1).coerceAtMost(target)
        counters[duaId] = next
        prefs[Keys.COUNTERS] = encodeCounters(counters)
    }

    suspend fun resetCounter(duaId: Int) = store.edit { prefs ->
        val counters = decodeCounters(prefs[Keys.COUNTERS]).toMutableMap()
        counters.remove(duaId)
        prefs[Keys.COUNTERS] = encodeCounters(counters)
    }

    suspend fun resetAllCounters() = store.edit { it.remove(Keys.COUNTERS) }

    suspend fun setTasbihCount(value: Int) = store.edit { it[Keys.TASBIH] = value.coerceAtLeast(0) }

    /**
     * Increments one dua of today's azkar session, capped at [target]. Ticks are
     * stamped with the day they belong to, so the session starts clean at midnight.
     */
    suspend fun incrementAzkar(duaId: Int, target: Int) = store.edit { prefs ->
        val today = todayKey()
        val counts = if (prefs[Keys.AZKAR_DAY] == today) {
            decodeCounters(prefs[Keys.AZKAR_COUNTS]).toMutableMap()
        } else {
            mutableMapOf()
        }
        counts[duaId] = ((counts[duaId] ?: 0) + 1).coerceAtMost(target)
        prefs[Keys.AZKAR_COUNTS] = encodeCounters(counts)
        prefs[Keys.AZKAR_DAY] = today
    }

    /** Clears one dua of today's session, for a mistapped counter. */
    suspend fun resetAzkar(duaId: Int) = store.edit { prefs ->
        val counts = decodeCounters(prefs[Keys.AZKAR_COUNTS]).toMutableMap()
        if (counts.remove(duaId) != null) {
            prefs[Keys.AZKAR_COUNTS] = encodeCounters(counts)
        }
    }

    suspend fun resetAzkar() = store.edit { prefs ->
        prefs.remove(Keys.AZKAR_COUNTS)
        prefs.remove(Keys.AZKAR_DAY)
    }

    /**
     * Remembers where reading stopped so the home screen can offer to resume.
     * Written on scroll, so it is the last dua actually on screen.
     */
    suspend fun recordReading(chapterId: Int, index: Int) = store.edit { prefs ->
        prefs[Keys.LAST_CHAPTER] = chapterId
        prefs[Keys.LAST_INDEX] = index.coerceAtLeast(0)
    }

    /** Local day key, not `java.time`, so it works on API 24 without desugaring. */
    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun decodeCounters(raw: String?): Map<Int, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        val result = LinkedHashMap<Int, Int>()
        raw.split(',').forEach { entry ->
            val parts = entry.split(':')
            if (parts.size == 2) {
                val id = parts[0].toIntOrNull()
                val count = parts[1].toIntOrNull()
                if (id != null && count != null) result[id] = count
            }
        }
        return result
    }

    private fun encodeCounters(counters: Map<Int, Int>): String =
        counters.entries.joinToString(",") { "${it.key}:${it.value}" }

    private object Keys {
        val THEME = stringPreferencesKey("theme_mode")
        val ARABIC_SIZE = floatPreferencesKey("arabic_size")
        val AMHARIC_SIZE = floatPreferencesKey("amharic_size")
        val SHOW_ARABIC = booleanPreferencesKey("show_arabic")
        val SHOW_TRANSLATION = booleanPreferencesKey("show_translation")
        val SHOW_TRANSLITERATION = booleanPreferencesKey("show_transliteration")
        val FAVORITES = stringSetPreferencesKey("favorites")
        val COUNTERS = stringPreferencesKey("counters")
        val TASBIH = intPreferencesKey("tasbih_count")
        val AZKAR_COUNTS = stringPreferencesKey("azkar_counts")
        val AZKAR_DAY = stringPreferencesKey("azkar_day")
        val LAST_CHAPTER = intPreferencesKey("last_chapter_id")
        val LAST_INDEX = intPreferencesKey("last_chapter_index")
    }
}
