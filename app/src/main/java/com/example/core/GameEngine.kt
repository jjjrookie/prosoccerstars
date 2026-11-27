package com.example.core

import com.example.entities.ArenaId
import com.example.entities.CustomizationConfig
import com.example.entities.SoccerBall
import com.example.entities.SoccerDisc
import com.example.entities.TeamSide
import com.example.gameplay.GameMode
import com.example.gameplay.GoalDetector
import com.example.gameplay.MatchConfig
import com.example.gameplay.ShotController
import com.example.gameplay.TurnManager
import com.example.gameplay.TutorialStep
import com.example.physics.BodyKind
import com.example.physics.CircleCollider
import com.example.physics.PhysicsBody
import com.example.physics.PhysicsEvent
import com.example.physics.PhysicsWorld
import com.example.utils.GameConstants
import com.example.utils.Vec2
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class GameEngine {
    private val lock = Any()
    private val physicsWorld = PhysicsWorld()
    private val turnManager = TurnManager()
    private val shotController = ShotController()

    private var phase: GamePhase = GamePhase.MAIN_MENU
    private var phaseBeforePause: GamePhase = GamePhase.READY

    private var matchConfig: MatchConfig = MatchConfig()
    private var settings: GameSettings = GameSettings()
    private var customization: CustomizationConfig = CustomizationConfig()

    private val discs = mutableListOf<SoccerDisc>()
    private val ball = SoccerBall()

    private var blueScore = 0
    private var orangeScore = 0
    private var remainingMatchTimeSec = 0f
    private var isGoldenGoal = false

    private var goalCelebrationTimer = 0f
    private var turnBannerTimer = 0f
    private var lastGoalScorer: TeamSide? = null
    private var winner: TeamSide? = null
    private var isDraw: Boolean = false

    private var activeShotDiscId: String? = null
    private var activeShotStartPos: Vec2 = Vec2.ZERO
    private var activeShotLaunchSpeed: Float = 0f

    private val undoStack = mutableListOf<MatchSnapshot>()
    private var tutorialStep: TutorialStep? = null
    private var tutorialDone: Boolean = false

    private var cameraShake = 0f
    private var elapsedTime = 0f
    private var showcaseTimer = 0f

    private val pendingEvents = mutableListOf<EngineFeedbackEvent>()
    private val _uiState = MutableStateFlow(GameUiSnapshot())
    val uiState: StateFlow<GameUiSnapshot> = _uiState.asStateFlow()

    var onFeedbackListener: ((EngineFeedbackEvent) -> Unit)? = null

    init {
        setupShowcaseField()
    }

    fun updateSettings(newSettings: GameSettings) {
        synchronized(lock) {
            settings = newSettings
            emitUiSnapshot()
        }
    }

    fun updateCustomization(newCustomization: CustomizationConfig) {
        synchronized(lock) {
            customization = newCustomization
            if (phase == GamePhase.MAIN_MENU || phase == GamePhase.MATCH_SETUP) {
                matchConfig = matchConfig.copy(arena = newCustomization.selectedArena)
            }
            emitUiSnapshot()
        }
    }

    fun enterMainMenu() {
        synchronized(lock) {
            phase = GamePhase.MAIN_MENU
            shotController.clear()
            undoStack.clear()
            tutorialStep = null
            setupShowcaseField()
            emitUiSnapshot()
        }
    }

    fun enterMatchSetup() {
        synchronized(lock) {
            phase = GamePhase.MATCH_SETUP
            shotController.clear()
            emitUiSnapshot()
        }
    }

    fun startMatch(config: MatchConfig) {
        synchronized(lock) {
            matchConfig = config
            blueScore = 0
            orangeScore = 0
            lastGoalScorer = null
            winner = null
            isDraw = false
            isGoldenGoal = false
            goalCelebrationTimer = 0f
            cameraShake = 0f
            undoStack.clear()
            activeShotDiscId = null

            remainingMatchTimeSec = config.matchDurationSeconds.toFloat()
            turnManager.reset(TeamSide.BLUE, config.turnTimerSeconds)
            shotController.clear()

            if (config.mode == GameMode.TUTORIAL) {
                tutorialStep = TutorialStep.SELECT_DISC
                tutorialDone = false
            } else {
                tutorialStep = null
            }

            resetPositions(startingTeam = TeamSide.BLUE)
            phase = GamePhase.READY
            turnBannerTimer = if (config.mode == GameMode.PRACTICE || config.mode == GameMode.TUTORIAL) 0f else 1.15f
            emitUiSnapshot()
        }
    }

    fun restartMatch() {
        synchronized(lock) {
            startMatch(matchConfig)
        }
    }

    fun pauseMatch() {
        synchronized(lock) {
            if (phase == GamePhase.PAUSED || phase == GamePhase.MAIN_MENU ||
                phase == GamePhase.MATCH_SETUP || phase == GamePhase.MATCH_FINISHED
            ) return
            phaseBeforePause = if (phase == GamePhase.PLAYER_AIMING) GamePhase.READY else phase
            shotController.clear()
            phase = GamePhase.PAUSED
            emitUiSnapshot()
        }
    }

    fun resumeMatch() {
        synchronized(lock) {
            if (phase != GamePhase.PAUSED) return
            phase = phaseBeforePause
            emitUiSnapshot()
        }
    }

    fun resetBallPractice() {
        synchronized(lock) {
            if (matchConfig.mode != GameMode.PRACTICE && matchConfig.mode != GameMode.TUTORIAL) return
            ball.position = Vec2.ZERO
            ball.velocity = Vec2.ZERO
            ball.heightOffset = 0f
            ball.verticalVelocity = 0f
            physicsWorld.getBody("ball")?.apply {
                position = Vec2.ZERO
                velocity = Vec2.ZERO
                angularVelocity = 0f
            }
            phase = GamePhase.READY
            shotController.clear()
            emitUiSnapshot()
        }
    }

    fun resetAllPositionsPractice() {
        synchronized(lock) {
            if (matchConfig.mode != GameMode.PRACTICE && matchConfig.mode != GameMode.TUTORIAL) return
            resetPositions(TeamSide.BLUE)
            phase = GamePhase.READY
            shotController.clear()
            emitUiSnapshot()
        }
    }

    fun undoLastShot(): Boolean {
        synchronized(lock) {
            if (!canPerformUndo()) return false
            val snapshot = undoStack.removeAt(undoStack.lastIndex)
            for (disc in discs) {
                val savedPos = snapshot.discPositions[disc.id] ?: continue
                disc.position = savedPos
                disc.velocity = Vec2.ZERO
                disc.angularVelocity = 0f
            }
            ball.position = snapshot.ballPosition
            ball.velocity = Vec2.ZERO
            ball.heightOffset = 0f
            ball.verticalVelocity = 0f
            syncEntitiesToPhysics()
            turnManager.setActiveTeam(snapshot.activeTeam)
            phase = GamePhase.READY
            shotController.clear()
            emitUiSnapshot()
            return true
        }
    }

    fun skipTutorial() {
        synchronized(lock) {
            tutorialStep = null
            tutorialDone = true
            startMatch(MatchConfig.quickMatch(matchConfig.arena))
        }
    }

    fun replayTutorial() {
        synchronized(lock) {
            startMatch(MatchConfig.tutorial(matchConfig.arena))
        }
    }

    // --- Touch / Aim Controls ---

    fun onFieldTouchDown(worldPos: Vec2): Boolean {
        synchronized(lock) {
            if (phase != GamePhase.READY) return false

            val selectableTeam = if (matchConfig.mode == GameMode.PRACTICE ||
                matchConfig.mode == GameMode.TUTORIAL
            ) {
                TeamSide.BLUE
            } else {
                turnManager.activeTeam
            }

            var bestDisc: SoccerDisc? = null
            var bestDist = GameConstants.TOUCH_SELECT_RADIUS
            for (disc in discs) {
                if (disc.team != selectableTeam) continue
                val dist = disc.position.distanceTo(worldPos)
                if (dist <= bestDist) {
                    bestDist = dist
                    bestDisc = disc
                }
            }

            val chosen = bestDisc ?: return false
            phase = GamePhase.PLAYER_AIMING
            shotController.beginAim(chosen.id, chosen.position, worldPos)

            if (tutorialStep == TutorialStep.SELECT_DISC) {
                tutorialStep = TutorialStep.DRAG_BACK
            }

            pendingEvents.add(EngineFeedbackEvent.DiscSelected(chosen.id))
            emitUiSnapshot()
            flushEvents()
            return true
        }
    }

    fun onFieldTouchMove(worldPos: Vec2) {
        synchronized(lock) {
            if (phase != GamePhase.PLAYER_AIMING) return
            shotController.updateAim(
                touchWorld = worldPos,
                aimSensitivity = settings.aimSensitivity,
                powerSensitivity = settings.powerSensitivity
            )
            val aim = shotController.aimState
            if (aim.isAimValid && settings.showTrajectoryPreview) {
                val launchVel = shotController.computeLaunchVelocity()
                if (launchVel != null && aim.selectedDiscId != null) {
                    val points = physicsWorld.predictTrajectory(
                        discId = aim.selectedDiscId,
                        launchVelocity = launchVel,
                        physicsIntensity = matchConfig.physicsIntensity
                    )
                    shotController.setTrajectory(points)
                }
            } else {
                shotController.setTrajectory(emptyList())
            }

            if (tutorialStep == TutorialStep.DRAG_BACK && aim.powerNormalized > 0.12f) {
                tutorialStep = TutorialStep.AIM_AND_POWER
            } else if (tutorialStep == TutorialStep.AIM_AND_POWER && aim.powerNormalized > 0.35f) {
                tutorialStep = TutorialStep.RELEASE_TO_HIT_BALL
            }

            emitUiSnapshot()
        }
    }

    fun onFieldTouchUp(): Boolean {
        synchronized(lock) {
            if (phase != GamePhase.PLAYER_AIMING) return false
            val launchVel = shotController.computeLaunchVelocity()
            val discId = shotController.aimState.selectedDiscId
            val power = shotController.aimState.powerNormalized

            if (launchVel == null || discId == null) {
                shotController.clear()
                phase = GamePhase.READY
                emitUiSnapshot()
                return false
            }

            // Save undo snapshot before executing shot
            if (matchConfig.allowUndo || matchConfig.mode == GameMode.PRACTICE) {
                undoStack.add(
                    MatchSnapshot(
                        discPositions = discs.associate { it.id to it.position },
                        ballPosition = ball.position,
                        activeTeam = turnManager.activeTeam
                    )
                )
                if (undoStack.size > 10) undoStack.removeAt(0)
            }

            val body = physicsWorld.getBody(discId)
            val disc = discs.firstOrNull { it.id == discId }
            if (body != null && disc != null) {
                phase = GamePhase.PLAYER_SHOOTING
                body.velocity = launchVel
                disc.velocity = launchVel
                disc.bounceScale = 1.12f
                activeShotDiscId = discId
                activeShotStartPos = disc.position
                activeShotLaunchSpeed = launchVel.length()
            }

            physicsWorld.resetTimers()
            shotController.clear()
            phase = GamePhase.PHYSICS_RUNNING

            val isPowerShot = power >= 0.72f
            if (isPowerShot && !settings.reducedCameraShake) {
                cameraShake = 0.22f * power
            }

            pendingEvents.add(EngineFeedbackEvent.ShotLaunched(power, isPowerShot))
            emitUiSnapshot()
            flushEvents()
            return true
        }
    }

    fun onFieldTouchCancel() {
        synchronized(lock) {
            if (phase == GamePhase.PLAYER_AIMING) {
                shotController.clear()
                phase = GamePhase.READY
                emitUiSnapshot()
            }
        }
    }

    // --- Simulation Tick (called from GL Render Loop or Deterministic Tests) ---

    fun tick(deltaSec: Float) {
        val dt = deltaSec.coerceIn(0f, 0.05f)
        synchronized(lock) {
            elapsedTime += dt
            cameraShake = (cameraShake - dt * 1.4f).coerceAtLeast(0f)

            // Decay visual disc flashes & bounce scale
            for (disc in discs) {
                disc.hitFlash = (disc.hitFlash - dt * 4.5f).coerceAtLeast(0f)
                disc.bounceScale += (1f - disc.bounceScale) * (dt * 12f).coerceAtMost(1f)
            }
            ball.hitFlash = (ball.hitFlash - dt * 4.5f).coerceAtLeast(0f)

            when (phase) {
                GamePhase.MAIN_MENU, GamePhase.MATCH_SETUP -> tickShowcase(dt)
                GamePhase.PAUSED, GamePhase.MATCH_FINISHED -> Unit
                GamePhase.READY, GamePhase.PLAYER_AIMING -> {
                    tickMatchAndTurnTimers(dt)
                }
                GamePhase.PLAYER_SHOOTING -> {
                    phase = GamePhase.PHYSICS_RUNNING
                }
                GamePhase.PHYSICS_RUNNING -> {
                    tickPhysicsAndCheckGoal(dt)
                }
                GamePhase.GOAL_SCORED -> {
                    goalCelebrationTimer -= dt
                    // Let physics gently settle during celebration
                    physicsWorld.step(dt * 0.55f, matchConfig.physicsIntensity, matchConfig.ballSpeedMultiplier)
                    syncPhysicsToEntities(dt * 0.55f)
                    if (goalCelebrationTimer <= 0f) {
                        finishGoalCelebration()
                    }
                }
                GamePhase.TURN_SWITCHING -> {
                    turnBannerTimer -= dt
                    if (turnBannerTimer <= 0f) {
                        phase = GamePhase.READY
                        emitUiSnapshot()
                    }
                }
            }

            if (turnBannerTimer > 0f && phase == GamePhase.READY) {
                turnBannerTimer = (turnBannerTimer - dt).coerceAtLeast(0f)
                if (turnBannerTimer == 0f) emitUiSnapshot()
            }
        }
        flushEvents()
    }

    private fun tickShowcase(dt: Float) {
        showcaseTimer += dt
        val events = physicsWorld.step(dt, 1.0f, 1.0f)
        syncPhysicsToEntities(dt)
        // Gently keep the showcase ball rolling & discs lightly active on the main menu
        val ballBody = physicsWorld.getBody("ball")
        if (ballBody != null && ballBody.velocity.length() < 1.2f) {
            val angle = showcaseTimer * 1.37f
            ballBody.velocity = Vec2(cos(angle) * 4.5f, sin(angle) * 3.1f)
        }
        if (showcaseTimer > 3.8f) {
            showcaseTimer = 0f
            val showcaseDisc = physicsWorld.getBodies().firstOrNull { it.kind == BodyKind.DISC }
            if (showcaseDisc != null && ballBody != null) {
                val dir = (ballBody.position - showcaseDisc.position).normalized()
                showcaseDisc.velocity = dir * 6.5f
            }
        }
        if (events.isNotEmpty()) {
            for (ev in events) {
                if (ev is PhysicsEvent.DiscBallImpact) {
                    ball.hitFlash = 0.7f
                }
            }
        }
    }

    private fun tickMatchAndTurnTimers(dt: Float) {
        var changed = false
        if (matchConfig.matchDurationSeconds > 0 && !isGoldenGoal &&
            matchConfig.mode != GameMode.PRACTICE && matchConfig.mode != GameMode.TUTORIAL
        ) {
            val prevSec = remainingMatchTimeSec.toInt()
            remainingMatchTimeSec = (remainingMatchTimeSec - dt).coerceAtLeast(0f)
            if (remainingMatchTimeSec.toInt() != prevSec) changed = true

            if (remainingMatchTimeSec <= 0f) {
                if (blueScore == orangeScore && matchConfig.goldenGoalOvertime) {
                    isGoldenGoal = true
                    changed = true
                } else {
                    concludeMatch()
                    return
                }
            }
        }

        if (matchConfig.turnTimerSeconds > 0 && phase == GamePhase.READY &&
            matchConfig.mode != GameMode.PRACTICE && matchConfig.mode != GameMode.TUTORIAL
        ) {
            val prevTurnSec = turnManager.remainingTurnTimeSec.toInt()
            val expired = turnManager.tickTimer(dt)
            if (turnManager.remainingTurnTimeSec.toInt() != prevTurnSec) changed = true
            if (expired) {
                turnManager.switchTurn(false)
                turnBannerTimer = 1.05f
                phase = GamePhase.TURN_SWITCHING
                pendingEvents.add(EngineFeedbackEvent.TurnChanged(turnManager.activeTeam))
                emitUiSnapshot()
                return
            }
        }

        if (changed) emitUiSnapshot()
    }

    private fun tickPhysicsAndCheckGoal(dt: Float) {
        val events = physicsWorld.step(
            frameDeltaSec = dt,
            physicsIntensity = matchConfig.physicsIntensity,
            ballSpeedScale = matchConfig.ballSpeedMultiplier
        )
        syncPhysicsToEntities(dt)

        for (ev in events) {
            when (ev) {
                is PhysicsEvent.DiscDiscImpact -> {
                    discs.firstOrNull { it.id == ev.idA }?.let {
                        it.hitFlash = 0.85f
                        it.bounceScale = 1.08f
                    }
                    discs.firstOrNull { it.id == ev.idB }?.let {
                        it.hitFlash = 0.85f
                        it.bounceScale = 1.08f
                    }
                    pendingEvents.add(EngineFeedbackEvent.DiscCollided(ev.position, ev.speed))
                }
                is PhysicsEvent.DiscBallImpact -> {
                    ball.hitFlash = 1.0f
                    discs.firstOrNull { it.id == ev.discId }?.hitFlash = 0.7f
                    if (tutorialStep == TutorialStep.RELEASE_TO_HIT_BALL) {
                        tutorialStep = TutorialStep.SCORE_GOAL
                    }
                    pendingEvents.add(EngineFeedbackEvent.BallCollided(ev.position, ev.speed))
                }
                is PhysicsEvent.WallImpact -> {
                    pendingEvents.add(EngineFeedbackEvent.WallCollided(ev.position, ev.speed))
                }
                is PhysicsEvent.PostImpact -> {
                    if (!settings.reducedCameraShake && ev.speed > 5f) {
                        cameraShake = maxOf(cameraShake, 0.16f)
                    }
                    pendingEvents.add(EngineFeedbackEvent.WallCollided(ev.position, ev.speed))
                }
            }
        }

        // Check goal immediately!
        val scorer = GoalDetector.checkGoal(ball.position, ball.radius)
        if (scorer != null) {
            handleGoalScored(scorer)
            return
        }

        // Wait until all objects become stable before ending turn
        if (physicsWorld.isSimulationStable()) {
            recordCompletedShotTelemetry()
            val isSinglePlayerDrill = matchConfig.mode == GameMode.PRACTICE ||
                matchConfig.mode == GameMode.TUTORIAL
            turnManager.switchTurn(isPracticeOrTutorial = isSinglePlayerDrill)
            if (isSinglePlayerDrill) {
                phase = GamePhase.READY
            } else {
                turnBannerTimer = 0.9f
                phase = GamePhase.TURN_SWITCHING
                pendingEvents.add(EngineFeedbackEvent.TurnChanged(turnManager.activeTeam))
            }
            emitUiSnapshot()
        }
    }

    private fun handleGoalScored(scorer: TeamSide) {
        recordCompletedShotTelemetry()
        lastGoalScorer = scorer
        if (scorer == TeamSide.BLUE) blueScore++ else orangeScore++

        if (tutorialStep == TutorialStep.SCORE_GOAL) {
            tutorialStep = TutorialStep.DEFEND_GOAL
        } else if (tutorialStep == TutorialStep.DEFEND_GOAL) {
            tutorialStep = null
            tutorialDone = true
        }

        if (!settings.reducedCameraShake) {
            cameraShake = 0.35f
        }
        goalCelebrationTimer = 2.0f
        phase = GamePhase.GOAL_SCORED
        pendingEvents.add(EngineFeedbackEvent.GoalScored(scorer))
        emitUiSnapshot()
    }

    private fun finishGoalCelebration() {
        if (matchConfig.mode == GameMode.PRACTICE) {
            resetPositions(TeamSide.BLUE)
            phase = GamePhase.READY
            emitUiSnapshot()
            return
        }

        if (matchConfig.mode == GameMode.TUTORIAL) {
            if (tutorialStep == null) {
                // Tutorial completed -> launch standard quick match or return ready
                winner = TeamSide.BLUE
                phase = GamePhase.MATCH_FINISHED
                pendingEvents.add(EngineFeedbackEvent.MatchEnded(TeamSide.BLUE, blueScore, orangeScore))
            } else {
                resetPositions(TeamSide.BLUE)
                phase = GamePhase.READY
            }
            emitUiSnapshot()
            return
        }

        val reachedTarget = blueScore >= matchConfig.winningScore || orangeScore >= matchConfig.winningScore
        if (reachedTarget || isGoldenGoal) {
            concludeMatch()
            return
        }

        // Kickoff goes to the team that conceded the goal
        val nextKickoffTeam = lastGoalScorer?.opponent() ?: TeamSide.BLUE
        turnManager.setActiveTeam(nextKickoffTeam)
        resetPositions(nextKickoffTeam)
        undoStack.clear()
        turnBannerTimer = 1.15f
        phase = GamePhase.TURN_SWITCHING
        pendingEvents.add(EngineFeedbackEvent.TurnChanged(nextKickoffTeam))
        emitUiSnapshot()
    }

    private fun concludeMatch() {
        winner = when {
            blueScore > orangeScore -> TeamSide.BLUE
            orangeScore > blueScore -> TeamSide.ORANGE
            else -> null
        }
        isDraw = winner == null
        phase = GamePhase.MATCH_FINISHED
        shotController.clear()
        pendingEvents.add(EngineFeedbackEvent.MatchEnded(winner, blueScore, orangeScore))
        emitUiSnapshot()
    }

    private fun recordCompletedShotTelemetry() {
        val discId = activeShotDiscId ?: return
        val disc = discs.firstOrNull { it.id == discId }
        if (disc != null && activeShotLaunchSpeed > 0f) {
            val travelDist = disc.position.distanceTo(activeShotStartPos)
            pendingEvents.add(EngineFeedbackEvent.ShotTelemetry(travelDist, activeShotLaunchSpeed))
        }
        activeShotDiscId = null
        activeShotLaunchSpeed = 0f
    }

    private fun setupShowcaseField() {
        val bluePos = matchConfig.blueFormation.getPositions(TeamSide.BLUE, 5)
        val orangePos = matchConfig.orangeFormation.getPositions(TeamSide.ORANGE, 5)
        discs.clear()
        bluePos.forEachIndexed { idx, p ->
            discs.add(SoccerDisc("blue_$idx", TeamSide.BLUE, idx, p))
        }
        orangePos.forEachIndexed { idx, p ->
            discs.add(SoccerDisc("orange_$idx", TeamSide.ORANGE, idx, p))
        }
        ball.position = Vec2(0f, 0f)
        ball.velocity = Vec2(4.2f, 2.7f)
        ball.heightOffset = 0f
        syncEntitiesToPhysics()
    }

    private fun resetPositions(startingTeam: TeamSide) {
        val count = matchConfig.discsPerTeam.coerceIn(3, 5)
        val bluePositions = matchConfig.blueFormation.getPositions(TeamSide.BLUE, count)
        val orangePositions = matchConfig.orangeFormation.getPositions(TeamSide.ORANGE, count)

        discs.clear()
        bluePositions.forEachIndexed { index, pos ->
            discs.add(SoccerDisc("blue_$index", TeamSide.BLUE, index, pos))
        }
        orangePositions.forEachIndexed { index, pos ->
            discs.add(SoccerDisc("orange_$index", TeamSide.ORANGE, index, pos))
        }

        ball.position = Vec2.ZERO
        ball.velocity = Vec2.ZERO
        ball.heightOffset = 0f
        ball.verticalVelocity = 0f
        ball.rollX = 0f
        ball.rollZ = 0f
        ball.spinY = 0f
        ball.hitFlash = 0f

        turnManager.setActiveTeam(startingTeam)
        syncEntitiesToPhysics()
    }

    private fun syncEntitiesToPhysics() {
        val bodies = buildList {
            for (disc in discs) {
                add(
                    PhysicsBody(
                        id = disc.id,
                        kind = BodyKind.DISC,
                        position = disc.position,
                        velocity = disc.velocity,
                        mass = disc.mass,
                        collider = CircleCollider(disc.radius),
                        rotation = disc.rotationRad,
                        angularVelocity = disc.angularVelocity
                    )
                )
            }
            add(
                PhysicsBody(
                    id = "ball",
                    kind = BodyKind.BALL,
                    position = ball.position,
                    velocity = ball.velocity,
                    mass = ball.mass,
                    collider = CircleCollider(ball.radius)
                )
            )
        }
        physicsWorld.setBodies(bodies)
    }

    private fun syncPhysicsToEntities(dt: Float) {
        for (disc in discs) {
            val body = physicsWorld.getBody(disc.id) ?: continue
            disc.position = body.position
            disc.velocity = body.velocity
            disc.rotationRad = body.rotation
            disc.angularVelocity = body.angularVelocity
        }
        val ballBody = physicsWorld.getBody("ball")
        if (ballBody != null) {
            val dx = ballBody.position.x - ball.position.x
            val dz = ballBody.position.y - ball.position.y
            ball.position = ballBody.position
            ball.velocity = ballBody.velocity
            // Realistic rolling kinematics on pitch plane (circumference = 2*pi*r)
            ball.rollZ -= dx / ball.radius
            ball.rollX += dz / ball.radius
            ball.spinY += ballBody.angularVelocity * dt
        }
    }

    private fun canPerformUndo(): Boolean {
        val allowed = matchConfig.allowUndo || matchConfig.mode == GameMode.PRACTICE
        return allowed && undoStack.isNotEmpty() &&
            (phase == GamePhase.READY || phase == GamePhase.PLAYER_AIMING)
    }

    fun getRenderSnapshot(): RenderSceneSnapshot {
        synchronized(lock) {
            return RenderSceneSnapshot(
                phase = phase,
                arena = matchConfig.arena,
                customization = customization,
                ballSkin = customization.ballSkin,
                discs = discs.map { it.copy() },
                ball = ball.copy(),
                aimState = shotController.aimState.copy(),
                activeTeam = turnManager.activeTeam,
                showTrajectoryPreview = settings.showTrajectoryPreview,
                cameraShakeAmount = cameraShake,
                goalCelebrationTimer = goalCelebrationTimer,
                lastGoalScorer = lastGoalScorer,
                elapsedTime = elapsedTime
            )
        }
    }

    // Helper for deterministic tests
    fun getBallPosition(): Vec2 = synchronized(lock) { ball.position }
    fun getDiscs(): List<SoccerDisc> = synchronized(lock) { discs.map { it.copy() } }

    private fun emitUiSnapshot() {
        _uiState.value = GameUiSnapshot(
            phase = phase,
            mode = matchConfig.mode,
            arena = matchConfig.arena,
            blueScore = blueScore,
            orangeScore = orangeScore,
            winningScore = matchConfig.winningScore,
            activeTeam = turnManager.activeTeam,
            turnNumber = turnManager.turnNumber,
            remainingTurnTimeSec = turnManager.remainingTurnTimeSec,
            turnTimerLimitSec = matchConfig.turnTimerSeconds,
            remainingMatchTimeSec = remainingMatchTimeSec,
            hasMatchTimer = matchConfig.matchDurationSeconds > 0,
            isGoldenGoal = isGoldenGoal,
            aimPowerNormalized = shotController.aimState.powerNormalized,
            isAimValid = shotController.aimState.isAimValid,
            selectedDiscId = shotController.aimState.selectedDiscId,
            lastGoalScorer = lastGoalScorer,
            winner = winner,
            isDraw = isDraw,
            canUndo = canPerformUndo(),
            showTurnBanner = turnBannerTimer > 0f || phase == GamePhase.TURN_SWITCHING,
            tutorialStep = tutorialStep,
            tutorialCompleted = tutorialDone,
            blueTeamName = customization.blueTeam.name,
            orangeTeamName = customization.orangeTeam.name
        )
    }

    private fun flushEvents() {
        val toDispatch: List<EngineFeedbackEvent>
        synchronized(lock) {
            if (pendingEvents.isEmpty()) return
            toDispatch = pendingEvents.toList()
            pendingEvents.clear()
        }
        val listener = onFeedbackListener ?: return
        for (ev in toDispatch) {
            listener(ev)
        }
    }
}
