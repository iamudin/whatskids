package com.whatskids.tv.domain.model

/** [key] tersimpan di database, jadi jangan diubah setelah rilis. */
enum class AgeGroup(val key: String, val minAge: Int, val maxAge: Int) {
    TWO_TO_THREE("2-3", 2, 3),
    FOUR_TO_FIVE("4-5", 4, 5),
}
