package com.example.physics

import com.example.utils.GameConstants
import com.example.utils.Vec2
import kotlin.math.max

class PhysicsWorld {
    private val dynamicBodies = mutableListOf<PhysicsBody>()
    private val goalPosts = listOf(
        PhysicsBody(
            id = "post_left_top",
            kind = BodyKind.POST,
            position = Vec2(-GameConstants.PITCH_HALF_LENGTH, -GameConstants.GOAL_HALF_WIDTH),
            mass = 0f,
            collider = CircleCollider(GameConstants.GOAL_POST_RADIUS),
            isStatic = true
        ),
        PhysicsBody(
            id = "post_left_bottom",
            kind = BodyKind.POST,
            position = Vec2(-GameConstants.PITCH_HALF_LENGTH, GameConstants.GOAL_HALF_WIDTH),
            mass = 0f,
            collider = CircleCollider(GameConstants.GOAL_POST_RADIUS),
            isStatic = true
        ),
        PhysicsBody(
            id = "post_right_top",
            kind = BodyKind.POST,
            position = Vec2(GameConstants.PITCH_HALF_LENGTH, -GameConstants.GOAL_HALF_WIDTH),
            mass = 0f,
            collider = CircleCollider(GameConstants.GOAL_POST_RADIUS),
            isStatic = true
        ),
        PhysicsBody(
            id = "post_right_bottom",
            kind = BodyKind.POST,
            position = Vec2(GameConstants.PITCH_HALF_LENGTH, GameConstants.GOAL_HALF_WIDTH),
            mass = 0f,
            collider = CircleCollider(GameConstants.GOAL_POST_RADIUS),
            isStatic = true
        )
    )

    private var accumulator = 0f
    private var stableTime = 0f
    private var activeSimTime = 0f
    private val eventsBuffer = mutableListOf<PhysicsEvent>()

    fun setBodies(bodies: List<PhysicsBody>) {
        dynamicBodies.clear()
        dynamicBodies.addAll(bodies)
        accumulator = 0f
        stableTime = 0f
        activeSimTime = 0f
    }

    fun getBodies(): List<PhysicsBody> = dynamicBodies

    fun getBody(id: String): PhysicsBody? = dynamicBodies.firstOrNull { it.id == id }

    fun resetTimers() {
        accumulator = 0f
        stableTime = 0f
        activeSimTime = 0f
    }

    fun step(
        frameDeltaSec: Float,
        physicsIntensity: Float = 1f,
        ballSpeedScale: Float = 1f
    ): List<PhysicsEvent> {
        eventsBuffer.clear()
        val clampedDt = frameDeltaSec.coerceIn(0f, PhysicsConstants.MAX_FRAME_DT)
        accumulator += clampedDt

        while (accumulator >= PhysicsConstants.FIXED_DT) {
            stepFixed(PhysicsConstants.FIXED_DT, physicsIntensity, ballSpeedScale)
            accumulator -= PhysicsConstants.FIXED_DT
            activeSimTime += PhysicsConstants.FIXED_DT
        }
        return eventsBuffer.toList()
    }

