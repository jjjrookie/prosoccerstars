package com.example.core

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioManager
import com.example.audio.HapticManager
import com.example.audio.SoundEffect
import com.example.data.GameStatistics
import com.example.data.MatchHistoryEntry
import com.example.data.PreferencesRepository
import com.example.data.StatisticsRepository
import com.example.entities.ArenaId
import com.example.entities.CustomizationConfig
import com.example.entities.TeamSide
import com.example.gameplay.Formation
import com.example.gameplay.GameMode
import com.example.gameplay.MatchConfig
import com.example.rendering.ParticleSystem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppScreen {
    MAIN_MENU,
    MATCH_SETUP,
    STADIUM_SELECT,
    GAMEPLAY,
    CUSTOMIZATION,
    SETTINGS,
    STATISTICS
}

class GameViewModel(application: Application) : AndroidViewModel(application) {
    val gameEngine = GameEngine()
    val audioManager = AudioManager(application)
    val hapticManager = HapticManager(application)

    private val prefsRepo = PreferencesRepository(application)
    private val statsRepo = StatisticsRepository(application)

    var particleSystem: ParticleSystem? = null

    private val _currentScreen = MutableStateFlow(AppScreen.MAIN_MENU)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _previousScreenForSettings = MutableStateFlow(AppScreen.MAIN_MENU)

    private val _setupMode = MutableStateFlow(GameMode.LOCAL_2P)
    val setupMode: StateFlow<GameMode> = _setupMode.asStateFlow()

