package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.gameDataStore: DataStore<Preferences> by preferencesDataStore(name = "kasif_efe_continuous_v2")

data class SavedGameProgress(
    val hasStarted: Boolean = false,
    val posX: Float = WorldMapData.START_X,
    val posY: Float = WorldMapData.START_Y,
    val trailPoints: List<Pair<Float, Float>> = listOf(WorldMapData.START_X to WorldMapData.START_Y),
    val completedQuestIds: Set<String> = emptySet(),
    val treasureFound: Boolean = false,
    val totalStars: Int = 0,
    val ttsEnabled: Boolean = true
)

class GameProgressRepository(private val context: Context) {

    private object Keys {
        val HAS_STARTED = booleanPreferencesKey("has_started")
        val POS_X = floatPreferencesKey("pos_x")
        val POS_Y = floatPreferencesKey("pos_y")
        val TRAIL = stringPreferencesKey("trail_points")
        val COMPLETED_QUESTS = stringSetPreferencesKey("completed_quests")
        val TREASURE_FOUND = booleanPreferencesKey("treasure_found")
        val TOTAL_STARS = intPreferencesKey("total_stars")
        val TTS_ENABLED = booleanPreferencesKey("tts_enabled")
    }

    val progressFlow: Flow<SavedGameProgress> = context.gameDataStore.data.map { prefs ->
        val posX = prefs[Keys.POS_X] ?: WorldMapData.START_X
        val posY = prefs[Keys.POS_Y] ?: WorldMapData.START_Y
        val rawTrail = prefs[Keys.TRAIL]
        val parsedTrail = if (!rawTrail.isNullOrBlank()) {
            rawTrail.split(";").mapNotNull { token ->
                val parts = token.split(",")
                if (parts.size == 2) {
                    val x = parts[0].toFloatOrNull()
                    val y = parts[1].toFloatOrNull()
                    if (x != null && y != null) x to y else null
                } else null
            }.ifEmpty { listOf(posX to posY) }
        } else {
            listOf(posX to posY)
        }

        SavedGameProgress(
            hasStarted = prefs[Keys.HAS_STARTED] ?: false,
            posX = posX,
            posY = posY,
            trailPoints = parsedTrail,
            completedQuestIds = prefs[Keys.COMPLETED_QUESTS] ?: emptySet(),
            treasureFound = prefs[Keys.TREASURE_FOUND] ?: false,
            totalStars = prefs[Keys.TOTAL_STARS] ?: 0,
            ttsEnabled = prefs[Keys.TTS_ENABLED] ?: true
        )
    }

    suspend fun saveProgress(progress: SavedGameProgress) {
        val serializedTrail = progress.trailPoints
            .takeLast(120)
            .joinToString(";") { (x, y) -> "%.3f,%.3f".format(java.util.Locale.US, x, y) }

        context.gameDataStore.edit { prefs ->
            prefs[Keys.HAS_STARTED] = progress.hasStarted
            prefs[Keys.POS_X] = progress.posX
            prefs[Keys.POS_Y] = progress.posY
            prefs[Keys.TRAIL] = serializedTrail
            prefs[Keys.COMPLETED_QUESTS] = progress.completedQuestIds
            prefs[Keys.TREASURE_FOUND] = progress.treasureFound
            prefs[Keys.TOTAL_STARS] = progress.totalStars
            prefs[Keys.TTS_ENABLED] = progress.ttsEnabled
        }
    }

    suspend fun resetProgress(keepTts: Boolean) {
        saveProgress(SavedGameProgress(hasStarted = true, ttsEnabled = keepTts))
    }
}
