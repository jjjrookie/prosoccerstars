package com.example

import com.example.core.GameEngine
import com.example.core.GamePhase
import com.example.entities.TeamSide
import com.example.gameplay.Formation
import com.example.gameplay.GameMode
import com.example.gameplay.GoalDetector
import com.example.gameplay.MatchConfig
import com.example.physics.BodyKind
import com.example.physics.CircleCollider
import com.example.physics.PhysicsBody
import com.example.physics.PhysicsWorld
import com.example.utils.GameConstants
import com.example.utils.Vec2
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PhysicsAndGameplayTest {

    @Test
    fun `disc to disc collision transfers momentum and prevents overlap`() {
        val world = PhysicsWorld()
        val a = PhysicsBody("a", BodyKind.DISC, Vec2(-2f, 0f), Vec2(12f, 0f), GameConstants.DISC_MASS, CircleCollider(GameConstants.DISC_RADIUS))
        val b = PhysicsBody("b", BodyKind.DISC, Vec2(0f, 0f), Vec2.ZERO, GameConstants.DISC_MASS, CircleCollider(GameConstants.DISC_RADIUS))
        world.setBodies(listOf(a, b))

        repeat(45) {
            world.step(1f / 60f)
        }

        assertTrue("Target disc B should move rightward after impact", b.velocity.x > 1.5f)
        assertTrue("Discs must not overlap", a.position.distanceTo(b.position) >= GameConstants.DISC_RADIUS * 2f - 0.02f)
    }

    @Test
    fun `disc to ball collision launches ball faster due to lower ball mass`() {
        val world = PhysicsWorld()
        val disc = PhysicsBody("d", BodyKind.DISC, Vec2(-1.4f, 0f), Vec2(10f, 0f), GameConstants.DISC_MASS, CircleCollider(GameConstants.DISC_RADIUS))
        val ball = PhysicsBody("ball", BodyKind.BALL, Vec2(0f, 0f), Vec2.ZERO, GameConstants.BALL_MASS, CircleCollider(GameConstants.BALL_RADIUS))
        world.setBodies(listOf(disc, ball))

        var peakBallSpeed = 0f
        repeat(20) {
            world.step(1f / 60f)
            if (ball.velocity.x > peakBallSpeed) {
                peakBallSpeed = ball.velocity.x
            }
        }

        assertTrue("Peak ball speed ($peakBallSpeed) should exceed initial disc speed (10.0)", peakBallSpeed > 10.5f)
    }

    @Test
    fun `friction brings fast moving bodies to exact rest and stability`() {
        val world = PhysicsWorld()
        val disc = PhysicsBody("d", BodyKind.DISC, Vec2.ZERO, Vec2(16f, 4f), GameConstants.DISC_MASS, CircleCollider(GameConstants.DISC_RADIUS))
        world.setBodies(listOf(disc))

        repeat(600) {
            world.step(1f / 60f)
        }

        assertEquals(0f, disc.velocity.length(), 0.001f)
        assertTrue(world.isSimulationStable())
    }

    @Test
    fun `wall boundary reflects ball at sideline and keeps goal mouth open`() {
        val world = PhysicsWorld()
        val ball = PhysicsBody("ball", BodyKind.BALL, Vec2(0f, GameConstants.PITCH_HALF_WIDTH - 0.5f), Vec2(0f, 12f), GameConstants.BALL_MASS, CircleCollider(GameConstants.BALL_RADIUS))
        world.setBodies(listOf(ball))

        repeat(15) {
            world.step(1f / 60f)
        }

        assertTrue("Ball must bounce inward from top sideline", ball.velocity.y < 0f)
        assertTrue("Ball must stay inside pitch width", ball.position.y <= GameConstants.PITCH_HALF_WIDTH - GameConstants.BALL_RADIUS + 0.01f)
    }

    @Test
    fun `goal detector only triggers inside goal mouth past goal line`() {
        // Touching outside the post on endline -> NOT a goal
        assertNull(GoalDetector.checkGoal(Vec2(GameConstants.PITCH_HALF_LENGTH + 0.25f, GameConstants.GOAL_HALF_WIDTH + 0.5f)))
        // On the goal line -> NOT yet a goal
        assertNull(GoalDetector.checkGoal(Vec2(GameConstants.PITCH_HALF_LENGTH, 0f)))
        // Past right goal line inside mouth -> BLUE scores
        assertEquals(TeamSide.BLUE, GoalDetector.checkGoal(Vec2(GameConstants.PITCH_HALF_LENGTH + 0.35f, 0f)))
        // Past left goal line inside mouth -> ORANGE scores
        assertEquals(TeamSide.ORANGE, GoalDetector.checkGoal(Vec2(-GameConstants.PITCH_HALF_LENGTH - 0.35f, 0f)))
    }

    @Test
    fun `formations place all discs inside pitch without overlapping`() {
        for (formation in Formation.entries) {
            for (count in 3..5) {
                val blue = formation.getPositions(TeamSide.BLUE, count)
                val orange = formation.getPositions(TeamSide.ORANGE, count)
                assertEquals(count, blue.size)
                assertEquals(count, orange.size)
                val all = blue + orange
                for (i in all.indices) {
                    for (j in i + 1 until all.size) {
                        val dist = all[i].distanceTo(all[j])
                        assertTrue(
                            "Overlap in $formation ($count): $dist",
                            dist >= GameConstants.DISC_RADIUS * 2f - 0.05f
                        )
                    }
                }
            }
        }
    }

    @Test
    fun `game engine enforces ownership, alternates turns, and supports pause resume`() {
        val engine = GameEngine()
        engine.startMatch(MatchConfig(mode = GameMode.LOCAL_2P, turnTimerSeconds = 0, allowUndo = true))

        assertEquals(GamePhase.READY, engine.uiState.value.phase)
        assertEquals(TeamSide.BLUE, engine.uiState.value.activeTeam)

        val orangeDisc = engine.getDiscs().first { it.team == TeamSide.ORANGE }
        assertFalse("Blue cannot select Orange disc", engine.onFieldTouchDown(orangeDisc.position))

        val blueDisc = engine.getDiscs().first { it.team == TeamSide.BLUE }
        assertTrue("Blue can select own disc", engine.onFieldTouchDown(blueDisc.position))
        assertEquals(GamePhase.PLAYER_AIMING, engine.uiState.value.phase)

        engine.onFieldTouchMove(blueDisc.position + Vec2(-1.6f, 0f))
        assertTrue(engine.uiState.value.isAimValid)
        assertTrue(engine.onFieldTouchUp())
        assertEquals(GamePhase.PHYSICS_RUNNING, engine.uiState.value.phase)

        // Pause & Resume preserve state
        engine.pauseMatch()
        assertEquals(GamePhase.PAUSED, engine.uiState.value.phase)
        engine.resumeMatch()
        assertEquals(GamePhase.PHYSICS_RUNNING, engine.uiState.value.phase)

        // Advance simulation until turn switches to ORANGE
        repeat(600) {
            engine.tick(1f / 60f)
        }
        assertEquals(TeamSide.ORANGE, engine.uiState.value.activeTeam)
        assertEquals(GamePhase.READY, engine.uiState.value.phase)

        // Undo restores Blue's turn and previous position
        assertTrue(engine.undoLastShot())
        assertEquals(TeamSide.BLUE, engine.uiState.value.activeTeam)
    }

    @Test
    fun `practice mode allows ball reset and never ends turn away from blue`() {
        val engine = GameEngine()
        engine.startMatch(MatchConfig.practice())
        val blueDisc = engine.getDiscs().first { it.team == TeamSide.BLUE }
        assertTrue(engine.onFieldTouchDown(blueDisc.position))
        engine.onFieldTouchMove(blueDisc.position + Vec2(-1.5f, 0.2f))
        assertTrue(engine.onFieldTouchUp())

        repeat(600) { engine.tick(1f / 60f) }
        assertEquals(TeamSide.BLUE, engine.uiState.value.activeTeam)
        assertEquals(GamePhase.READY, engine.uiState.value.phase)

        engine.resetBallPractice()
        assertNotNull(engine.getBallPosition())
        assertEquals(0f, engine.getBallPosition().length(), 0.01f)
    }
}
