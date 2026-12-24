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

/** [storyKey] berisi CatalogId.key. */
@Serializable
data class StoryRoute(val profileId: Long, val storyKey: String)

/** Lembar baru dari [templateKey], atau karya lama bila [artworkId] bukan 0. */
@Serializable
data class ArtworkRoute(val profileId: Long, val templateKey: String, val artworkId: Long = 0)

@Serializable
data class GalleryRoute(val profileId: Long)

/** [videoKey] berisi CatalogId.key. */
@Serializable
data class VideoRoute(val profileId: Long, val videoKey: String)

/** [routineKey] berisi CatalogId.key. */
@Serializable
data class MoveRoute(val profileId: Long, val routineKey: String)

/** Selalu meminta PIN. [childId] adalah anak yang ditampilkan lebih dulu, 0 untuk anak pertama. */
@Serializable
data class ParentRoute(val childId: Long = 0)

@Serializable
data class TimeUpRoute(val childId: Long)
