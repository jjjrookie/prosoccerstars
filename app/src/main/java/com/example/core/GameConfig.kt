package com.example.core

import com.example.entities.ArenaId
import com.example.entities.CustomizationConfig
import com.example.gameplay.Formation

enum class GraphicsQuality(val label: String) {
    LOW("Standard"),
    MEDIUM("Balanced"),
    HIGH("Ultra 3D")
}

enum class TargetFps(val fps: Int, val label: String) {
    FPS_30(30, "30 FPS (Battery)"),
    FPS_60(60, "60 FPS (Smooth)")
}

enum class AppLanguage(val code: String, val label: String) {
    ENGLISH("en", "English"),
    SPANISH("es", "Español"),
    PORTUGUESE("pt", "Português"),
    FRENCH("fr", "Français")
}

data class GameSettings(
    // Audio
    val masterVolume: Float = 0.85f,
    val musicVolume: Float = 0.45f,
    val sfxVolume: Float = 0.90f,
    val isMuted: Boolean = false,
    // Gameplay
    val aimSensitivity: Float = 1.0f,
    val powerSensitivity: Float = 1.0f,
    val cameraZoom: Float = 1.0f,
    val cameraAngleDeg: Float = 46f,
    val showTrajectoryPreview: Boolean = true,
    val hapticFeedbackEnabled: Boolean = true,
    val reducedEffects: Boolean = false,
    val reducedCameraShake: Boolean = false,
    // Display
    val graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
    val shadowsEnabled: Boolean = true,
    val visualEffectsEnabled: Boolean = true,
    val targetFps: TargetFps = TargetFps.FPS_60,
    // General
    val language: AppLanguage = AppLanguage.ENGLISH,
    val tutorialCompleted: Boolean = false
)

data class PersistedSetup(
    val settings: GameSettings = GameSettings(),
    val customization: CustomizationConfig = CustomizationConfig(),
    val blueFormation: Formation = Formation.BALANCED_221,
    val orangeFormation: Formation = Formation.BALANCED_221,
    val selectedArena: ArenaId = ArenaId.SUNNY_PARK
)
