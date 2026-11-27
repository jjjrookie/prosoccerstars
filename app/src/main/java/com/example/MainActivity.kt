package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.AppScreen
import com.example.core.GameViewModel
import com.example.gameplay.GameMode
import com.example.rendering.ArenaGLSurfaceView
import com.example.ui.CustomizationScreen
import com.example.ui.GameHUD
import com.example.ui.MainMenuScreen
import com.example.ui.MatchSetupScreen
import com.example.ui.SettingsScreen
import com.example.ui.StadiumSelectScreen
import com.example.ui.StatisticsScreen
import com.example.ui.theme.SoccerStrikeTheme

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureImmersiveBars()

        setContent {
            SoccerStrikeTheme {
                SoccerStrikeApp(viewModel = viewModel)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        viewModel.onAppPause()
    }

    override fun onResume() {
        super.onResume()
        configureImmersiveBars()
        viewModel.onAppResume()
    }

    private fun configureImmersiveBars() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.navigationBars())
    }
}

@Composable
fun SoccerStrikeApp(viewModel: GameViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val setup by viewModel.persistedSetup.collectAsStateWithLifecycle()
    val stats by viewModel.statistics.collectAsStateWithLifecycle()
    val gameUi by viewModel.gameUiState.collectAsStateWithLifecycle()
    val setupMode by viewModel.setupMode.collectAsStateWithLifecycle()

    val glSurfaceView = remember {
        ArenaGLSurfaceView(context, viewModel.gameEngine).also { view ->
            viewModel.particleSystem = view.renderer3D.particleSystem
        }
    }

    LaunchedEffect(setup.settings) {
        glSurfaceView.updateSettings(setup.settings)
    }

    DisposableEffect(lifecycleOwner, glSurfaceView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> glSurfaceView.onResume()
                Lifecycle.Event.ON_PAUSE -> glSurfaceView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Persistent live OpenGL ES 3.0 3D Stadium Canvas
        AndroidView(
            factory = { glSurfaceView },
            modifier = Modifier.fillMaxSize()
        )

        // Screen Overlay Layer
        Crossfade(
            targetState = currentScreen,
            animationSpec = tween(durationMillis = 220),
            label = "screen_crossfade"
        ) { screen ->
            when (screen) {
                AppScreen.MAIN_MENU -> MainMenuScreen(
                    setup = setup,
                    onQuickPlay = { viewModel.startQuickMatch() },
                    onLocal2Player = { viewModel.openMatchSetup(GameMode.LOCAL_2P) },
                    onOpenCustomMatch = { viewModel.openMatchSetup(GameMode.CUSTOM_MATCH) },
                    onStartPractice = { viewModel.startPracticeMode() },
                    onStartTutorial = { viewModel.startTutorialMode() },
                    onNavigate = { viewModel.openScreen(it) }
                )

                AppScreen.MATCH_SETUP -> MatchSetupScreen(
                    mode = setupMode,
                    setup = setup,
                    onArenaChanged = { viewModel.selectArena(it) },
                    onStartMatch = { viewModel.launchMatch(it) },
                    onBack = { viewModel.returnToMainMenu() }
                )

                AppScreen.STADIUM_SELECT -> StadiumSelectScreen(
                    selectedArena = setup.selectedArena,
                    onSelectArena = { viewModel.selectArena(it) },
                    onPlayInArena = { viewModel.startQuickMatch() },
                    onBack = { viewModel.returnToMainMenu() }
                )

                AppScreen.GAMEPLAY -> GameHUD(
                    uiState = gameUi,
                    customization = setup.customization,
                    settings = setup.settings,
                    onPause = {
                        viewModel.playUiClick()
                        viewModel.gameEngine.pauseMatch()
                    },
                    onResume = {
                        viewModel.playUiClick()
                        viewModel.gameEngine.resumeMatch()
                    },
                    onRestart = {
                        viewModel.playUiClick()
                        viewModel.gameEngine.restartMatch()
                    },
                    onOpenSettings = {
                        viewModel.openScreen(AppScreen.SETTINGS)
                    },
                    onReturnMenu = { viewModel.returnToMainMenu() },
                    onUndoShot = {
                        viewModel.playUiClick()
                        viewModel.gameEngine.undoLastShot()
                    },
                    onResetBallPractice = {
                        viewModel.playUiClick()
                        viewModel.gameEngine.resetBallPractice()
                    },
                    onResetAllPractice = {
                        viewModel.playUiClick()
                        viewModel.gameEngine.resetAllPositionsPractice()
                    },
                    onCycleZoom = {
                        viewModel.playUiClick()
                        val nextZoom = when {
                            setup.settings.cameraZoom < 0.95f -> 1.0f
                            setup.settings.cameraZoom < 1.12f -> 1.18f
                            else -> 0.88f
                        }
                        viewModel.updateSettings(setup.settings.copy(cameraZoom = nextZoom))
                    },
                    onSkipTutorial = {
                        viewModel.playUiClick()
                        viewModel.gameEngine.skipTutorial()
                    },
                    onReplayTutorial = {
                        viewModel.playUiClick()
                        viewModel.gameEngine.replayTutorial()
                    }
                )

                AppScreen.CUSTOMIZATION -> CustomizationScreen(
                    config = setup.customization,
                    onUpdateConfig = { viewModel.updateCustomization(it) },
                    onBack = { viewModel.returnToMainMenu() }
                )

                AppScreen.SETTINGS -> SettingsScreen(
                    settings = setup.settings,
                    onUpdateSettings = { viewModel.updateSettings(it) },
                    onResetSettings = { viewModel.resetSettings() },
                    onBack = { viewModel.closeSettings() }
                )

                AppScreen.STATISTICS -> StatisticsScreen(
                    stats = stats,
                    onResetStats = { viewModel.resetStatistics() },
                    onBack = { viewModel.returnToMainMenu() }
                )
            }
        }
    }
}
