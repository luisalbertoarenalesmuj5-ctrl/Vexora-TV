package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

@Serializable
data object LiveTvRoute

@Serializable
data object MoviesRoute

@Serializable
data object SeriesRoute

@Serializable
data object SportsRoute

@Serializable
data object MyListRoute

@Serializable
data object SettingsRoute

@Serializable
data object ProfileRoute

@Serializable
data object AdminRoute

@Serializable
data object SearchRoute

@Serializable
data class SeriesDetailRoute(val seriesId: String)

@Serializable
data class PlayerRoute(
    val itemType: String, // "CHANNEL" or "EPISODE"
    val itemId: String,
    val seriesId: String? = null
)
