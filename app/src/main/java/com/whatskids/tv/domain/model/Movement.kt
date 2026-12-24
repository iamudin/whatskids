package com.whatskids.tv.domain.model

enum class BimoPose {
    STAND, ARMS_UP, ARMS_SIDE, SQUAT, JUMP, MARCH_LEFT, MARCH_RIGHT, LEAN_LEFT, LEAN_RIGHT, CLAP, REACH_DOWN,
}

/** Bimo berganti-ganti [poses] selama [seconds] detik. */
data class MoveStep(
    val poses: List<BimoPose>,
    val text: LocalizedText,
    val seconds: Int = 10,
)

data class MoveRoutine(val id: CatalogId, val steps: List<MoveStep>)
