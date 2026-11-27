package com.example.physics

import com.example.utils.Vec2
import kotlin.math.sqrt

data class CircleManifold(
    val bodyA: PhysicsBody,
    val bodyB: PhysicsBody,
    val normal: Vec2,
    val penetration: Float,
    val contactPoint: Vec2
)

object CollisionDetector {
    fun detectCircleVsCircle(a: PhysicsBody, b: PhysicsBody): CircleManifold? {
        val delta = b.position - a.position
        val radiusSum = a.radius + b.radius
        val distSq = delta.lengthSq()
        if (distSq >= radiusSum * radiusSum) return null

        val dist = sqrt(distSq)
        val normal = if (dist > 1e-6f) {
            Vec2(delta.x / dist, delta.y / dist)
        } else {
            // Deterministic fallback normal when centers overlap
            Vec2(1f, 0f)
        }
        val penetration = radiusSum - dist
        val contactPoint = a.position + normal * (a.radius - penetration * 0.5f)
        return CircleManifold(a, b, normal, penetration, contactPoint)
    }
}
