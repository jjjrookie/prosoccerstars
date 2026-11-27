package com.example.core

import com.example.entities.ArenaId
import com.example.entities.BallSkin
import com.example.entities.CustomizationConfig
import com.example.entities.SoccerBall
import com.example.entities.SoccerDisc
import com.example.entities.TeamSide
import com.example.gameplay.AimState
import com.example.gameplay.GameMode
import com.example.gameplay.MatchConfig
import com.example.gameplay.TutorialStep
import com.example.utils.Vec2

enum class GamePhase {
    MAIN_MENU,
    MATCH_SETUP,
    READY,
    PLAYER_AIMING,
    PLAYER_SHOOTING,
    PHYSICS_RUNNING,
    GOAL_SCORED,
    TURN_SWITCHING,
    PAUSED,
    MATCH_FINISHED
}

data class MatchSnapshot(
    val discPositions: Map<String, Vec2>,
    val ballPosition: Vec2,
    val activeTeam: TeamSide
)

data class GameUiSnapshot(
    val phase: GamePhase = GamePhase.MAIN_MENU,
    val mode: GameMode = GameMode.LOCAL_2P,
    val arena: ArenaId = ArenaId.SUNNY_PARK,
    val blueScore: Int = 0,
    val orangeScore: Int = 0,
    val winningScore: Int = 5,
    val activeTeam: TeamSide = TeamSide.BLUE,
    val turnNumber: Int = 1,
    val remainingTurnTimeSec: Float = 0f,
    val turnTimerLimitSec: Int = 0,
    val remainingMatchTimeSec: Float = 0f,
    val hasMatchTimer: Boolean = false,
    val isGoldenGoal: Boolean = false,
    val aimPowerNormalized: Float = 0f,
    val isAimValid: Boolean = false,
    val selectedDiscId: String? = null,
    val lastGoalScorer: TeamSide? = null,
    val winner: TeamSide? = null,
    val isDraw: Boolean = false,
    val canUndo: Boolean = false,
    val showTurnBanner: Boolean = false,
    val tutorialStep: TutorialStep? = null,
    val tutorialCompleted: Boolean = false,
    val blueTeamName: String = "Blue Strikers",
    val orangeTeamName: String = "Coral Blazers"
)

data class RenderSceneSnapshot(
    val phase: GamePhase,
    val arena: ArenaId,
    val customization: CustomizationConfig,
    val ballSkin: BallSkin,
    val discs: List<SoccerDisc>,
    val ball: SoccerBall,
    val aimState: AimState,
    val activeTeam: TeamSide,
    val showTrajectoryPreview: Boolean,
    val cameraShakeAmount: Float,
    val goalCelebrationTimer: Float,
    val lastGoalScorer: TeamSide?,
    val elapsedTime: Float
)

sealed interface EngineFeedbackEvent {
    data class DiscSelected(val discId: String) : EngineFeedbackEvent
    data class ShotLaunched(val power: Float, val isPowerShot: Boolean) : EngineFeedbackEvent
    data class DiscCollided(val position: Vec2, val speed: Float) : EngineFeedbackEvent
    data class BallCollided(val position: Vec2, val speed: Float) : EngineFeedbackEvent
    data class WallCollided(val position: Vec2, val speed: Float) : EngineFeedbackEvent
    data class GoalScored(val scoringTeam: TeamSide) : EngineFeedbackEvent
    data class TurnChanged(val newTeam: TeamSide) : EngineFeedbackEvent
    data class MatchEnded(val winner: TeamSide?, val blueScore: Int, val orangeScore: Int) : EngineFeedbackEvent
    data class ShotTelemetry(val discDistance: Float, val shotSpeed: Float) : EngineFeedbackEvent
}
