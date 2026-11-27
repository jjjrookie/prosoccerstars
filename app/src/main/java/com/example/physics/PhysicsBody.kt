package com.example.physics

import com.example.utils.Vec2

enum class BodyKind {
    DISC,
    BALL,
    POST
}

data class CircleCollider(
    val radius: Float
)

data class PhysicsBody(
    val id: String,
    val kind: BodyKind,
    var position: Vec2,
    var velocity: Vec2 = Vec2.ZERO,
    val mass: Float,
    val collider: CircleCollider,
    var rotation: Float = 0f,
    var angularVelocity: Float = 0f,
    val isStatic: Boolean = false
) {
    val radius: Float get() = collider.radius
    val invMass: Float get() = if (isStatic || mass <= 0f) 0f else 1f / mass
}

sealed interface PhysicsEvent {
    data class DiscDiscImpact(val position: Vec2, val speed: Float, val idA: String, val idB: String) : PhysicsEvent
    data class DiscBallImpact(val position: Vec2, val speed: Float, val discId: String) : PhysicsEvent
    data class WallImpact(val position: Vec2, val speed: Float, val isBall: Boolean) : PhysicsEvent
    data class PostImpact(val position: Vec2, val speed: Float, val isBall: Boolean) : PhysicsEvent
}
