package com.example.utils

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class Vec2(val x: Float = 0f, val y: Float = 0f) {
    operator fun plus(other: Vec2) = Vec2(x + other.x, y + other.y)
    operator fun minus(other: Vec2) = Vec2(x - other.x, y - other.y)
    operator fun times(scalar: Float) = Vec2(x * scalar, y * scalar)
    operator fun div(scalar: Float) = Vec2(x / scalar, y / scalar)
    fun dot(other: Vec2): Float = x * other.x + y * other.y
    fun cross(other: Vec2): Float = x * other.y - y * other.x
    fun lengthSq(): Float = x * x + y * y
    fun length(): Float = sqrt(lengthSq())
    fun normalized(): Vec2 {
        val len = length()
        return if (len > 1e-6f) Vec2(x / len, y / len) else ZERO
    }

    fun distanceTo(other: Vec2): Float = (this - other).length()

    companion object {
        val ZERO = Vec2(0f, 0f)
    }
}

data class Vec3(val x: Float = 0f, val y: Float = 0f, val z: Float = 0f) {
    operator fun plus(other: Vec3) = Vec3(x + other.x, y + other.y, z + other.z)
    operator fun minus(other: Vec3) = Vec3(x - other.x, y - other.y, z - other.z)
    operator fun times(scalar: Float) = Vec3(x * scalar, y * scalar, z * scalar)
    fun dot(other: Vec3): Float = x * other.x + y * other.y + z * other.z
    fun cross(other: Vec3): Vec3 = Vec3(
        y * other.z - z * other.y,
        z * other.x - x * other.z,
        x * other.y - y * other.x
    )

    fun length(): Float = sqrt(x * x + y * y + z * z)
    fun normalized(): Vec3 {
        val len = length()
        return if (len > 1e-6f) Vec3(x / len, y / len, z / len) else Vec3()
    }
}

object MathUtils {
    fun clamp(value: Float, min: Float, max: Float): Float =
        if (value < min) min else if (value > max) max else value

    fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * clamp(t, 0f, 1f)

    fun smoothStep(edge0: Float, edge1: Float, x: Float): Float {
        val t = clamp((x - edge0) / (edge1 - edge0), 0f, 1f)
        return t * t * (3f - 2f * t)
    }

    fun toRadians(deg: Float): Float = deg * (PI.toFloat() / 180f)
    fun toDegrees(rad: Float): Float = rad * (180f / PI.toFloat())

    fun angleOf(v: Vec2): Float = atan2(v.y, v.x)

    fun rotate2D(v: Vec2, radians: Float): Vec2 {
        val c = cos(radians)
        val s = sin(radians)
        return Vec2(v.x * c - v.y * s, v.x * s + v.y * c)
    }

    fun approxZero(value: Float, eps: Float = 1e-5f): Boolean = abs(value) < eps
}
