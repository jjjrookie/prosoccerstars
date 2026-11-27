package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.AppLanguage
import com.example.core.GameSettings
import com.example.core.GraphicsQuality
import com.example.core.PersistedSetup
import com.example.core.TargetFps
import com.example.entities.ArenaId
import com.example.entities.BallSkin
import com.example.entities.CustomizationConfig
import com.example.entities.DiscPattern
import com.example.entities.TeamCustomization
import com.example.entities.TeamEmblem
import com.example.gameplay.Formation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "soccer_strike_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val MASTER_VOLUME = floatPreferencesKey("master_volume")
        val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        val SFX_VOLUME = floatPreferencesKey("sfx_volume")
        val IS_MUTED = booleanPreferencesKey("is_muted")

        val AIM_SENSITIVITY = floatPreferencesKey("aim_sensitivity")
        val POWER_SENSITIVITY = floatPreferencesKey("power_sensitivity")
        val CAMERA_ZOOM = floatPreferencesKey("camera_zoom")
        val CAMERA_ANGLE = floatPreferencesKey("camera_angle")
        val TRAJECTORY_PREVIEW = booleanPreferencesKey("trajectory_preview")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val REDUCED_EFFECTS = booleanPreferencesKey("reduced_effects")
        val REDUCED_SHAKE = booleanPreferencesKey("reduced_shake")

        val GRAPHICS_QUALITY = stringPreferencesKey("graphics_quality")
        val SHADOWS_ENABLED = booleanPreferencesKey("shadows_enabled")
        val VISUAL_EFFECTS = booleanPreferencesKey("visual_effects")
        val TARGET_FPS = stringPreferencesKey("target_fps")

        val LANGUAGE = stringPreferencesKey("language")
        val TUTORIAL_DONE = booleanPreferencesKey("tutorial_done")

        val BLUE_NAME = stringPreferencesKey("blue_name")
        val BLUE_PRESET = stringPreferencesKey("blue_preset")
        val BLUE_PATTERN = stringPreferencesKey("blue_pattern")
        val BLUE_EMBLEM = stringPreferencesKey("blue_emblem")

        val ORANGE_NAME = stringPreferencesKey("orange_name")
        val ORANGE_PRESET = stringPreferencesKey("orange_preset")
        val ORANGE_PATTERN = stringPreferencesKey("orange_pattern")
        val ORANGE_EMBLEM = stringPreferencesKey("orange_emblem")

        val BALL_SKIN = stringPreferencesKey("ball_skin")
        val SELECTED_ARENA = stringPreferencesKey("selected_arena")
        val BLUE_FORMATION = stringPreferencesKey("blue_formation")
        val ORANGE_FORMATION = stringPreferencesKey("orange_formation")
    }

    val persistedSetupFlow: Flow<PersistedSetup> = context.settingsDataStore.data
        .catch { ex ->
            if (ex is IOException) emit(emptyPreferences()) else emit(emptyPreferences())
        }
        .map { prefs ->
            val settings = GameSettings(
                masterVolume = (prefs[Keys.MASTER_VOLUME] ?: 0.85f).coerceIn(0f, 1f),
                musicVolume = (prefs[Keys.MUSIC_VOLUME] ?: 0.45f).coerceIn(0f, 1f),
                sfxVolume = (prefs[Keys.SFX_VOLUME] ?: 0.90f).coerceIn(0f, 1f),
                isMuted = prefs[Keys.IS_MUTED] ?: false,
                aimSensitivity = (prefs[Keys.AIM_SENSITIVITY] ?: 1.0f).coerceIn(0.6f, 1.5f),
                powerSensitivity = (prefs[Keys.POWER_SENSITIVITY] ?: 1.0f).coerceIn(0.6f, 1.5f),
                cameraZoom = (prefs[Keys.CAMERA_ZOOM] ?: 1.0f).coerceIn(0.82f, 1.22f),
                cameraAngleDeg = (prefs[Keys.CAMERA_ANGLE] ?: 46f).coerceIn(32f, 64f),
                showTrajectoryPreview = prefs[Keys.TRAJECTORY_PREVIEW] ?: true,
                hapticFeedbackEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
                reducedEffects = prefs[Keys.REDUCED_EFFECTS] ?: false,
                reducedCameraShake = prefs[Keys.REDUCED_SHAKE] ?: false,
                graphicsQuality = safeEnum(prefs[Keys.GRAPHICS_QUALITY], GraphicsQuality.HIGH),
                shadowsEnabled = prefs[Keys.SHADOWS_ENABLED] ?: true,
                visualEffectsEnabled = prefs[Keys.VISUAL_EFFECTS] ?: true,
                targetFps = safeEnum(prefs[Keys.TARGET_FPS], TargetFps.FPS_60),
                language = safeEnum(prefs[Keys.LANGUAGE], AppLanguage.ENGLISH),
                tutorialCompleted = prefs[Keys.TUTORIAL_DONE] ?: false
            )
            val arena = safeEnum(prefs[Keys.SELECTED_ARENA], ArenaId.SUNNY_PARK)
            val customization = CustomizationConfig(
                blueTeam = TeamCustomization(
                    name = (prefs[Keys.BLUE_NAME] ?: "Blue Strikers").ifBlank { "Blue Strikers" },
                    colorPresetId = prefs[Keys.BLUE_PRESET] ?: "electric_blue",
                    pattern = safeEnum(prefs[Keys.BLUE_PATTERN], DiscPattern.RING),
                    emblem = safeEnum(prefs[Keys.BLUE_EMBLEM], TeamEmblem.SHIELD)
                ),
                orangeTeam = TeamCustomization(
                    name = (prefs[Keys.ORANGE_NAME] ?: "Coral Blazers").ifBlank { "Coral Blazers" },
                    colorPresetId = prefs[Keys.ORANGE_PRESET] ?: "coral_orange",
                    pattern = safeEnum(prefs[Keys.ORANGE_PATTERN], DiscPattern.STAR),
                    emblem = safeEnum(prefs[Keys.ORANGE_EMBLEM], TeamEmblem.FLAME)
                ),
                ballSkin = safeEnum(prefs[Keys.BALL_SKIN], BallSkin.CLASSIC),
                selectedArena = arena
            )
            PersistedSetup(
                settings = settings,
                customization = customization,
                blueFormation = safeEnum(prefs[Keys.BLUE_FORMATION], Formation.BALANCED_221),
                orangeFormation = safeEnum(prefs[Keys.ORANGE_FORMATION], Formation.BALANCED_221),
                selectedArena = arena
            )
        }

    suspend fun updateSettings(settings: GameSettings) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.MASTER_VOLUME] = settings.masterVolume
            prefs[Keys.MUSIC_VOLUME] = settings.musicVolume
            prefs[Keys.SFX_VOLUME] = settings.sfxVolume
            prefs[Keys.IS_MUTED] = settings.isMuted
            prefs[Keys.AIM_SENSITIVITY] = settings.aimSensitivity
            prefs[Keys.POWER_SENSITIVITY] = settings.powerSensitivity
            prefs[Keys.CAMERA_ZOOM] = settings.cameraZoom
            prefs[Keys.CAMERA_ANGLE] = settings.cameraAngleDeg
            prefs[Keys.TRAJECTORY_PREVIEW] = settings.showTrajectoryPreview
            prefs[Keys.HAPTIC_ENABLED] = settings.hapticFeedbackEnabled
            prefs[Keys.REDUCED_EFFECTS] = settings.reducedEffects
            prefs[Keys.REDUCED_SHAKE] = settings.reducedCameraShake
            prefs[Keys.GRAPHICS_QUALITY] = settings.graphicsQuality.name
            prefs[Keys.SHADOWS_ENABLED] = settings.shadowsEnabled
            prefs[Keys.VISUAL_EFFECTS] = settings.visualEffectsEnabled
            prefs[Keys.TARGET_FPS] = settings.targetFps.name
            prefs[Keys.LANGUAGE] = settings.language.name
            prefs[Keys.TUTORIAL_DONE] = settings.tutorialCompleted
        }
    }

    suspend fun updateCustomization(config: CustomizationConfig) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.BLUE_NAME] = config.blueTeam.name
            prefs[Keys.BLUE_PRESET] = config.blueTeam.colorPresetId
            prefs[Keys.BLUE_PATTERN] = config.blueTeam.pattern.name
            prefs[Keys.BLUE_EMBLEM] = config.blueTeam.emblem.name
            prefs[Keys.ORANGE_NAME] = config.orangeTeam.name
            prefs[Keys.ORANGE_PRESET] = config.orangeTeam.colorPresetId
            prefs[Keys.ORANGE_PATTERN] = config.orangeTeam.pattern.name
            prefs[Keys.ORANGE_EMBLEM] = config.orangeTeam.emblem.name
            prefs[Keys.BALL_SKIN] = config.ballSkin.name
            prefs[Keys.SELECTED_ARENA] = config.selectedArena.name
        }
    }

    suspend fun updateFormations(blue: Formation, orange: Formation) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.BLUE_FORMATION] = blue.name
            prefs[Keys.ORANGE_FORMATION] = orange.name
        }
    }

    suspend fun updateSelectedArena(arena: ArenaId) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.SELECTED_ARENA] = arena.name
        }
    }

    suspend fun resetSettingsToDefaults() {
        updateSettings(GameSettings())
    }

    private inline fun <reified T : Enum<T>> safeEnum(raw: String?, fallback: T): T {
        if (raw.isNullOrBlank()) return fallback
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(fallback)
    }
}
