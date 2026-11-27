package com.example.physics

object PhysicsConstants {
    const val FIXED_DT = 1f / 120f
    const val MAX_FRAME_DT = 0.05f
    const val SOLVER_ITERATIONS = 4

    // Restitution (bounciness)
    const val DISC_DISC_RESTITUTION = 0.86f
    const val DISC_BALL_RESTITUTION = 0.90f
    const val DISC_WALL_RESTITUTION = 0.78f
    const val BALL_WALL_RESTITUTION = 0.82f
    const val POST_RESTITUTION = 0.80f
    const val NET_RESTITUTION = 0.28f

    // Friction & Damping
    const val DISC_LINEAR_DAMPING = 2.35f
    const val DISC_COULOMB_FRICTION = 0.85f
    const val BALL_LINEAR_DAMPING = 1.05f
    const val BALL_COULOMB_FRICTION = 0.42f
    const val ANGULAR_DAMPING = 3.2f
    const val TANGENTIAL_FRICTION = 0.16f

    // Collision penetration tolerance
    const val PENETRATION_SLOP = 0.002f
    const val CORRECTION_PERCENT = 0.82f

    // Stability & turn completion thresholds
    const val REST_SPEED_THRESHOLD = 0.055f
    const val STABLE_DURATION_REQUIRED = 0.22f
    const val MAX_SIMULATION_DURATION = 8.5f
}
