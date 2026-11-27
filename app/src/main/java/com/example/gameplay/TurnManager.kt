package com.example.gameplay

import com.example.entities.TeamSide

class TurnManager {
    var activeTeam: TeamSide = TeamSide.BLUE
        private set

    var turnNumber: Int = 1
        private set

    var remainingTurnTimeSec: Float = 0f
        private set

    private var turnLimitSec: Int = 15

    fun reset(startingTeam: TeamSide = TeamSide.BLUE, turnTimerSeconds: Int) {
        activeTeam = startingTeam
        turnNumber = 1
        turnLimitSec = turnTimerSeconds
        remainingTurnTimeSec = turnTimerSeconds.toFloat()
    }

    fun switchTurn(isPracticeOrTutorial: Boolean = false) {
        if (!isPracticeOrTutorial) {
            activeTeam = activeTeam.opponent()
        }
        turnNumber++
        remainingTurnTimeSec = turnLimitSec.toFloat()
    }

    fun setActiveTeam(team: TeamSide) {
        activeTeam = team
        remainingTurnTimeSec = turnLimitSec.toFloat()
    }

    /**
     * Returns true if turn timer expired and should auto-switch.
     */
    fun tickTimer(dt: Float): Boolean {
        if (turnLimitSec <= 0) return false
        remainingTurnTimeSec = (remainingTurnTimeSec - dt).coerceAtLeast(0f)
        return remainingTurnTimeSec <= 0f
    }
}