    fun stepFixed(
        dt: Float,
        physicsIntensity: Float = 1f,
        ballSpeedScale: Float = 1f
    ) {
        // 1. Integrate positions & apply friction/damping
        for (body in dynamicBodies) {
            if (body.isStatic) continue

            val speedScale = if (body.kind == BodyKind.BALL) ballSpeedScale else 1f
            body.position = body.position + body.velocity * (dt * speedScale)
            body.rotation += body.angularVelocity * dt

            // Linear + exponential surface friction
            val expDamping = if (body.kind == BodyKind.BALL) {
                PhysicsConstants.BALL_LINEAR_DAMPING
            } else {
                PhysicsConstants.DISC_LINEAR_DAMPING
            } / physicsIntensity.coerceIn(0.75f, 1.4f)

            val dampingFactor = max(0f, 1f - expDamping * dt)
            body.velocity = body.velocity * dampingFactor

            // Coulomb rolling drag so objects cleanly come to rest
            val speed = body.velocity.length()
            if (speed > 0f) {
                val coulomb = if (body.kind == BodyKind.BALL) {
                    PhysicsConstants.BALL_COULOMB_FRICTION
                } else {
                    PhysicsConstants.DISC_COULOMB_FRICTION
                }
                val newSpeed = max(0f, speed - coulomb * dt)
                body.velocity = if (newSpeed < PhysicsConstants.REST_SPEED_THRESHOLD * 0.4f) {
                    Vec2.ZERO
                } else {
                    body.velocity * (newSpeed / speed)
                }
            }

            body.angularVelocity *= max(0f, 1f - PhysicsConstants.ANGULAR_DAMPING * dt)
            if (kotlin.math.abs(body.angularVelocity) < 0.02f) {
                body.angularVelocity = 0f
            }
        }

        // 2. Iterative collision detection & impulse resolution
        val restitutionBoost = 0.92f + 0.08f * physicsIntensity
        val count = dynamicBodies.size

        for (iter in 0 until PhysicsConstants.SOLVER_ITERATIONS) {
            // Dynamic vs Dynamic
            for (i in 0 until count) {
                val a = dynamicBodies[i]
                for (j in i + 1 until count) {
                    val b = dynamicBodies[j]
                    val manifold = CollisionDetector.detectCircleVsCircle(a, b) ?: continue
                    val impactSpeed = CollisionResolver.resolveCircleManifold(manifold, restitutionBoost)
                    if (iter == 0 && impactSpeed > 0.35f) {
                        if (a.kind == BodyKind.BALL || b.kind == BodyKind.BALL) {
                            val disc = if (a.kind == BodyKind.DISC) a else b
                            eventsBuffer.add(
                                PhysicsEvent.DiscBallImpact(manifold.contactPoint, impactSpeed, disc.id)
                            )
                        } else {
                            eventsBuffer.add(
                                PhysicsEvent.DiscDiscImpact(manifold.contactPoint, impactSpeed, a.id, b.id)
                            )
                        }
                    }
                }
            }

            // Dynamic vs Goalposts
            for (i in 0 until count) {
                val body = dynamicBodies[i]
                for (post in goalPosts) {
                    val manifold = CollisionDetector.detectCircleVsCircle(body, post) ?: continue
                    val impactSpeed = CollisionResolver.resolveCircleManifold(manifold, restitutionBoost)
                    if (iter == 0 && impactSpeed > 0.35f) {
                        eventsBuffer.add(
                            PhysicsEvent.PostImpact(
                                manifold.contactPoint,
                                impactSpeed,
                                body.kind == BodyKind.BALL
                            )
                        )
                    }
                }
            }

            // Dynamic vs Pitch boundaries & Nets
            for (i in 0 until count) {
                val body = dynamicBodies[i]
                val wallImpact = CollisionResolver.resolveBoundary(body, restitutionBoost)
                if (iter == 0 && wallImpact > 0.45f) {
                    eventsBuffer.add(
                        PhysicsEvent.WallImpact(
                            body.position,
                            wallImpact,
                            body.kind == BodyKind.BALL
                        )
                    )
                }
            }
        }

        // 3. Track stability duration
        if (areAllBodiesBelowRestThreshold()) {
            stableTime += dt
        } else {
            stableTime = 0f
        }
    }

    fun areAllBodiesBelowRestThreshold(): Boolean {
        val thresholdSq = PhysicsConstants.REST_SPEED_THRESHOLD * PhysicsConstants.REST_SPEED_THRESHOLD
        for (body in dynamicBodies) {
            if (!body.isStatic && body.velocity.lengthSq() > thresholdSq) {
                return false
            }
        }
        return true
    }

    fun isSimulationStable(): Boolean {
        if (activeSimTime >= PhysicsConstants.MAX_SIMULATION_DURATION) {
            // Failsafe: zero residual tiny velocities so turn never deadlocks
            for (body in dynamicBodies) {
                body.velocity = Vec2.ZERO
                body.angularVelocity = 0f
            }
            return true
        }
        return stableTime >= PhysicsConstants.STABLE_DURATION_REQUIRED
    }

    /**
     * Produces an approximate physical trajectory preview for the selected disc,
     * including initial path and first bounce/deflection without spoiling long multi-caroms.
     */
    fun predictTrajectory(
        discId: String,
        launchVelocity: Vec2,
        physicsIntensity: Float = 1f,
        steps: Int = 36
    ): List<Vec2> {
        val clones = dynamicBodies.map {
            it.copy(
                position = it.position,
                velocity = if (it.id == discId) launchVelocity else Vec2.ZERO
            )
        }
        val previewWorld = PhysicsWorld()
        previewWorld.setBodies(clones)

        val points = mutableListOf<Vec2>()
        val target = previewWorld.getBody(discId) ?: return points
        points.add(target.position)

        val dt = 1f / 60f
        var previousDir = launchVelocity.normalized()
        var deflections = 0

        for (stepIdx in 0 until steps) {
            previewWorld.stepFixed(dt, physicsIntensity, 1f)
            if (stepIdx % 2 == 0) {
                points.add(target.position)
            }
            val speed = target.velocity.length()
            if (speed < 0.35f) break

            val curDir = target.velocity / speed
            if (curDir.dot(previousDir) < 0.94f) {
                deflections++
                previousDir = curDir
                if (deflections >= 2) {
                    // Keep prediction tactical rather than giving a multi-bounce oracle
                    break
                }
            }
        }
        return points
    }
}
