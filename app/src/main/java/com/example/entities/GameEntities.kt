package com.example.entities

import com.example.utils.GameConstants
import com.example.utils.Vec2

data class SoccerDisc(
    val id: String,
    val team: TeamSide,
    val index: Int,
    var position: Vec2,
    var velocity: Vec2 = Vec2.ZERO,
    var radius: Float = GameConstants.DISC_RADIUS,
    var mass: Float = GameConstants.DISC_MASS,
    var rotationRad: Float = 0f,
    var angularVelocity: Float = 0f,
    var hitFlash: Float = 0f,
    var bounceScale: Float = 1f
)

data class SoccerBall(
    var position: Vec2 = Vec2.ZERO,
    var velocity: Vec2 = Vec2.ZERO,
    var radius: Float = GameConstants.BALL_RADIUS,
    var mass: Float = GameConstants.BALL_MASS,
    var heightOffset: Float = 0f,
    var verticalVelocity: Float = 0f,
    // Accumulated 3D roll orientation matrix (3x3 row-major) or Euler spin
    var rollX: Float = 0f,
    var rollZ: Float = 0f,
    var spinY: Float = 0f,
    var hitFlash: Float = 0f
)

data class Goal(
    val defendingTeam: TeamSide,
    val centerX: Float,
    val halfWidth: Float = GameConstants.GOAL_HALF_WIDTH,
    val depth: Float = GameConstants.GOAL_DEPTH
)
