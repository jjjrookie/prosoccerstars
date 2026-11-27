package com.example.gameplay

import com.example.utils.GameConstants
import com.example.utils.MathUtils
import com.example.utils.Vec2

data class AimState(
    val selectedDiscId: String? = null,
    val discOrigin: Vec2 = Vec2.ZERO,
    val dragPoint: Vec2 = Vec2.ZERO,
    val launchDirection: Vec2 = Vec2.ZERO,
    val powerNormalized: Float = 0f,
    val isAimValid: Boolean = false,
    val trajectoryPoints: List<Vec2> = emptyList()
)

class ShotController {
    var aimState = AimState()
        private set

    fun beginAim(discId: String, discPos: Vec2, touchWorld: Vec2) {
        aimState = AimState(
            selectedDiscId = discId,
            discOrigin = discPos,
            dragPoint = touchWorld,
            launchDirection = Vec2.ZERO,
            powerNormalized = 0f,
            isAimValid = false,
            trajectoryPoints = emptyList()
        )
    }

    fun updateAim(
        touchWorld: Vec2,
        aimSensitivity: Float = 1.0f,
        powerSensitivity: Float = 1.0f
    ) {
        val discId = aimState.selectedDiscId ?: return
        val pullVector = (aimState.discOrigin - touchWorld) * aimSensitivity
        val pullDist = pullVector.length()

        if (pullDist < GameConstants.MIN_DRAG_WORLD) {
            aimState = aimState.copy(
                dragPoint = touchWorld,
                launchDirection = Vec2.ZERO,
                powerNormalized = 0f,
                isAimValid = false,
                trajectoryPoints = emptyList()
            )
            return
        }

        val maxDrag = (GameConstants.MAX_DRAG_WORLD / powerSensitivity.coerceIn(0.6f, 1.5f))
        val clampedDist = MathUtils.clamp(pullDist, GameConstants.MIN_DRAG_WORLD, maxDrag)
        val normalized = MathUtils.clamp(
            (clampedDist - GameConstants.MIN_DRAG_WORLD) / (maxDrag - GameConstants.MIN_DRAG_WORLD),
            0.04f,
            1.0f
        )
        // Smooth nonlinear curve so light passes feel precise while full pulls unleash full power
        val curvedPower = normalized * (0.65f + 0.35f * normalized)
        val dir = pullVector / pullDist

        aimState = aimState.copy(
            dragPoint = touchWorld,
            launchDirection = dir,
            powerNormalized = curvedPower,
            isAimValid = true
        )
    }

    fun setTrajectory(points: List<Vec2>) {
        aimState = aimState.copy(trajectoryPoints = points)
    }

    fun computeLaunchVelocity(): Vec2? {
        if (!aimState.isAimValid || aimState.selectedDiscId == null) return null
        val speed = MathUtils.lerp(
            GameConstants.MIN_SHOT_IMPULSE,
            GameConstants.MAX_SHOT_SPEED,
            aimState.powerNormalized
        )
        return aimState.launchDirection * speed
    }

    fun clear() {
        aimState = AimState()
    }
}
