package com.whatskids.tv.testing

import com.whatskids.tv.domain.model.ChoiceRound
import org.junit.Assert.assertEquals

/** Tepat satu pilihan benar, dan tidak ada pilihan yang kembar. */
fun assertAnswerable(round: ChoiceRound) {
    assertEquals("Jawaban ${round.answerId}", 1, round.options.count { it.id == round.answerId })
    assertEquals(round.options.size, round.options.map { it.visual }.toSet().size)
}
