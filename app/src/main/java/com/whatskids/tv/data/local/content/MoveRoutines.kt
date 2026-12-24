package com.whatskids.tv.data.local.content

import com.whatskids.tv.domain.model.BimoPose
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.LocalizedText
import com.whatskids.tv.domain.model.MoveRoutine
import com.whatskids.tv.domain.model.MoveStep

/** Gerakan ringan tanpa alat, masing-masing sekitar satu menit. */
internal val moveRoutines: List<MoveRoutine> = listOf(
    MoveRoutine(
        CatalogId.MOVE_WARMUP,
        listOf(
            step("Berdiri tegak. Pastikan ruangmu cukup luas, ya!", "Stand up tall. Make sure you have enough space!", 8, BimoPose.STAND, BimoPose.ARMS_SIDE),
            step("Angkat tangan ke atas. Turunkan lagi.", "Lift your arms up. Bring them down.", 12, BimoPose.STAND, BimoPose.ARMS_UP),
            step("Buka tangan lebar-lebar, lalu tepuk!", "Open your arms wide, then clap!", 12, BimoPose.ARMS_SIDE, BimoPose.CLAP),
            step("Condong ke kiri, condong ke kanan.", "Lean to one side, lean to the other.", 12, BimoPose.LEAN_LEFT, BimoPose.LEAN_RIGHT),
            step("Jalan di tempat. Satu, dua! Satu, dua!", "March on the spot. One, two! One, two!", 14, BimoPose.MARCH_LEFT, BimoPose.MARCH_RIGHT),
            step("Tarik napas dalam, lalu buang pelan-pelan.", "Breathe in deep, then breathe out slowly.", 10, BimoPose.ARMS_UP, BimoPose.STAND),
        ),
    ),
    MoveRoutine(
        CatalogId.MOVE_DANCE,
        listOf(
            step("Goyang ke kiri, goyang ke kanan!", "Sway to one side, sway to the other!", 12, BimoPose.LEAN_LEFT, BimoPose.LEAN_RIGHT),
            step("Tepuk, lalu tangan ke atas!", "Clap, then hands up!", 12, BimoPose.CLAP, BimoPose.ARMS_UP),
            step("Angkat kaki bergantian!", "Lift your feet, one by one!", 12, BimoPose.MARCH_LEFT, BimoPose.MARCH_RIGHT),
            step("Jongkok, lalu lompat!", "Squat down, then jump!", 12, BimoPose.SQUAT, BimoPose.JUMP),
            step("Sekarang menari sesukamu!", "Now dance any way you like!", 16, BimoPose.ARMS_SIDE, BimoPose.LEAN_LEFT, BimoPose.ARMS_SIDE, BimoPose.LEAN_RIGHT),
        ),
    ),
    MoveRoutine(
        CatalogId.MOVE_ANIMALS,
        listOf(
            step("Lompat seperti katak!", "Jump like a frog!", 12, BimoPose.SQUAT, BimoPose.JUMP),
            step("Kepakkan sayap seperti burung!", "Flap your wings like a bird!", 12, BimoPose.ARMS_SIDE, BimoPose.ARMS_UP),
            step("Jalan besar seperti gajah!", "Walk with big steps like an elephant!", 12, BimoPose.REACH_DOWN, BimoPose.MARCH_LEFT, BimoPose.REACH_DOWN, BimoPose.MARCH_RIGHT),
            step("Lompat kecil seperti kelinci!", "Hop like a rabbit!", 12, BimoPose.STAND, BimoPose.JUMP),
            step("Goyang badan seperti bebek!", "Waddle like a duck!", 12, BimoPose.LEAN_LEFT, BimoPose.LEAN_RIGHT),
        ),
    ),
    MoveRoutine(
        CatalogId.MOVE_FOLLOW,
        listOf(
            step("Tepuk tanganmu!", "Clap your hands!", 8, BimoPose.CLAP),
            step("Tangan ke atas!", "Hands up!", 8, BimoPose.ARMS_UP),
            step("Sentuh kakimu!", "Touch your feet!", 8, BimoPose.REACH_DOWN),
            step("Rentangkan tangan!", "Stretch your arms out!", 8, BimoPose.ARMS_SIDE),
            step("Jongkok!", "Squat down!", 8, BimoPose.SQUAT),
            step("Lompat!", "Jump!", 8, BimoPose.JUMP, BimoPose.STAND),
            step("Diam seperti patung!", "Freeze like a statue!", 8, BimoPose.STAND),
        ),
    ),
    MoveRoutine(
        CatalogId.MOVE_TOGETHER,
        listOf(
            step("Ajak ayah, ibu, atau kakak. Berdiri berhadapan.", "Bring mum, dad, or a sibling. Stand face to face.", 12, BimoPose.STAND, BimoPose.ARMS_SIDE),
            step("Tepuk tangan, lalu tos bersama!", "Clap your hands, then high five!", 12, BimoPose.CLAP, BimoPose.ARMS_SIDE),
            step("Bergandengan tangan sambil jalan di tempat.", "Hold hands and march on the spot.", 14, BimoPose.MARCH_LEFT, BimoPose.MARCH_RIGHT),
            step("Jongkok bersama, berdiri bersama.", "Squat down together, stand up together.", 12, BimoPose.SQUAT, BimoPose.STAND),
            step("Peluk yang erat!", "Now a great big hug!", 10, BimoPose.ARMS_SIDE),
        ),
    ),
)

private fun step(indonesian: String, english: String, seconds: Int, vararg poses: BimoPose) =
    MoveStep(poses.toList(), LocalizedText(indonesian, english), seconds)
