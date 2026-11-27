package com.example.rendering

import com.example.entities.TeamSide
import com.example.utils.Vec2
import com.example.utils.Vec3
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class Particle(
    var active: Boolean = false,
    var pos: Vec3 = Vec3(),
    var vel: Vec3 = Vec3(),
    var color: FloatArray = floatArrayOf(1f, 1f, 1f),
    var size: Float = 0.12f,
    var life: Float = 0f,
    var maxLife: Float = 0.5f,
    var gravity: Float = 6.0f
)

class ParticleSystem(maxParticles: Int = 260) {
    private val pool = Array(maxParticles) { Particle() }
    private var cursor = 0

    fun clear() {
        for (p in pool) p.active = false
    }

    fun spawnBurst(
        worldPos: Vec2,
        color: FloatArray,
        count: Int = 12,
        speed: Float = 4.2f,
        size: Float = 0.11f,
        life: Float = 0.42f
    ) {
        repeat(count) {
            val p = pool[cursor]
            cursor = (cursor + 1) % pool.size
            val angle = Random.nextFloat() * 6.28318f
            val spd = speed * (0.4f + Random.nextFloat() * 0.8f)
            p.active = true
            p.pos = Vec3(worldPos.x, 0.26f, worldPos.y)
            p.vel = Vec3(cos(angle) * spd, 1.5f + Random.nextFloat() * 3.0f, sin(angle) * spd)
            p.color = color
            p.size = size * (0.7f + Random.nextFloat() * 0.6f)
            p.life = life
            p.maxLife = life
            p.gravity = 7.5f
        }
    }

    fun spawnTrailPuff(worldPos: Vec2, color: FloatArray) {
        val p = pool[cursor]
        cursor = (cursor + 1) % pool.size
        p.active = true
        p.pos = Vec3(worldPos.x, 0.14f, worldPos.y)
        p.vel = Vec3((Random.nextFloat() - 0.5f) * 0.4f, 0.35f, (Random.nextFloat() - 0.5f) * 0.4f)
        p.color = color
        p.size = 0.13f
        p.life = 0.28f
        p.maxLife = 0.28f
        p.gravity = 0.2f
    }

    fun spawnGoalConfetti(scorer: TeamSide, blueColor: FloatArray, orangeColor: FloatArray) {
        val goalX = if (scorer == TeamSide.BLUE) 8.4f else -8.4f
        val palette = listOf(
            blueColor,
            orangeColor,
            floatArrayOf(1.0f, 0.85f, 0.18f),
            floatArrayOf(0.10f, 0.92f, 0.56f),
            floatArrayOf(1.0f, 1.0f, 1.0f)
        )
        repeat(65) { i ->
            val p = pool[cursor]
            cursor = (cursor + 1) % pool.size
            val angle = Random.nextFloat() * 6.28318f
            val spd = 2.0f + Random.nextFloat() * 6.5f
            p.active = true
            p.pos = Vec3(goalX + (Random.nextFloat() - 0.5f) * 2.4f, 0.6f + Random.nextFloat() * 1.4f, (Random.nextFloat() - 0.5f) * 4.5f)
            p.vel = Vec3(cos(angle) * spd, 3.5f + Random.nextFloat() * 5.0f, sin(angle) * spd)
            p.color = palette[i % palette.size]
            p.size = 0.16f
            p.life = 1.85f
            p.maxLife = 1.85f
            p.gravity = 5.4f
        }
    }

    fun update(dt: Float) {
        for (p in pool) {
            if (!p.active) continue
            p.life -= dt
            if (p.life <= 0f) {
                p.active = false
                continue
            }
            p.vel = Vec3(p.vel.x * (1f - dt * 1.2f), p.vel.y - p.gravity * dt, p.vel.z * (1f - dt * 1.2f))
            p.pos = p.pos + p.vel * dt
            if (p.pos.y < 0.05f) {
                p.pos = Vec3(p.pos.x, 0.05f, p.pos.z)
                p.vel = Vec3(p.vel.x * 0.7f, -p.vel.y * 0.35f, p.vel.z * 0.7f)
            }
        }
    }

    fun forEachActive(block: (Particle, Float) -> Unit) {
        for (p in pool) {
            if (p.active) {
                val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
                block(p, alpha)
            }
        }
    }
}
