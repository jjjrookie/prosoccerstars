package com.example.gameplay

enum class TutorialStep(
    val stepIndex: Int,
    val title: String,
    val instruction: String
) {
    SELECT_DISC(1, "Select Your Disc", "Touch and hold any glowing Blue disc on your team."),
    DRAG_BACK(2, "Pull Back to Aim", "Drag your finger backward like a slingshot toward the left."),
    AIM_AND_POWER(3, "Adjust Direction & Power", "Watch the 3D arrow & power bar. Longer pulls shoot harder!"),
    RELEASE_TO_HIT_BALL(4, "Strike the Ball", "Release your finger to launch your disc and hit the soccer ball!"),
    SCORE_GOAL(5, "Score a Goal", "Drive the ball into the Orange goal on the right to score!"),
    DEFEND_GOAL(6, "Defend Your Goal", "Great! Now position a disc between the ball and your goal to block.");

    fun next(): TutorialStep? = entries.getOrNull(ordinal + 1)
}
