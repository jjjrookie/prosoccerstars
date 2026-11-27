package com.example.gameplay

import com.example.entities.TeamSide
import com.example.utils.GameConstants
import com.example.utils.Vec2
import kotlin.math.abs

object GoalDetector {
    /**
     * Checks if the ball has genuinely crossed the goal line inside the goal frame.
     * Returns the scoring TeamSide (BLUE scores in right goal +X, ORANGE scores in left goal -X),
     * or null if no goal has occurred.
     */
    fun checkGoal(ballPosition: Vec2, ballRadius: Float = GameConstants.BALL_RADIUS): TeamSide? {
        val inMouthZ = abs(ballPosition.y) < (GameConstants.GOAL_HALF_WIDTH - ballRadius * 0.1f)
        if (!inMouthZ) return null

        val thresholdX = GameConstants.PITCH_HALF_LENGTH + ballRadius * 0.45f
        return when {
            ballPosition.x > thresholdX -> TeamSide.BLUE
            ballPosition.x < -thresholdX -> TeamSide.ORANGE
            else -> null
        }
    }
}
