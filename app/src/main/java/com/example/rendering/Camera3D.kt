package com.example.rendering

import android.opengl.Matrix
import com.example.core.GamePhase
import com.example.entities.TeamSide
import com.example.utils.GameConstants
import com.example.utils.MathUtils
import com.example.utils.Vec2
import com.example.utils.Vec3
import kotlin.math.cos
import kotlin.math.sin

class Camera3D {
    val viewMatrix = FloatArray(16)
    val projectionMatrix = FloatArray(16)
    val vpMatrix = FloatArray(16)
    private val invVpMatrix = FloatArray(16)

    var eyePos = Vec3(0f, 14f, 12f)
        private set
    private var lookTarget = Vec3(0f, 0f, 0f)
    private var currentZoom = 1.0f
    private var currentAngleDeg = 46f

    private var viewportWidth = 1920
    private var viewportHeight = 1080

    fun setViewport(width: Int, height: Int) {
        viewportWidth = width.coerceAtLeast(1)
        viewportHeight = height.coerceAtLeast(1)
        val aspect = viewportWidth.toFloat() / viewportHeight.toFloat()
        Matrix.perspectiveM(projectionMatrix, 0, 42f, aspect, 0.5f, 120f)
        recomputeMatrices()
    }

    fun update(
        dt: Float,
        phase: GamePhase,
        ballPos: Vec2,
        goalScorer: TeamSide?,
        shakeAmount: Float,
        userZoom: Float,
        userAngleDeg: Float,
        elapsedTime: Float
    ) {
        val targetZoom = when (phase) {
            GamePhase.GOAL_SCORED -> 1.24f
            GamePhase.MAIN_MENU -> 0.96f
            else -> userZoom
        }
        currentZoom = MathUtils.lerp(currentZoom, targetZoom, dt * 4.5f)
        currentAngleDeg = MathUtils.lerp(currentAngleDeg, userAngleDeg, dt * 5f)

        val desiredTarget = when (phase) {
            GamePhase.GOAL_SCORED -> {
                val goalX = if (goalScorer == TeamSide.BLUE) GameConstants.PITCH_HALF_LENGTH * 0.72f else -GameConstants.PITCH_HALF_LENGTH * 0.72f
                Vec3(goalX, 0.3f, 0f)
            }
            GamePhase.PHYSICS_RUNNING -> Vec3(ballPos.x * 0.22f, 0f, ballPos.y * 0.16f)
            GamePhase.MAIN_MENU -> Vec3(sin(elapsedTime * 0.25f) * 1.1f, 0.2f, cos(elapsedTime * 0.2f) * 0.5f)
            else -> Vec3(ballPos.x * 0.08f, 0f, ballPos.y * 0.06f)
        }

        lookTarget = Vec3(
            MathUtils.lerp(lookTarget.x, desiredTarget.x, dt * 4.5f),
            MathUtils.lerp(lookTarget.y, desiredTarget.y, dt * 4.5f),
            MathUtils.lerp(lookTarget.z, desiredTarget.z, dt * 4.5f)
        )

        val aspect = viewportWidth.toFloat() / viewportHeight.toFloat()
        val aspectComp = if (aspect < 1.65f) 1.65f / aspect else 1.0f
        val dist = (17.8f * aspectComp) / currentZoom.coerceIn(0.75f, 1.4f)
        val pitchRad = MathUtils.toRadians(currentAngleDeg.coerceIn(30f, 68f))
        val yawOffset = when (phase) {
            GamePhase.MAIN_MENU -> sin(elapsedTime * 0.22f) * 0.14f
            GamePhase.GOAL_SCORED -> if (goalScorer == TeamSide.BLUE) -0.18f else 0.18f
            else -> 0f
        }

        val horiz = dist * cos(pitchRad)
        val vert = dist * sin(pitchRad)
        val shakeX = if (shakeAmount > 0.005f) sin(elapsedTime * 68f) * shakeAmount else 0f
        val shakeZ = if (shakeAmount > 0.005f) cos(elapsedTime * 57f) * shakeAmount else 0f

        eyePos = Vec3(
            lookTarget.x + horiz * sin(yawOffset) + shakeX,
            vert,
            lookTarget.z + horiz * cos(yawOffset) + shakeZ
        )

        recomputeMatrices()
    }

    private fun recomputeMatrices() {
        Matrix.setLookAtM(
            viewMatrix, 0,
            eyePos.x, eyePos.y, eyePos.z,
            lookTarget.x, lookTarget.y, lookTarget.z,
            0f, 1f, 0f
        )
        Matrix.multiplyMM(vpMatrix, 0, projectionMatrix, 0, viewMatrix, 0)
        Matrix.invertM(invVpMatrix, 0, vpMatrix, 0)
    }

    /**
     * Converts screen touch pixel coordinates into a world point on the tabletop pitch plane (y = planeY).
     */
    fun screenToFieldWorld(screenX: Float, screenY: Float, planeY: Float = 0.14f): Vec2? {
        val ndcX = (2f * screenX / viewportWidth.toFloat()) - 1f
        val ndcY = 1f - (2f * screenY / viewportHeight.toFloat())

        val nearWorld = FloatArray(4)
        val farWorld = FloatArray(4)

        Matrix.multiplyMV(nearWorld, 0, invVpMatrix, 0, floatArrayOf(ndcX, ndcY, -1f, 1f), 0)
        Matrix.multiplyMV(farWorld, 0, invVpMatrix, 0, floatArrayOf(ndcX, ndcY, 1f, 1f), 0)

        if (kotlin.math.abs(nearWorld[3]) < 1e-6f || kotlin.math.abs(farWorld[3]) < 1e-6f) return null

        val nx = nearWorld[0] / nearWorld[3]
        val ny = nearWorld[1] / nearWorld[3]
        val nz = nearWorld[2] / nearWorld[3]

        val fx = farWorld[0] / farWorld[3]
        val fy = farWorld[1] / farWorld[3]
        val fz = farWorld[2] / farWorld[3]

        val dy = fy - ny
        if (kotlin.math.abs(dy) < 1e-5f) return null

        val t = (planeY - ny) / dy
        if (t < 0f) return null

        val wx = nx + (fx - nx) * t
        val wz = nz + (fz - nz) * t
        return Vec2(wx, wz)
    }
}
