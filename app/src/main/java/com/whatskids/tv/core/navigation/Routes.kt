package com.whatskids.tv.core.navigation

import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

/** [sectionKey] berisi SectionId.key. */
@Serializable
data class SectionRoute(val sectionKey: String)
