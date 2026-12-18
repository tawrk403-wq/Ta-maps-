package com.example.data.remote

import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class OsrmLaneDto(
    val indications: List<String> = emptyList(),
    val valid: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class OsrmIntersectionDto(
    val lanes: List<OsrmLaneDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class OsrmManeuverDto(
    val type: String = "continue",
    val modifier: String? = null,
    val location: List<Double> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class OsrmStepDto(
    val name: String = "",
    val distance: Double = 0.0,
    val duration: Double = 0.0,
    val maneuver: OsrmManeuverDto = OsrmManeuverDto(),
    val intersections: List<OsrmIntersectionDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class OsrmLegDto(
    val distance: Double = 0.0,
    val duration: Double = 0.0,
    val steps: List<OsrmStepDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class OsrmGeometryDto(
    val coordinates: List<List<Double>> = emptyList(),
    val type: String = "LineString",
)

@JsonClass(generateAdapter = true)
data class OsrmRouteDto(
    val distance: Double = 0.0,
    val duration: Double = 0.0,
    val geometry: OsrmGeometryDto = OsrmGeometryDto(),
    val legs: List<OsrmLegDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class OsrmResponseDto(
    val code: String = "",
    val routes: List<OsrmRouteDto> = emptyList(),
)

interface OsrmApi {
    @GET("route/v1/{profile}/{coordinates}")
    suspend fun getRoutes(
        @Path("profile") profile: String,
        @Path("coordinates") coordinates: String,
        @Query("alternatives") alternatives: Boolean = true,
        @Query("steps") steps: Boolean = true,
        @Query("geometries") geometries: String = "geojson",
        @Query("overview") overview: String = "full",
    ): OsrmResponseDto
}
