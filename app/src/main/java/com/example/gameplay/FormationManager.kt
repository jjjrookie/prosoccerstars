package com.example.gameplay

import com.example.entities.TeamSide
import com.example.utils.GameConstants
import com.example.utils.Vec2

enum class Formation(
    val displayName: String,
    val code: String,
    val description: String,
    // Normalized coordinates for team attacking RIGHT (+X), X in [0.08 .. 0.92] of half-pitch, Z in [-0.82 .. 0.82] of half-width
    private val normalizedSlots5: List<Vec2>
) {
    BALANCED_221(
        "Balanced",
        "2-2-1",
        "All-round defense, midfield control, and central striker",
        listOf(
            Vec2(0.16f, 0.0f),
            Vec2(0.32f, -0.46f),
            Vec2(0.32f, 0.46f),
            Vec2(0.62f, -0.30f),
            Vec2(0.76f, 0.16f)
        )
    ),
    ATTACK_131(
        "Tiki-Taka",
        "1-3-1",
        "Wide midfield triangles for rapid passing chains",
        listOf(
            Vec2(0.15f, 0.0f),
            Vec2(0.46f, -0.58f),
            Vec2(0.48f, 0.0f),
            Vec2(0.46f, 0.58f),
            Vec2(0.80f, 0.0f)
        )
    ),
    FORTRESS_311(
        "Fortress",
        "3-1-1",
        "Three-disc defensive wall shielding your goal mouth",
        listOf(
            Vec2(0.14f, 0.0f),
            Vec2(0.24f, -0.44f),
            Vec2(0.24f, 0.44f),
            Vec2(0.52f, 0.0f),
            Vec2(0.78f, 0.0f)
        )
    ),
    WINGERS_212(
        "Wing Blitz",
        "2-1-2",
        "Twin strikers stretching the flanks for angled bank shots",
        listOf(
            Vec2(0.16f, -0.26f),
            Vec2(0.16f, 0.26f),
            Vec2(0.46f, 0.0f),
            Vec2(0.74f, -0.46f),
            Vec2(0.74f, 0.46f)
        )
    ),
    BLITZ_122(
        "All-Out",
        "1-2-2",
        "High-press twin forwards ready for instant kickoff strikes",
        listOf(
            Vec2(0.15f, 0.0f),
            Vec2(0.42f, -0.38f),
            Vec2(0.42f, 0.38f),
            Vec2(0.78f, -0.28f),
            Vec2(0.78f, 0.28f)
        )
    ),
    PYRAMID_23(
        "Diamond",
        "2-3",
        "Staggered diamond geometry for crisp rebound angles",
        listOf(
            Vec2(0.18f, -0.32f),
            Vec2(0.18f, 0.32f),
            Vec2(0.48f, 0.0f),
            Vec2(0.66f, -0.52f),
            Vec2(0.66f, 0.52f)
        )
    ),
    WALL_32(
        "Counter",
        "3-2",
        "Compact back three launching twin counter-attackers",
        listOf(
            Vec2(0.14f, 0.0f),
            Vec2(0.28f, -0.52f),
            Vec2(0.28f, 0.52f),
            Vec2(0.64f, -0.34f),
            Vec2(0.64f, 0.34f)
        )
    );

    fun getPositions(team: TeamSide, discCount: Int): List<Vec2> {
        val count = discCount.coerceIn(3, 5)
        val selectedSlots = when (count) {
            3 -> listOf(normalizedSlots5[0], normalizedSlots5[2], normalizedSlots5[4])
            4 -> listOf(normalizedSlots5[0], normalizedSlots5[1], normalizedSlots5[2], normalizedSlots5[4])
            else -> normalizedSlots5
        }
        val halfLen = GameConstants.PITCH_HALF_LENGTH
        val halfWid = GameConstants.PITCH_HALF_WIDTH
        return selectedSlots.map { norm ->
            val worldX = if (team == TeamSide.BLUE) {
                -halfLen * (1f - norm.x * 0.92f)
            } else {
                halfLen * (1f - norm.x * 0.92f)
            }
            val worldZ = if (team == TeamSide.BLUE) {
                norm.y * halfWid * 0.84f
            } else {
                -norm.y * halfWid * 0.84f
            }
            Vec2(worldX, worldZ)
        }
    }

    fun getPreviewNormalized(discCount: Int): List<Vec2> {
        val count = discCount.coerceIn(3, 5)
        return when (count) {
            3 -> listOf(normalizedSlots5[0], normalizedSlots5[2], normalizedSlots5[4])
            4 -> listOf(normalizedSlots5[0], normalizedSlots5[1], normalizedSlots5[2], normalizedSlots5[4])
            else -> normalizedSlots5
        }
    }
}
