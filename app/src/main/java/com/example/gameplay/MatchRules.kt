package com.example.gameplay

import com.example.entities.ArenaId

enum class GameMode(val title: String, val subtitle: String) {
    QUICK_MATCH("Quick Match", "First to 5 goals • Classic setup"),
    LOCAL_2P("Local 2-Player", "Pass & play on the same screen"),
    CUSTOM_MATCH("Custom Match", "Customize rules, discs, speed & timer"),
    PRACTICE("Practice Mode", "Solo shooting, bank shots & drills"),
    TUTORIAL("Interactive Tutorial", "Learn aiming, power & defense")
}

data class MatchConfig(
    val mode: GameMode = GameMode.LOCAL_2P,
    val arena: ArenaId = ArenaId.SUNNY_PARK,
    val blueFormation: Formation = Formation.BALANCED_221,
    val orangeFormation: Formation = Formation.BALANCED_221,
    val winningScore: Int = 5,
    val matchDurationSeconds: Int = 0, // 0 = unlimited
    val turnTimerSeconds: Int = 15,    // 0 = off
    val discsPerTeam: Int = 5,
    val ballSpeedMultiplier: Float = 1.0f,
    val physicsIntensity: Float = 1.0f,
    val goldenGoalOvertime: Boolean = true,
    val allowUndo: Boolean = true
) {
    companion object {
        fun quickMatch(arena: ArenaId = ArenaId.SUNNY_PARK) = MatchConfig(
            mode = GameMode.QUICK_MATCH,
            arena = arena,
            winningScore = 5,
            matchDurationSeconds = 0,
            turnTimerSeconds = 15,
            discsPerTeam = 5,
            ballSpeedMultiplier = 1.0f,
            physicsIntensity = 1.0f,
            allowUndo = false
        )

        fun practice(arena: ArenaId = ArenaId.SUNNY_PARK) = MatchConfig(
            mode = GameMode.PRACTICE,
            arena = arena,
            winningScore = 99,
            matchDurationSeconds = 0,
            turnTimerSeconds = 0,
            discsPerTeam = 5,
            allowUndo = true
        )

        fun tutorial(arena: ArenaId = ArenaId.SUNNY_PARK) = MatchConfig(
            mode = GameMode.TUTORIAL,
            arena = arena,
            winningScore = 3,
            matchDurationSeconds = 0,
            turnTimerSeconds = 0,
            discsPerTeam = 3,
            allowUndo = true
        )
    }
}
