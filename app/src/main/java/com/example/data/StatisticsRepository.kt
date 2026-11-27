package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.entities.ArenaId
import com.example.entities.TeamSide
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

private val Context.statsDataStore: DataStore<Preferences> by preferencesDataStore(name = "soccer_strike_stats")

data class MatchHistoryEntry(
    val blueName: String,
    val orangeName: String,
    val blueScore: Int,
    val orangeScore: Int,
    val winner: TeamSide?,
    val arena: ArenaId,
    val timestampMs: Long
)

data class GameStatistics(
    val totalMatches: Int = 0,
    val blueWins: Int = 0,
    val orangeWins: Int = 0,
    val draws: Int = 0,
    val totalGoals: Int = 0,
    val blueGoals: Int = 0,
    val orangeGoals: Int = 0,
    val longestShotDistance: Float = 0f,
    val mostPowerfulShotSpeed: Float = 0f,
    val matchHistory: List<MatchHistoryEntry> = emptyList()
)

class StatisticsRepository(private val context: Context) {

    private object Keys {
        val TOTAL_MATCHES = intPreferencesKey("total_matches")
        val BLUE_WINS = intPreferencesKey("blue_wins")
        val ORANGE_WINS = intPreferencesKey("orange_wins")
        val DRAWS = intPreferencesKey("draws")
        val TOTAL_GOALS = intPreferencesKey("total_goals")
        val BLUE_GOALS = intPreferencesKey("blue_goals")
        val ORANGE_GOALS = intPreferencesKey("orange_goals")
        val LONGEST_SHOT = floatPreferencesKey("longest_shot")
        val POWERFUL_SHOT = floatPreferencesKey("powerful_shot")
        val HISTORY_JSON = stringPreferencesKey("history_json")
    }

    val statisticsFlow: Flow<GameStatistics> = context.statsDataStore.data
        .catch { ex ->
            if (ex is IOException) emit(emptyPreferences()) else emit(emptyPreferences())
        }
        .map { prefs ->
            GameStatistics(
                totalMatches = prefs[Keys.TOTAL_MATCHES] ?: 0,
                blueWins = prefs[Keys.BLUE_WINS] ?: 0,
                orangeWins = prefs[Keys.ORANGE_WINS] ?: 0,
                draws = prefs[Keys.DRAWS] ?: 0,
                totalGoals = prefs[Keys.TOTAL_GOALS] ?: 0,
                blueGoals = prefs[Keys.BLUE_GOALS] ?: 0,
                orangeGoals = prefs[Keys.ORANGE_GOALS] ?: 0,
                longestShotDistance = prefs[Keys.LONGEST_SHOT] ?: 0f,
                mostPowerfulShotSpeed = prefs[Keys.POWERFUL_SHOT] ?: 0f,
                matchHistory = parseHistory(prefs[Keys.HISTORY_JSON])
            )
        }

    suspend fun recordShotTelemetry(distanceMeters: Float, shotSpeed: Float) {
        context.statsDataStore.edit { prefs ->
            val prevDist = prefs[Keys.LONGEST_SHOT] ?: 0f
            if (distanceMeters > prevDist) {
                prefs[Keys.LONGEST_SHOT] = distanceMeters
            }
            val prevSpeed = prefs[Keys.POWERFUL_SHOT] ?: 0f
            if (shotSpeed > prevSpeed) {
                prefs[Keys.POWERFUL_SHOT] = shotSpeed
            }
        }
    }

    suspend fun recordMatchResult(entry: MatchHistoryEntry) {
        context.statsDataStore.edit { prefs ->
            prefs[Keys.TOTAL_MATCHES] = (prefs[Keys.TOTAL_MATCHES] ?: 0) + 1
            when (entry.winner) {
                TeamSide.BLUE -> prefs[Keys.BLUE_WINS] = (prefs[Keys.BLUE_WINS] ?: 0) + 1
                TeamSide.ORANGE -> prefs[Keys.ORANGE_WINS] = (prefs[Keys.ORANGE_WINS] ?: 0) + 1
                null -> prefs[Keys.DRAWS] = (prefs[Keys.DRAWS] ?: 0) + 1
            }
            prefs[Keys.BLUE_GOALS] = (prefs[Keys.BLUE_GOALS] ?: 0) + entry.blueScore
            prefs[Keys.ORANGE_GOALS] = (prefs[Keys.ORANGE_GOALS] ?: 0) + entry.orangeScore
            prefs[Keys.TOTAL_GOALS] = (prefs[Keys.TOTAL_GOALS] ?: 0) + entry.blueScore + entry.orangeScore

            val existing = parseHistory(prefs[Keys.HISTORY_JSON]).toMutableList()
            existing.add(0, entry)
            if (existing.size > 15) {
                existing.subList(15, existing.size).clear()
            }
            prefs[Keys.HISTORY_JSON] = encodeHistory(existing)
        }
    }

    suspend fun resetStatistics() {
        context.statsDataStore.edit { it.clear() }
    }

    private fun parseHistory(jsonStr: String?): List<MatchHistoryEntry> {
        if (jsonStr.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(jsonStr)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val winnerStr = obj.optString("winner", "")
                    val winner = when (winnerStr) {
                        "BLUE" -> TeamSide.BLUE
                        "ORANGE" -> TeamSide.ORANGE
                        else -> null
                    }
                    val arenaName = obj.optString("arena", ArenaId.SUNNY_PARK.name)
                    val arena = runCatching { ArenaId.valueOf(arenaName) }.getOrDefault(ArenaId.SUNNY_PARK)
                    add(
                        MatchHistoryEntry(
                            blueName = obj.optString("blueName", "Blue"),
                            orangeName = obj.optString("orangeName", "Orange"),
                            blueScore = obj.optInt("blueScore", 0),
                            orangeScore = obj.optInt("orangeScore", 0),
                            winner = winner,
                            arena = arena,
                            timestampMs = obj.optLong("ts", 0L)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeHistory(list: List<MatchHistoryEntry>): String {
        val arr = JSONArray()
        for (item in list) {
            val obj = JSONObject()
            obj.put("blueName", item.blueName)
            obj.put("orangeName", item.orangeName)
            obj.put("blueScore", item.blueScore)
            obj.put("orangeScore", item.orangeScore)
            obj.put("winner", item.winner?.name ?: "DRAW")
            obj.put("arena", item.arena.name)
            obj.put("ts", item.timestampMs)
            arr.put(obj)
        }
        return arr.toString()
    }
}