    val persistedSetup: StateFlow<PersistedSetup> = prefsRepo.persistedSetupFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, PersistedSetup())

    val statistics: StateFlow<GameStatistics> = statsRepo.statisticsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, GameStatistics())

    val gameUiState: StateFlow<GameUiSnapshot> = gameEngine.uiState

    init {
        viewModelScope.launch {
            prefsRepo.persistedSetupFlow.collect { setup ->
                gameEngine.updateSettings(setup.settings)
                gameEngine.updateCustomization(setup.customization)
                audioManager.updateSettings(setup.settings)
                hapticManager.enabled = setup.settings.hapticFeedbackEnabled
            }
        }

        gameEngine.onFeedbackListener = { event ->
            handleFeedbackEvent(event)
        }
    }

    private fun handleFeedbackEvent(event: EngineFeedbackEvent) {
        val setup = persistedSetup.value
        val s = setup.settings
        val custom = setup.customization

        when (event) {
            is EngineFeedbackEvent.DiscSelected -> {
                audioManager.play(SoundEffect.DISC_SELECT)
                hapticManager.lightTap()
            }
            is EngineFeedbackEvent.ShotLaunched -> {
                if (event.isPowerShot) {
                    audioManager.play(SoundEffect.POWER_SHOT, 1.0f)
                    hapticManager.mediumImpact()
                } else {
                    audioManager.play(SoundEffect.DISC_SLIDE, 0.7f + 0.3f * event.power)
                    hapticManager.lightTap()
                }
            }
            is EngineFeedbackEvent.DiscCollided -> {
                val scale = (event.speed / 12f).coerceIn(0.25f, 1.0f)
                audioManager.play(SoundEffect.DISC_COLLISION, scale, 0.92f + scale * 0.16f)
                if (event.speed > 7f) hapticManager.lightTap()
                if (s.visualEffectsEnabled && !s.reducedEffects) {
                    particleSystem?.spawnBurst(
                        event.position,
                        floatArrayOf(1.0f, 0.86f, 0.25f),
                        count = if (event.speed > 8f) 14 else 7
                    )
                }
            }
            is EngineFeedbackEvent.BallCollided -> {
                val scale = (event.speed / 11f).coerceIn(0.3f, 1.0f)
                audioManager.play(SoundEffect.BALL_COLLISION, scale)
                if (event.speed > 6f) hapticManager.mediumImpact()
                if (s.visualEffectsEnabled && !s.reducedEffects) {
                    particleSystem?.spawnBurst(
                        event.position,
                        floatArrayOf(1.0f, 1.0f, 1.0f),
                        count = 10,
                        speed = 3.6f
                    )
                }
            }
            is EngineFeedbackEvent.WallCollided -> {
                val scale = (event.speed / 12f).coerceIn(0.2f, 0.85f)
                audioManager.play(SoundEffect.WALL_PING, scale)
                if (s.visualEffectsEnabled && !s.reducedEffects && event.speed > 4f) {
                    particleSystem?.spawnBurst(
                        event.position,
                        setup.selectedArena.accentColor,
                        count = 6,
                        speed = 2.8f,
                        life = 0.3f
                    )
                }
            }
            is EngineFeedbackEvent.GoalScored -> {
                audioManager.play(SoundEffect.GOAL_CHEER)
                hapticManager.heavyGoal()
                if (s.visualEffectsEnabled) {
                    particleSystem?.spawnGoalConfetti(
                        event.scoringTeam,
                        custom.bluePreset().primaryFloatArray(),
                        custom.orangePreset().primaryFloatArray()
                    )
                }
            }
            is EngineFeedbackEvent.TurnChanged -> {
                audioManager.play(SoundEffect.TURN_CHANGE, 0.7f)
            }
            is EngineFeedbackEvent.MatchEnded -> {
                if (event.winner != null) {
                    audioManager.play(SoundEffect.VICTORY)
                    hapticManager.heavyGoal()
                } else {
                    audioManager.play(SoundEffect.DEFEAT)
                }
                val ui = gameEngine.uiState.value
                if (ui.mode != GameMode.PRACTICE && ui.mode != GameMode.TUTORIAL) {
                    viewModelScope.launch {
                        statsRepo.recordMatchResult(
                            MatchHistoryEntry(
                                blueName = custom.blueTeam.name,
                                orangeName = custom.orangeTeam.name,
                                blueScore = event.blueScore,
                                orangeScore = event.orangeScore,
                                winner = event.winner,
                                arena = ui.arena,
                                timestampMs = System.currentTimeMillis()
                            )
                        )
                    }
                } else if (ui.mode == GameMode.TUTORIAL) {
                    viewModelScope.launch {
                        prefsRepo.updateSettings(s.copy(tutorialCompleted = true))
                    }
                }
            }
            is EngineFeedbackEvent.ShotTelemetry -> {
                viewModelScope.launch {
                    statsRepo.recordShotTelemetry(event.discDistance, event.shotSpeed)
                }
            }
        }
    }

    fun playUiClick() {
        audioManager.play(SoundEffect.UI_CLICK)
    }

    fun startQuickMatch() {
        playUiClick()
        val setup = persistedSetup.value
        val config = MatchConfig.quickMatch(setup.selectedArena).copy(
            blueFormation = setup.blueFormation,
            orangeFormation = setup.orangeFormation
        )
        launchMatch(config)
    }

    fun openMatchSetup(mode: GameMode) {
        playUiClick()
        _setupMode.value = mode
        gameEngine.enterMatchSetup()
        _currentScreen.value = AppScreen.MATCH_SETUP
    }

    fun startPracticeMode() {
        playUiClick()
        val setup = persistedSetup.value
        launchMatch(MatchConfig.practice(setup.selectedArena))
    }

    fun startTutorialMode() {
        playUiClick()
        val setup = persistedSetup.value
        launchMatch(MatchConfig.tutorial(setup.selectedArena))
    }

    fun launchMatch(config: MatchConfig) {
        particleSystem?.clear()
        viewModelScope.launch {
            prefsRepo.updateSelectedArena(config.arena)
            prefsRepo.updateFormations(config.blueFormation, config.orangeFormation)
        }
        gameEngine.startMatch(config)
        audioManager.play(SoundEffect.WHISTLE)
        _currentScreen.value = AppScreen.GAMEPLAY
    }

    fun openScreen(screen: AppScreen) {
        playUiClick()
        if (screen == AppScreen.SETTINGS) {
            _previousScreenForSettings.value = _currentScreen.value
        }
        _currentScreen.value = screen
    }

    fun closeSettings() {
        playUiClick()
        val backTarget = _previousScreenForSettings.value
        _currentScreen.value = backTarget
    }

    fun returnToMainMenu() {
        playUiClick()
        particleSystem?.clear()
        gameEngine.enterMainMenu()
        _currentScreen.value = AppScreen.MAIN_MENU
    }

    fun updateSettings(settings: GameSettings) {
        viewModelScope.launch { prefsRepo.updateSettings(settings) }
    }

    fun resetSettings() {
        playUiClick()
        viewModelScope.launch { prefsRepo.resetSettingsToDefaults() }
    }

    fun updateCustomization(config: CustomizationConfig) {
        viewModelScope.launch { prefsRepo.updateCustomization(config) }
    }

    fun selectArena(arena: ArenaId) {
        playUiClick()
        viewModelScope.launch { prefsRepo.updateSelectedArena(arena) }
    }

    fun updateFormations(blue: Formation, orange: Formation) {
        viewModelScope.launch { prefsRepo.updateFormations(blue, orange) }
    }

    fun resetStatistics() {
        playUiClick()
        viewModelScope.launch { statsRepo.resetStatistics() }
    }

    fun onAppPause() {
        audioManager.onPause()
        if (_currentScreen.value == AppScreen.GAMEPLAY) {
            gameEngine.pauseMatch()
        }
    }

    fun onAppResume() {
        audioManager.onResume()
    }

    override fun onCleared() {
        super.onCleared()
        audioManager.release()
    }
}
