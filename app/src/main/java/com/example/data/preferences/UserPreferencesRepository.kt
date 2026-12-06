package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.FontScaleOption
import com.example.model.LineSpacingOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.factlandDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "factland_preferences"
)

data class UserSettings(
    val fontScaleOption: FontScaleOption = FontScaleOption.NORMAL,
    val lineSpacingOption: LineSpacingOption = LineSpacingOption.COMFORTABLE,
    val distractionFreeReading: Boolean = false,
    val ttsSpeechRate: Float = 1.0f,
    val animationsEnabled: Boolean = true,
    val compactCards: Boolean = false,
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val FONT_SCALE = stringPreferencesKey("font_scale_option")
        val LINE_SPACING = stringPreferencesKey("line_spacing_option")
        val DISTRACTION_FREE = booleanPreferencesKey("distraction_free_reading")
        val TTS_SPEECH_RATE = floatPreferencesKey("tts_speech_rate")
        val ANIMATIONS_ENABLED = booleanPreferencesKey("animations_enabled")
        val COMPACT_CARDS = booleanPreferencesKey("compact_cards")
        val SEEDED_DATASET_VERSION = intPreferencesKey("seeded_dataset_version")
        val DAILY_FACT_DATE = stringPreferencesKey("daily_fact_date")
        val DAILY_FACT_ID = stringPreferencesKey("daily_fact_id")
    }

    val userSettings: Flow<UserSettings> = context.factlandDataStore.data.map { prefs ->
        UserSettings(
            fontScaleOption = FontScaleOption.fromNameOrDefault(
                prefs[Keys.FONT_SCALE] ?: FontScaleOption.NORMAL.name
            ),
            lineSpacingOption = LineSpacingOption.fromNameOrDefault(
                prefs[Keys.LINE_SPACING] ?: LineSpacingOption.COMFORTABLE.name
            ),
            distractionFreeReading = prefs[Keys.DISTRACTION_FREE] ?: false,
            ttsSpeechRate = prefs[Keys.TTS_SPEECH_RATE] ?: 1.0f,
            animationsEnabled = prefs[Keys.ANIMATIONS_ENABLED] ?: true,
            compactCards = prefs[Keys.COMPACT_CARDS] ?: false,
        )
    }

    val seededDatasetVersion: Flow<Int> = context.factlandDataStore.data.map { prefs ->
        prefs[Keys.SEEDED_DATASET_VERSION] ?: 0
    }

    suspend fun setFontScale(option: FontScaleOption) {
        context.factlandDataStore.edit { prefs ->
            prefs[Keys.FONT_SCALE] = option.name
        }
    }

    suspend fun setLineSpacing(option: LineSpacingOption) {
        context.factlandDataStore.edit { prefs ->
            prefs[Keys.LINE_SPACING] = option.name
        }
    }

    suspend fun setDistractionFreeReading(enabled: Boolean) {
        context.factlandDataStore.edit { prefs ->
            prefs[Keys.DISTRACTION_FREE] = enabled
        }
    }

    suspend fun setTtsSpeechRate(rate: Float) {
        context.factlandDataStore.edit { prefs ->
            prefs[Keys.TTS_SPEECH_RATE] = rate.coerceIn(0.6f, 1.8f)
        }
    }

    suspend fun setAnimationsEnabled(enabled: Boolean) {
        context.factlandDataStore.edit { prefs ->
            prefs[Keys.ANIMATIONS_ENABLED] = enabled
        }
    }

    suspend fun setCompactCards(compact: Boolean) {
        context.factlandDataStore.edit { prefs ->
            prefs[Keys.COMPACT_CARDS] = compact
        }
    }

    suspend fun setSeededDatasetVersion(version: Int) {
        context.factlandDataStore.edit { prefs ->
            prefs[Keys.SEEDED_DATASET_VERSION] = version
        }
    }

    suspend fun getOrUpdateDailyFactId(todayKey: String, candidateIds: List<String>): String? {
        if (candidateIds.isEmpty()) return null
        var chosenId: String? = null
        context.factlandDataStore.edit { prefs ->
            val savedDate = prefs[Keys.DAILY_FACT_DATE]
            val savedId = prefs[Keys.DAILY_FACT_ID]
            if (savedDate == todayKey && savedId != null && savedId in candidateIds) {
                chosenId = savedId
            } else {
                val index = (todayKey.hashCode().let {
                    if (it == Int.MIN_VALUE) 0 else kotlin.math.abs(it)
                }) % candidateIds.size
                val selected = candidateIds[index]
                prefs[Keys.DAILY_FACT_DATE] = todayKey
                prefs[Keys.DAILY_FACT_ID] = selected
                chosenId = selected
            }
        }
        return chosenId
    }
}
