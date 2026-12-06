package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.gameDataStore: DataStore<Preferences> by preferencesDataStore(name = "kasif_efe_progress")

data class SavedGameProgress(
    val hasStarted: Boolean = false,
    val playerX: Int = WorldMapData.START_X,
    val playerY: Int = WorldMapData.START_Y,
    val discoveredCoords: Set<Pair<Int, Int>> = initialDiscoveredCoords(),
    val completedQuestIds: Set<String> = emptySet(),
    val treasureFound: Boolean = false,
    val totalStars: Int = 0,
    val ttsEnabled: Boolean = true
)

fun initialDiscoveredCoords(): Set<Pair<Int, Int>> {
    val coords = mutableSetOf<Pair<Int, Int>>()
    for (dy in -1..1) {
        for (dx in -1..1) {
            val nx = WorldMapData.START_X + dx
            val ny = WorldMapData.START_Y + dy
            if (nx in 0 until WorldMapData.GRID_SIZE && ny in 0 until WorldMapData.GRID_SIZE) {
                coords.add(nx to ny)
            }
        }
    }
    return coords
}

class GameProgressRepository(private val context: Context) {

    private object Keys {
        val HAS_STARTED = booleanPreferencesKey("has_started")
        val PLAYER_X = intPreferencesKey("player_x")
        val PLAYER_Y = intPreferencesKey("player_y")
        val DISCOVERED = stringSetPreferencesKey("discovered_coords")
        val COMPLETED_QUESTS = stringSetPreferencesKey("completed_quests")
        val TREASURE_FOUND = booleanPreferencesKey("treasure_found")
        val TOTAL_STARS = intPreferencesKey("total_stars")
        val TTS_ENABLED = booleanPreferencesKey("tts_enabled")
    }

    val progressFlow: Flow<SavedGameProgress> = context.gameDataStore.data.map { prefs ->
        val rawCoords = prefs[Keys.DISCOVERED]
        val parsedCoords = if (rawCoords != null && rawCoords.isNotEmpty()) {
            rawCoords.mapNotNull { entry ->
                val parts = entry.split(",")
                if (parts.size == 2) {
                    val x = parts[0].toIntOrNull()
                    val y = parts[1].toIntOrNull()
                    if (x != null && y != null) x to y else null
                } else null
            }.toSet()
        } else {
            initialDiscoveredCoords()
        }

        SavedGameProgress(
            hasStarted = prefs[Keys.HAS_STARTED] ?: false,
            playerX = prefs[Keys.PLAYER_X] ?: WorldMapData.START_X,
            playerY = prefs[Keys.PLAYER_Y] ?: WorldMapData.START_Y,
            discoveredCoords = parsedCoords,
            completedQuestIds = prefs[Keys.COMPLETED_QUESTS] ?: emptySet(),
            treasureFound = prefs[Keys.TREASURE_FOUND] ?: false,
            totalStars = prefs[Keys.TOTAL_STARS] ?: 0,
            ttsEnabled = prefs[Keys.TTS_ENABLED] ?: true
        )
    }

    suspend fun saveProgress(progress: SavedGameProgress) {
        context.gameDataStore.edit { prefs ->
            prefs[Keys.HAS_STARTED] = progress.hasStarted
            prefs[Keys.PLAYER_X] = progress.playerX
            prefs[Keys.PLAYER_Y] = progress.playerY
            prefs[Keys.DISCOVERED] = progress.discoveredCoords.map { "${it.first},${it.second}" }.toSet()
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
