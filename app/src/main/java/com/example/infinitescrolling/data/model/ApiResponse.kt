package com.example.infinitescrolling.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse(
    val results: List<UserResult>
)

@Serializable
data class UserResult(
    val name: Name,
    val email: String,
    val location: LocationData,
    val picture: Picture,
    val nat: String
)

@Serializable
data class Name(
    val title: String,
    val first: String,
    val last: String
)

@Serializable
data class LocationData(
    val city: String,
    val country: String
)

@Serializable
data class Picture(
    val large: String,
    val medium: String,
    val thumbnail: String
)
