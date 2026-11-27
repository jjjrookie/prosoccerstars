package com.example.entities

import androidx.compose.ui.graphics.Color

enum class TeamSide {
    BLUE,
    ORANGE;

    fun opponent(): TeamSide = if (this == BLUE) ORANGE else BLUE
}

enum class DiscPattern(val label: String, val shaderIndex: Int) {
    RING("Pro Ring", 0),
    STAR("Starburst", 1),
    STRIPES("Stripes", 2),
    CHEVRON("Chevron", 3),
    CROWN("Royal Core", 4)
}

enum class TeamEmblem(val label: String, val glyph: String) {
    SHIELD("Shield", "◆"),
    BOLT("Thunder", "⚡"),
    STAR("All-Star", "★"),
    CROWN("Champions", "♛"),
    FLAME("Blaze", "▲")
}

enum class BallSkin(
    val displayName: String,
    val primaryColor: FloatArray,
    val panelColor: FloatArray,
    val uiColor: Color
) {
    CLASSIC(
        "Classic Match",
        floatArrayOf(0.97f, 0.98f, 1.0f),
        floatArrayOf(0.10f, 0.14f, 0.22f),
        Color(0xFFF8FAFC)
    ),
    GOLD_STAR(
        "Golden Cup",
        floatArrayOf(1.0f, 0.84f, 0.24f),
        floatArrayOf(0.15f, 0.14f, 0.24f),
        Color(0xFFFFC83D)
    ),
    NEON_CYBER(
        "Cyber Pulse",
        floatArrayOf(0.12f, 0.18f, 0.34f),
        floatArrayOf(0.0f, 0.94f, 1.0f),
        Color(0xFF00F0FF)
    ),
    CORAL_BLAZE(
        "Solar Blaze",
        floatArrayOf(1.0f, 0.44f, 0.22f),
        floatArrayOf(1.0f, 0.86f, 0.26f),
        Color(0xFFFF6B35)
    ),
    ICE_CRYSTAL(
        "Glacier Pro",
        floatArrayOf(0.84f, 0.96f, 1.0f),
        floatArrayOf(0.14f, 0.50f, 0.92f),
        Color(0xFF38BDF8)
    )
}

data class TeamColorPreset(
    val id: String,
    val name: String,
    val primaryHex: Long,
    val accentHex: Long
) {
    fun primaryFloatArray(): FloatArray = hexToRgb(primaryHex)
    fun accentFloatArray(): FloatArray = hexToRgb(accentHex)
    fun primaryComposeColor(): Color = Color(primaryHex)
    fun accentComposeColor(): Color = Color(accentHex)

    companion object {
        val BLUE_PRESETS = listOf(
            TeamColorPreset("electric_blue", "Electric Blue", 0xFF1E90FF, 0xFF00F0FF),
            TeamColorPreset("emerald_fc", "Emerald FC", 0xFF10B981, 0xFFA7F3D0),
            TeamColorPreset("royal_violet", "Royal Violet", 0xFF7C3AED, 0xFFC4B5FD),
            TeamColorPreset("deep_cyan", "Tidal Teal", 0xFF0891B2, 0xFF67E8F9)
        )

        val ORANGE_PRESETS = listOf(
            TeamColorPreset("coral_orange", "Coral Strike", 0xFFFF6B35, 0xFFFFC83D),
            TeamColorPreset("crimson_fury", "Crimson Fury", 0xFFEF4444, 0xFFFCA5A5),
            TeamColorPreset("amber_united", "Solar Gold", 0xFFF59E0B, 0xFFFEF08A),
            TeamColorPreset("magenta_nova", "Magenta Nova", 0xFFEC4899, 0xFFFBCFE8)
        )

        fun hexToRgb(argb: Long): FloatArray {
            val r = ((argb shr 16) and 0xFF) / 255f
            val g = ((argb shr 8) and 0xFF) / 255f
            val b = (argb and 0xFF) / 255f
            return floatArrayOf(r, g, b)
        }
    }
}

data class TeamCustomization(
    val name: String,
    val colorPresetId: String,
    val pattern: DiscPattern,
    val emblem: TeamEmblem
)

data class CustomizationConfig(
    val blueTeam: TeamCustomization = TeamCustomization(
        name = "Blue Strikers",
        colorPresetId = "electric_blue",
        pattern = DiscPattern.RING,
        emblem = TeamEmblem.SHIELD
    ),
    val orangeTeam: TeamCustomization = TeamCustomization(
        name = "Coral Blazers",
        colorPresetId = "coral_orange",
        pattern = DiscPattern.STAR,
        emblem = TeamEmblem.FLAME
    ),
    val ballSkin: BallSkin = BallSkin.CLASSIC,
    val selectedArena: ArenaId = ArenaId.SUNNY_PARK
) {
    fun bluePreset(): TeamColorPreset =
        TeamColorPreset.BLUE_PRESETS.firstOrNull { it.id == blueTeam.colorPresetId }
            ?: TeamColorPreset.BLUE_PRESETS.first()

    fun orangePreset(): TeamColorPreset =
        TeamColorPreset.ORANGE_PRESETS.firstOrNull { it.id == orangeTeam.colorPresetId }
            ?: TeamColorPreset.ORANGE_PRESETS.first()
}
