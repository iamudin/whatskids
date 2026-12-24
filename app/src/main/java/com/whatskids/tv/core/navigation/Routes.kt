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

/** [sectionKey] berisi CatalogId.key dari sebuah bagian menu utama. */
@Serializable
data class BrowseRoute(val profileId: Long, val sectionKey: String)

/** [topicKey] berisi CatalogId.key. */
@Serializable
data class LessonRoute(val profileId: Long, val topicKey: String)

/** [gameKey] berisi CatalogId.key. */
@Serializable
data class GameRoute(val profileId: Long, val gameKey: String)

/** [itemKey] berisi CatalogId.key. */
@Serializable
data class ComingSoonRoute(val itemKey: String)

@Serializable
data object ParentRoute
