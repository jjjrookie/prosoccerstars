package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.core.AppScreen
import com.example.core.GameSettings
import com.example.core.PersistedSetup
import com.example.data.GameStatistics
import com.example.entities.ArenaId
import com.example.gameplay.GameMode
import com.example.ui.MainMenuScreen
import com.example.ui.SettingsScreen
import com.example.ui.StadiumSelectScreen
import com.example.ui.StatisticsScreen
import com.example.ui.theme.SoccerStrikeTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Soccer Strike 3D", appName)
    }

    @Test
    fun `main menu displays primary actions and triggers navigation`() {
        var navigatedTo: AppScreen? = null
        var quickPlayClicked = false

        composeRule.setContent {
            SoccerStrikeTheme {
                MainMenuScreen(
                    setup = PersistedSetup(),
                    onQuickPlay = { quickPlayClicked = true },
                    onLocal2Player = {},
                    onOpenCustomMatch = {},
                    onStartPractice = {},
                    onStartTutorial = {},
                    onNavigate = { navigatedTo = it }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("play_quick_button").assertIsDisplayed().performClick()
        assertTrue(quickPlayClicked)

        composeRule.onNodeWithTag("settings_button").assertIsDisplayed().performClick()
        assertEquals(AppScreen.SETTINGS, navigatedTo)
    }

    @Test
    fun `stadium select updates selected arena`() {
        var selected: ArenaId? = null
        composeRule.setContent {
            SoccerStrikeTheme {
                StadiumSelectScreen(
                    selectedArena = ArenaId.SUNNY_PARK,
                    onSelectArena = { selected = it },
                    onPlayInArena = {},
                    onBack = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("arena_card_neon_stadium").performClick()
        assertEquals(ArenaId.NEON_STADIUM, selected)
    }

    @Test
    fun `settings screen switches tabs and toggles mute`() {
        var updated: GameSettings? = null
        composeRule.setContent {
            SoccerStrikeTheme {
                SettingsScreen(
                    settings = GameSettings(),
                    onUpdateSettings = { updated = it },
                    onResetSettings = {},
                    onBack = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("switch_mute").performClick()
        assertEquals(true, updated?.isMuted)

        composeRule.onNodeWithTag("settings_tab_display").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Graphics Quality").assertIsDisplayed()
    }

    @Test
    fun `statistics screen renders career metrics`() {
        composeRule.setContent {
            SoccerStrikeTheme {
                StatisticsScreen(
                    stats = GameStatistics(totalMatches = 12, blueWins = 7, orangeWins = 4, draws = 1, totalGoals = 48),
                    onResetStats = {},
                    onBack = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("12").assertIsDisplayed()
        composeRule.onNodeWithText("48").assertIsDisplayed()
    }
}
