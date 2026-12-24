package com.whatskids.tv.core.navigation

import kotlinx.serialization.Serializable

@Serializable
data object SplashRoute

@Serializable
data object WelcomeRoute

@Serializable
data object ProfilesRoute

@Serializable
data object AddProfileRoute

@Serializable
data class HomeRoute(val profileId: Long)

@Serializable
data class LearningRoute(val profileId: Long)

/** [topicKey] berisi CatalogId.key. */
@Serializable
data class LessonRoute(val profileId: Long, val topicKey: String)

/** [itemKey] berisi CatalogId.key. */
@Serializable
data class ComingSoonRoute(val itemKey: String)

@Serializable
data object ParentRoute
