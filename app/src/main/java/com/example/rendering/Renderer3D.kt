package com.example.rendering

import android.opengl.GLES30
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.core.GameEngine
import com.example.core.GamePhase
import com.example.core.GameSettings
import com.example.core.GraphicsQuality
import com.example.core.RenderSceneSnapshot
import com.example.entities.ArenaId
import com.example.entities.TeamSide
import com.example.utils.GameConstants
import com.example.utils.MathUtils
import com.example.utils.Vec2
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.sin

class Renderer3D(
    private val gameEngine: GameEngine
) : GLSurfaceView.Renderer {

    val camera3D = Camera3D()
    val particleSystem = ParticleSystem()
    private val shaders = ShaderManager()

    // Reusable 3D meshes
    private lateinit var skyQuad: GlMesh
    private lateinit var pitchMesh: GlMesh
    private lateinit var unitQuad: GlMesh
    private lateinit var boxMesh: GlMesh
    private lateinit var discMesh: GlMesh
    private lateinit var cylinderMesh: GlMesh
    private lateinit var sphereMesh: GlMesh
    private lateinit var goalNetMesh: GlMesh
    private lateinit var arrowMesh: GlMesh

    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)

    @Volatile
    var currentSettings: GameSettings = GameSettings()

    private var lastFrameNs = System.nanoTime()
    private var trailAccum = 0f

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES30.glClearColor(0.04f, 0.09f, 0.20f, 1.0f)
        GLES30.glEnable(GLES30.GL_DEPTH_TEST)
        GLES30.glEnable(GLES30.GL_CULL_FACE)
        GLES30.glEnable(GLES30.GL_BLEND)
        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA)

        shaders.init()

        skyQuad = MeshFactory.createFullscreenQuad().apply { upload() }
        pitchMesh = MeshFactory.createHorizontalQuad(GameConstants.APRON_HALF_LENGTH, GameConstants.APRON_HALF_WIDTH).apply { upload() }
        unitQuad = MeshFactory.createHorizontalQuad(0.5f, 0.5f).apply { upload() }
        boxMesh = MeshFactory.createBox(0.5f, 0.5f, 0.5f).apply { upload() }
        discMesh = MeshFactory.createBeveledDisc(GameConstants.DISC_RADIUS, GameConstants.DISC_HEIGHT, 38).apply { upload() }
        cylinderMesh = MeshFactory.createCylinder(0.5f, 1.0f, 18).apply { upload() }
        sphereMesh = MeshFactory.createSphere(GameConstants.BALL_RADIUS, 22, 34).apply { upload() }
        goalNetMesh = MeshFactory.createGoalNetMesh(
            GameConstants.GOAL_HALF_WIDTH,
            GameConstants.GOAL_DEPTH,
            GameConstants.GOAL_HEIGHT
        ).apply { upload() }
        arrowMesh = MeshFactory.createAimArrowMesh().apply { upload() }

        lastFrameNs = System.nanoTime()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES30.glViewport(0, 0, width, height)
        camera3D.setViewport(width, height)
    }

    override fun onDrawFrame(gl: GL10?) {
        val nowNs = System.nanoTime()
        val rawDt = (nowNs - lastFrameNs) / 1_000_000_000f
        lastFrameNs = nowNs
        val dt = rawDt.coerceIn(0.001f, 0.05f)

        // Advance simulation & particle state
        gameEngine.tick(dt)
        particleSystem.update(dt)

        val scene = gameEngine.getRenderSnapshot()
        val settings = currentSettings

        // Spawn disc speed trails if visual effects enabled
        if (settings.visualEffectsEnabled && !settings.reducedEffects &&
            scene.phase == GamePhase.PHYSICS_RUNNING
        ) {
            trailAccum += dt
            if (trailAccum >= 0.035f) {
                trailAccum = 0f
                val blueCol = scene.customization.bluePreset().accentFloatArray()
                val orangeCol = scene.customization.orangePreset().accentFloatArray()
                for (disc in scene.discs) {
                    if (disc.velocity.lengthSq() > 36f) {
                        particleSystem.spawnTrailPuff(
                            disc.position,
                            if (disc.team == TeamSide.BLUE) blueCol else orangeCol
                        )
                    }
                }
            }
        }

        camera3D.update(
            dt = dt,
            phase = scene.phase,
            ballPos = scene.ball.position,
            goalScorer = scene.lastGoalScorer,
            shakeAmount = scene.cameraShakeAmount,
            userZoom = settings.cameraZoom,
            userAngleDeg = settings.cameraAngleDeg,
            elapsedTime = scene.elapsedTime
        )

        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)

        // 1. Draw sky gradient background
        drawSkyBackdrop(scene.arena)

        // 2. Draw procedural 3D pitch & field markings
        drawPitch(scene)

        // 3. Draw raised stadium walls, bleachers, floodlights, corner flags, & arena props
        drawStadiumStructures(scene, settings.graphicsQuality)

        // 4. Draw soft ground shadows under discs & ball
        if (settings.shadowsEnabled) {
            drawShadows(scene)
        }

        // 5. Draw active turn / selection glowing rings
        drawSelectionIndicators(scene)

        // 6. Draw 3D soccer discs
        drawDiscs(scene)

        // 7. Draw 3D soccer ball
        drawBall(scene)

        // 8. Draw 3D goals (posts, crossbars, and translucent nets)
        drawGoals(scene.arena)

        // 9. Draw 3D aiming arrow & trajectory preview
        if (scene.phase == GamePhase.PLAYER_AIMING) {
            drawAimingOverlay(scene)
        }

        // 10. Draw 3D particles (sparks, trails, confetti)
        if (settings.visualEffectsEnabled) {
            drawParticles()
        }
    }

    private fun drawSkyBackdrop(arena: ArenaId) {
        GLES30.glDisable(GLES30.GL_DEPTH_TEST)
        shaders.skyShader.use()
        shaders.skyShader.setVec3("uTopColor", arena.skyTopColor)
        shaders.skyShader.setVec3("uBottomColor", arena.skyBottomColor)
        skyQuad.draw()
        GLES30.glEnable(GLES30.GL_DEPTH_TEST)
    }

    private fun drawPitch(scene: RenderSceneSnapshot) {
        val arena = scene.arena
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.multiplyMM(mvpMatrix, 0, camera3D.vpMatrix, 0, modelMatrix, 0)

        shaders.pitchShader.use()
        shaders.pitchShader.setMat4("uMVP", mvpMatrix)
        shaders.pitchShader.setMat4("uModel", modelMatrix)
        shaders.pitchShader.setVec3("uPitchColorA", arena.pitchColorA)
        shaders.pitchShader.setVec3("uPitchColorB", arena.pitchColorB)
        shaders.pitchShader.setVec3("uApronColor", arena.apronColor)
        shaders.pitchShader.setVec3("uLineColor", arena.lineColor)
        shaders.pitchShader.setVec3("uLightColor", arena.lightColor)
        shaders.pitchShader.setFloat("uPitchHalfL", GameConstants.PITCH_HALF_LENGTH)
        shaders.pitchShader.setFloat("uPitchHalfW", GameConstants.PITCH_HALF_WIDTH)
        shaders.pitchShader.setFloat("uGoalHalfW", GameConstants.GOAL_HALF_WIDTH)
        shaders.pitchShader.setFloat("uGoalDepth", GameConstants.GOAL_DEPTH)
        shaders.pitchShader.setFloat("uTime", scene.elapsedTime)
        pitchMesh.draw()
    }

    private fun drawStadiumStructures(scene: RenderSceneSnapshot, quality: GraphicsQuality) {
        val arena = scene.arena
        shaders.meshShader.use()
        shaders.meshShader.setVec3("uLightDir", 0.35f, 0.88f, 0.42f)
        shaders.meshShader.setVec3("uLightColor", arena.lightColor)
        shaders.meshShader.setVec3("uCameraPos", camera3D.eyePos.x, camera3D.eyePos.y, camera3D.eyePos.z)
        shaders.meshShader.setFloat("uShininess", 24f)
        shaders.meshShader.setFloat("uHitFlash", 0f)
        shaders.meshShader.setFloat("uSelectedGlow", 0f)
        shaders.meshShader.setInt("uPatternMode", 0)
        shaders.meshShader.setFloat("uAlpha", 1f)

        val wallThick = 0.28f
        val wallH = GameConstants.WALL_HEIGHT
        val halfL = GameConstants.PITCH_HALF_LENGTH
        val halfW = GameConstants.PITCH_HALF_WIDTH
        val goalHalfW = GameConstants.GOAL_HALF_WIDTH

        // Top & Bottom side boards
        drawScaledBox(0f, wallH * 0.5f, -halfW - wallThick * 0.5f, halfL * 2f + 0.56f, wallH, wallThick, arena.wallColor, arena.accentColor)
        drawScaledBox(0f, wallH * 0.5f, halfW + wallThick * 0.5f, halfL * 2f + 0.56f, wallH, wallThick, arena.wallColor, arena.accentColor)

        // Endline boards split cleanly around both goal mouths
        val segLen = halfW - goalHalfW
        val segCenterZ = goalHalfW + segLen * 0.5f
        for (xSign in listOf(-1f, 1f)) {
            val wx = xSign * (halfL + wallThick * 0.5f)
            drawScaledBox(wx, wallH * 0.5f, -segCenterZ, wallThick, wallH, segLen, arena.wallColor, arena.accentColor)
            drawScaledBox(wx, wallH * 0.5f, segCenterZ, wallThick, wallH, segLen, arena.wallColor, arena.accentColor)
        }

        // Corner flag poles + fluttering pennants
        val flagOffset = 0.14f
        for (xSign in listOf(-1f, 1f)) {
            for (zSign in listOf(-1f, 1f)) {
                val fx = xSign * (halfL - flagOffset)
                val fz = zSign * (halfW - flagOffset)
                drawScaledBox(fx, 0.42f, fz, 0.06f, 0.84f, 0.06f, arena.postColor, arena.accentColor)
                val flutter = sin(scene.elapsedTime * 5f + xSign + zSign) * 0.06f
                drawScaledBox(fx - xSign * 0.14f, 0.76f, fz + flutter, 0.28f, 0.16f, 0.04f, arena.accentColor, arena.accentColor)
            }
        }

        if (quality == GraphicsQuality.LOW) return

        // Outer stadium spectator tiers & floodlight towers
        val tierColor = floatArrayOf(
            arena.wallColor[0] * 0.55f,
            arena.wallColor[1] * 0.55f,
            arena.wallColor[2] * 0.65f
        )
        drawScaledBox(0f, 0.55f, -halfW - 1.55f, 20.5f, 1.1f, 1.3f, tierColor, arena.accentColor)
        drawScaledBox(0f, 1.15f, -halfW - 2.65f, 21.5f, 1.4f, 1.1f, arena.wallColor, arena.accentColor)

        // 4 Stadium Floodlight Towers at corners
        val lampPulse = 0.75f + 0.25f * sin(scene.elapsedTime * 2.2f)
        val lampColor = floatArrayOf(
            arena.lightColor[0] * lampPulse,
            arena.lightColor[1] * lampPulse,
            arena.lightColor[2] * lampPulse
        )
        for (xSign in listOf(-1f, 1f)) {
            for (zSign in listOf(-1f, 1f)) {
                val tx = xSign * (halfL + 1.6f)
                val tz = zSign * (halfW + 1.4f)
                drawScaledBox(tx, 1.9f, tz, 0.26f, 3.8f, 0.26f, tierColor, arena.accentColor)
                drawScaledBox(tx, 3.9f, tz, 1.05f, 0.48f, 0.48f, lampColor, arena.accentColor)
            }
        }

        // Arena-themed decorative props outside touchlines
        when (arena) {
            ArenaId.BEACH_ARENA -> {
                // Tropical palm trees
                val trunk = floatArrayOf(0.55f, 0.36f, 0.20f)
                val frond = floatArrayOf(0.14f, 0.72f, 0.34f)
                for (px in listOf(-6.5f, 0f, 6.5f)) {
                    drawScaledBox(px, 1.1f, -halfW - 1.05f, 0.24f, 2.2f, 0.24f, trunk, trunk)
                    drawScaledBox(px, 2.3f, -halfW - 1.05f, 1.45f, 0.32f, 1.45f, frond, frond)
                }
            }
            ArenaId.FROST_ARENA -> {
                // Glacial ice crystals
                val ice = floatArrayOf(0.58f, 0.90f, 1.0f)
                for (px in listOf(-6.0f, 6.0f)) {
                    drawScaledBox(px, 1.0f, -halfW - 1.15f, 0.55f, 2.0f, 0.55f, ice, arena.accentColor)
                }
            }
            ArenaId.NEON_STADIUM -> {
                // Glowing neon pylons
                for (px in listOf(-5.5f, 0f, 5.5f)) {
                    drawScaledBox(px, 1.2f, -halfW - 1.0f, 0.22f, 2.4f, 0.22f, arena.accentColor, arena.accentColor)
                }
            }
            else -> Unit
        }
    }

    private fun drawShadows(scene: RenderSceneSnapshot) {
        GLES30.glDepthMask(false)
        shaders.unlitShader.use()
        shaders.unlitShader.setInt("uShapeMode", 1)
        shaders.unlitShader.setVec4("uColor", 0.02f, 0.04f, 0.08f, 0.42f)

        for (disc in scene.discs) {
            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, disc.position.x + 0.08f, 0.014f, disc.position.y + 0.10f)
            Matrix.scaleM(modelMatrix, 0, disc.radius * 2.35f, 1f, disc.radius * 2.35f)
            Matrix.multiplyMM(mvpMatrix, 0, camera3D.vpMatrix, 0, modelMatrix, 0)
            shaders.unlitShader.setMat4("uMVP", mvpMatrix)
            unitQuad.draw()
        }

        // Ball shadow
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, scene.ball.position.x + 0.07f, 0.015f, scene.ball.position.y + 0.09f)
        Matrix.scaleM(modelMatrix, 0, scene.ball.radius * 2.3f, 1f, scene.ball.radius * 2.3f)
        Matrix.multiplyMM(mvpMatrix, 0, camera3D.vpMatrix, 0, modelMatrix, 0)
        shaders.unlitShader.setMat4("uMVP", mvpMatrix)
        unitQuad.draw()

        GLES30.glDepthMask(true)
    }

    private fun drawSelectionIndicators(scene: RenderSceneSnapshot) {
        if (scene.phase != GamePhase.READY && scene.phase != GamePhase.PLAYER_AIMING) return

        GLES30.glDepthMask(false)
        shaders.unlitShader.use()
        shaders.unlitShader.setInt("uShapeMode", 2)

        val pulse = 0.85f + 0.15f * sin(scene.elapsedTime * 6.5f)
        val teamColor = if (scene.activeTeam == TeamSide.BLUE) {
            scene.customization.bluePreset().accentFloatArray()
        } else {
            scene.customization.orangePreset().accentFloatArray()
        }

        for (disc in scene.discs) {
            val isSelected = disc.id == scene.aimState.selectedDiscId
            val isTurnOwner = disc.team == scene.activeTeam
            if (!isSelected && !isTurnOwner) continue

            val scale = if (isSelected) disc.radius * 2.95f else disc.radius * 2.45f * pulse
            val alpha = if (isSelected) 0.92f else 0.36f
            shaders.unlitShader.setVec4("uColor", teamColor[0], teamColor[1], teamColor[2], alpha)

            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, disc.position.x, 0.022f, disc.position.y)
            Matrix.scaleM(modelMatrix, 0, scale, 1f, scale)
            Matrix.multiplyMM(mvpMatrix, 0, camera3D.vpMatrix, 0, modelMatrix, 0)
            shaders.unlitShader.setMat4("uMVP", mvpMatrix)
            unitQuad.draw()
        }
        GLES30.glDepthMask(true)
    }

    private fun drawDiscs(scene: RenderSceneSnapshot) {
        val bluePreset = scene.customization.bluePreset()
        val orangePreset = scene.customization.orangePreset()
        val bluePattern = scene.customization.blueTeam.pattern.shaderIndex + 1
        val orangePattern = scene.customization.orangeTeam.pattern.shaderIndex + 1

        shaders.meshShader.use()
        shaders.meshShader.setVec3("uLightDir", 0.35f, 0.88f, 0.42f)
        shaders.meshShader.setVec3("uLightColor", scene.arena.lightColor)
        shaders.meshShader.setVec3("uCameraPos", camera3D.eyePos.x, camera3D.eyePos.y, camera3D.eyePos.z)
        shaders.meshShader.setFloat("uShininess", 52f)
        shaders.meshShader.setFloat("uAlpha", 1f)

        for (disc in scene.discs) {
            val isBlue = disc.team == TeamSide.BLUE
            val baseCol = if (isBlue) bluePreset.primaryFloatArray() else orangePreset.primaryFloatArray()
            val accentCol = if (isBlue) bluePreset.accentFloatArray() else orangePreset.accentFloatArray()
            val pattern = if (isBlue) bluePattern else orangePattern
            val isSelected = disc.id == scene.aimState.selectedDiscId

            val idleBob = if (scene.phase == GamePhase.MAIN_MENU) {
                sin(scene.elapsedTime * 2.2f + disc.index) * 0.03f
            } else 0f

            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, disc.position.x, GameConstants.DISC_HEIGHT * 0.5f + idleBob, disc.position.y)
            Matrix.rotateM(modelMatrix, 0, MathUtils.toDegrees(disc.rotationRad), 0f, 1f, 0f)
            Matrix.scaleM(modelMatrix, 0, disc.bounceScale, 1f, disc.bounceScale)
            Matrix.multiplyMM(mvpMatrix, 0, camera3D.vpMatrix, 0, modelMatrix, 0)

            shaders.meshShader.setMat4("uMVP", mvpMatrix)
            shaders.meshShader.setMat4("uModel", modelMatrix)
            shaders.meshShader.setVec3("uBaseColor", baseCol)
            shaders.meshShader.setVec3("uAccentColor", accentCol)
            shaders.meshShader.setFloat("uHitFlash", disc.hitFlash)
            shaders.meshShader.setFloat("uSelectedGlow", if (isSelected) 1.0f else 0f)
            shaders.meshShader.setInt("uPatternMode", pattern)
            discMesh.draw()
        }
    }

    private fun drawBall(scene: RenderSceneSnapshot) {
        val ball = scene.ball
        val skin = scene.ballSkin

        shaders.meshShader.use()
        shaders.meshShader.setVec3("uLightDir", 0.35f, 0.88f, 0.42f)
        shaders.meshShader.setVec3("uLightColor", scene.arena.lightColor)
        shaders.meshShader.setVec3("uCameraPos", camera3D.eyePos.x, camera3D.eyePos.y, camera3D.eyePos.z)
        shaders.meshShader.setFloat("uShininess", 64f)
        shaders.meshShader.setFloat("uHitFlash", ball.hitFlash)
        shaders.meshShader.setFloat("uSelectedGlow", 0f)
        shaders.meshShader.setInt("uPatternMode", 10)
        shaders.meshShader.setFloat("uAlpha", 1f)

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, ball.position.x, ball.radius + ball.heightOffset, ball.position.y)
        Matrix.rotateM(modelMatrix, 0, MathUtils.toDegrees(ball.rollZ), 0f, 0f, 1f)
        Matrix.rotateM(modelMatrix, 0, MathUtils.toDegrees(ball.rollX), 1f, 0f, 0f)
        Matrix.rotateM(modelMatrix, 0, MathUtils.toDegrees(ball.spinY), 0f, 1f, 0f)
        Matrix.multiplyMM(mvpMatrix, 0, camera3D.vpMatrix, 0, modelMatrix, 0)

        shaders.meshShader.setMat4("uMVP", mvpMatrix)
        shaders.meshShader.setMat4("uModel", modelMatrix)
        shaders.meshShader.setVec3("uBaseColor", skin.primaryColor)
        shaders.meshShader.setVec3("uAccentColor", skin.panelColor)
        sphereMesh.draw()
    }

    private fun drawGoals(arena: ArenaId) {
        val halfL = GameConstants.PITCH_HALF_LENGTH
        val goalHalfW = GameConstants.GOAL_HALF_WIDTH
        val goalH = GameConstants.GOAL_HEIGHT
        val postD = GameConstants.GOAL_POST_RADIUS * 2f

        shaders.meshShader.use()
        shaders.meshShader.setVec3("uLightDir", 0.35f, 0.88f, 0.42f)
        shaders.meshShader.setVec3("uLightColor", arena.lightColor)
        shaders.meshShader.setVec3("uCameraPos", camera3D.eyePos.x, camera3D.eyePos.y, camera3D.eyePos.z)
        shaders.meshShader.setFloat("uShininess", 48f)
        shaders.meshShader.setFloat("uHitFlash", 0f)
        shaders.meshShader.setFloat("uSelectedGlow", 0f)
        shaders.meshShader.setInt("uPatternMode", 0)
        shaders.meshShader.setFloat("uAlpha", 1f)

        for (xSign in listOf(-1f, 1f)) {
            val gx = xSign * halfL
            // Left & right upright posts
            drawScaledCylinder(gx, goalH * 0.5f, -goalHalfW, postD, goalH, postD, arena.postColor, arena.accentColor)
            drawScaledCylinder(gx, goalH * 0.5f, goalHalfW, postD, goalH, postD, arena.postColor, arena.accentColor)
            // Top crossbar
            drawScaledBox(gx, goalH, 0f, postD, postD, goalHalfW * 2f + postD, arena.postColor, arena.accentColor)
            // Back frame base & top support bars
            val backX = gx + xSign * GameConstants.GOAL_DEPTH
            drawScaledCylinder(backX, goalH * 0.5f, -goalHalfW, postD * 0.55f, goalH, postD * 0.55f, arena.postColor, arena.accentColor)
            drawScaledCylinder(backX, goalH * 0.5f, goalHalfW, postD * 0.55f, goalH, postD * 0.55f, arena.postColor, arena.accentColor)
            drawScaledBox(backX, goalH, 0f, postD * 0.55f, postD * 0.55f, goalHalfW * 2f, arena.postColor, arena.accentColor)
        }

        // Translucent 3D goal net meshes
        shaders.unlitShader.use()
        shaders.unlitShader.setInt("uShapeMode", 0)
        shaders.unlitShader.setVec4("uColor", 0.94f, 0.98f, 1.0f, 0.55f)
        GLES30.glLineWidth(2.2f)

        for (xSign in listOf(-1f, 1f)) {
            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, xSign * halfL, 0f, 0f)
            Matrix.scaleM(modelMatrix, 0, xSign, 1f, 1f)
            Matrix.multiplyMM(mvpMatrix, 0, camera3D.vpMatrix, 0, modelMatrix, 0)
            shaders.unlitShader.setMat4("uMVP", mvpMatrix)
            goalNetMesh.draw()
        }
    }

    private fun drawAimingOverlay(scene: RenderSceneSnapshot) {
        val aim = scene.aimState
        if (!aim.isAimValid) return

        val power = aim.powerNormalized
        val r = if (power < 0.5f) MathUtils.lerp(0.10f, 1.0f, power * 2f) else 1.0f
        val g = if (power < 0.5f) 0.92f else MathUtils.lerp(0.85f, 0.28f, (power - 0.5f) * 2f)
        val b = if (power < 0.5f) MathUtils.lerp(0.55f, 0.15f, power * 2f) else 0.18f

        GLES30.glDepthMask(false)
        GLES30.glDisable(GLES30.GL_CULL_FACE)
        shaders.unlitShader.use()
        shaders.unlitShader.setInt("uShapeMode", 0)

        // 1. Directional 3D Arrow
        val arrowLength = MathUtils.lerp(1.0f, 3.6f, power)
        val angleDeg = -MathUtils.toDegrees(MathUtils.angleOf(aim.launchDirection))

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, aim.discOrigin.x, 0.18f, aim.discOrigin.y)
        Matrix.rotateM(modelMatrix, 0, angleDeg, 0f, 1f, 0f)
        Matrix.scaleM(modelMatrix, 0, arrowLength, 1f, 1.0f + power * 0.35f)
        Matrix.multiplyMM(mvpMatrix, 0, camera3D.vpMatrix, 0, modelMatrix, 0)
        shaders.unlitShader.setMat4("uMVP", mvpMatrix)
        shaders.unlitShader.setVec4("uColor", r, g, b, 0.90f)
        arrowMesh.draw()

        // 2. Predicted trajectory preview dots
        if (scene.showTrajectoryPreview && aim.trajectoryPoints.size > 1) {
            shaders.unlitShader.setInt("uShapeMode", 1)
            val total = aim.trajectoryPoints.size
            for (i in 1 until total) {
                val pt = aim.trajectoryPoints[i]
                val fade = 1f - (i.toFloat() / total.toFloat())
                shaders.unlitShader.setVec4("uColor", 1f, 1f, 1f, 0.72f * fade)
                Matrix.setIdentityM(modelMatrix, 0)
                Matrix.translateM(modelMatrix, 0, pt.x, 0.16f, pt.y)
                Matrix.scaleM(modelMatrix, 0, 0.22f * (0.6f + 0.4f * fade), 1f, 0.22f * (0.6f + 0.4f * fade))
                Matrix.multiplyMM(mvpMatrix, 0, camera3D.vpMatrix, 0, modelMatrix, 0)
                shaders.unlitShader.setMat4("uMVP", mvpMatrix)
                unitQuad.draw()
            }
        }

        GLES30.glEnable(GLES30.GL_CULL_FACE)
        GLES30.glDepthMask(true)
    }

    private fun drawParticles() {
        GLES30.glDepthMask(false)
        shaders.unlitShader.use()
        shaders.unlitShader.setInt("uShapeMode", 0)

        particleSystem.forEachActive { p, alpha ->
            shaders.unlitShader.setVec4("uColor", p.color[0], p.color[1], p.color[2], alpha)
            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, p.pos.x, p.pos.y, p.pos.z)
            Matrix.scaleM(modelMatrix, 0, p.size, p.size, p.size)
            Matrix.multiplyMM(mvpMatrix, 0, camera3D.vpMatrix, 0, modelMatrix, 0)
            shaders.unlitShader.setMat4("uMVP", mvpMatrix)
            boxMesh.draw()
        }

        GLES30.glDepthMask(true)
    }

    private fun drawScaledBox(
        x: Float, y: Float, z: Float,
        sx: Float, sy: Float, sz: Float,
        baseColor: FloatArray,
        accentColor: FloatArray
    ) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, z)
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
        Matrix.multiplyMM(mvpMatrix, 0, camera3D.vpMatrix, 0, modelMatrix, 0)
        shaders.meshShader.setMat4("uMVP", mvpMatrix)
        shaders.meshShader.setMat4("uModel", modelMatrix)
        shaders.meshShader.setVec3("uBaseColor", baseColor)
        shaders.meshShader.setVec3("uAccentColor", accentColor)
        boxMesh.draw()
    }

    private fun drawScaledCylinder(
        x: Float, y: Float, z: Float,
        sx: Float, sy: Float, sz: Float,
        baseColor: FloatArray,
        accentColor: FloatArray
    ) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, z)
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
        Matrix.multiplyMM(mvpMatrix, 0, camera3D.vpMatrix, 0, modelMatrix, 0)
        shaders.meshShader.setMat4("uMVP", mvpMatrix)
        shaders.meshShader.setMat4("uModel", modelMatrix)
        shaders.meshShader.setVec3("uBaseColor", baseColor)
        shaders.meshShader.setVec3("uAccentColor", accentColor)
        cylinderMesh.draw()
    }
}
