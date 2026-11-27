package com.example.utils

object GameConstants {
    // Tabletop field dimensions (world units: X = length, Z = width)
    const val PITCH_HALF_LENGTH = 9.0f
    const val PITCH_HALF_WIDTH = 5.4f
    const val GOAL_HALF_WIDTH = 1.85f
    const val GOAL_DEPTH = 1.15f
    const val GOAL_HEIGHT = 1.25f
    const val GOAL_POST_RADIUS = 0.13f

    // Physical body dimensions
    const val DISC_RADIUS = 0.56f
    const val DISC_HEIGHT = 0.28f
    const val DISC_MASS = 2.4f

    const val BALL_RADIUS = 0.36f
    const val BALL_MASS = 1.0f

    // Shot drag & power limits
    const val MIN_DRAG_WORLD = 0.35f
    const val MAX_DRAG_WORLD = 3.4f
    const val MIN_SHOT_IMPULSE = 3.6f
    const val MAX_SHOT_SPEED = 23.5f
    const val TOUCH_SELECT_RADIUS = 1.15f

    // Outer stadium apron
    const val APRON_HALF_LENGTH = 11.4f
    const val APRON_HALF_WIDTH = 7.4f
    const val WALL_HEIGHT = 0.65f
}
