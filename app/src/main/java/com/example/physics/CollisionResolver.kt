package com.example.physics

import com.example.utils.GameConstants
import com.example.utils.Vec2
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

object CollisionResolver {

    fun resolveCircleManifold(
        manifold: CircleManifold,
        restitutionMultiplier: Float = 1f
    ): Float {
        val a = manifold.bodyA
        val b = manifold.bodyB
        val invMassSum = a.invMass + b.invMass
        if (invMassSum <= 0f) return 0f

        // Positional correction (prevents sinking or sticking)
        val correctionMag = max(manifold.penetration - PhysicsConstants.PENETRATION_SLOP, 0f) /
            invMassSum * PhysicsConstants.CORRECTION_PERCENT
        val correction = manifold.normal * correctionMag
        if (!a.isStatic) a.position = a.position - correction * a.invMass
        if (!b.isStatic) b.position = b.position + correction * b.invMass

        // Relative velocity
        val rv = b.velocity - a.velocity
        val velAlongNormal = rv.dot(manifold.normal)
        if (velAlongNormal > 0f) return 0f

        val baseRestitution = when {
            a.kind == BodyKind.POST || b.kind == BodyKind.POST -> PhysicsConstants.POST_RESTITUTION
            a.kind == BodyKind.BALL || b.kind == BodyKind.BALL -> PhysicsConstants.DISC_BALL_RESTITUTION
            else -> PhysicsConstants.DISC_DISC_RESTITUTION
        }
        val e = min(0.98f, baseRestitution * restitutionMultiplier)

        val j = -(1f + e) * velAlongNormal / invMassSum
        val impulse = manifold.normal * j

        if (!a.isStatic) a.velocity = a.velocity - impulse * a.invMass
        if (!b.isStatic) b.velocity = b.velocity + impulse * b.invMass

        // Tangential friction impulse & spin
        val tangentRaw = rv - manifold.normal * velAlongNormal
        val tangentLen = tangentRaw.length()
        if (tangentLen > 1e-5f) {
            val tangent = tangentRaw / tangentLen
            val jt = -rv.dot(tangent) / invMassSum
            val mu = PhysicsConstants.TANGENTIAL_FRICTION
            val frictionImpulse = tangent * jt.coerceIn(-j * mu, j * mu)
            if (!a.isStatic) {
                a.velocity = a.velocity - frictionImpulse * a.invMass
                a.angularVelocity -= jt * 0.35f
            }
            if (!b.isStatic) {
                b.velocity = b.velocity + frictionImpulse * b.invMass
                b.angularVelocity += jt * 0.35f
            }
        }

        return -velAlongNormal
    }

    /**
     * Resolves pitch wall collisions while keeping both goal mouths open!
     * Returns impact speed if a significant wall collision occurred.
     */
    fun resolveBoundary(
        body: PhysicsBody,
        restitutionMultiplier: Float = 1f
    ): Float {
        if (body.isStatic) return 0f
        val r = body.radius
        val halfL = GameConstants.PITCH_HALF_LENGTH
        val halfW = GameConstants.PITCH_HALF_WIDTH
        val goalHalfW = GameConstants.GOAL_HALF_WIDTH
        val goalBackX = halfL + GameConstants.GOAL_DEPTH
        val wallRestitution = if (body.kind == BodyKind.BALL) {
            PhysicsConstants.BALL_WALL_RESTITUTION
        } else {
            PhysicsConstants.DISC_WALL_RESTITUTION
        } * restitutionMultiplier

        var maxImpact = 0f
        var x = body.position.x
        var z = body.position.y
        var vx = body.velocity.x
        var vz = body.velocity.y

        val inGoalMouthLane = abs(z) < (goalHalfW - r * 0.15f)
        val insideGoalDepth = abs(x) > (halfL - r * 0.25f)

        // Top / Bottom pitch walls (or goal side-nets if already past the goal line)
        val zLimit = if (insideGoalDepth && abs(z) <= goalHalfW + r) {
            goalHalfW - r
        } else {
            halfW - r
        }

        if (z > zLimit) {
            z = zLimit
            if (vz > 0f) {
                val e = if (insideGoalDepth) PhysicsConstants.NET_RESTITUTION else wallRestitution
                maxImpact = max(maxImpact, abs(vz))
                vz = -vz * e
            }
        } else if (z < -zLimit) {
            z = -zLimit
            if (vz < 0f) {
                val e = if (insideGoalDepth) PhysicsConstants.NET_RESTITUTION else wallRestitution
                maxImpact = max(maxImpact, abs(vz))
                vz = -vz * e
            }
        }

        // Left / Right endlines: open at the goal mouth!
        if (!inGoalMouthLane) {
            // Solid endline outside goal mouth
            val xLimit = halfL - r
            if (x > xLimit && x < halfL + r * 0.8f) {
                x = xLimit
                if (vx > 0f) {
                    maxImpact = max(maxImpact, abs(vx))
                    vx = -vx * wallRestitution
                }
            } else if (x < -xLimit && x > -halfL - r * 0.8f) {
                x = -xLimit
                if (vx < 0f) {
                    maxImpact = max(maxImpact, abs(vx))
                    vx = -vx * wallRestitution
                }
            }
        } else {
            // Inside goal mouth: collide softly with back net!
            val backLimit = goalBackX - r
            if (x > backLimit) {
                x = backLimit
                if (vx > 0f) {
                    maxImpact = max(maxImpact, abs(vx))
                    vx = -vx * PhysicsConstants.NET_RESTITUTION
                }
            } else if (x < -backLimit) {
                x = -backLimit
                if (vx < 0f) {
                    maxImpact = max(maxImpact, abs(vx))
                    vx = -vx * PhysicsConstants.NET_RESTITUTION
                }
            }
        }

        // Safety clamp so nothing ever escapes the stadium box
        x = x.coerceIn(-goalBackX + r, goalBackX - r)
        z = z.coerceIn(-halfW + r, halfW - r)

        body.position = Vec2(x, z)
        body.velocity = Vec2(vx, vz)
        return maxImpact
    }
}
