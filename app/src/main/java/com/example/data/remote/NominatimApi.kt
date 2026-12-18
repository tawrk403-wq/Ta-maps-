package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class NominatimAddressDto(
    val city: String? = null,
    val town: String? = null,
    val village: String? = null,
    val state: String? = null,
    val road: String? = null,
    val suburb: String? = null,
    val country: String? = null,
)

@JsonClass(generateAdapter = true)
data class NominatimExtraTagsDto(
    @Json(name = "opening_hours") val openingHours: String? = null,
    val phone: String? = null,
    val website: String? = null,
)

@JsonClass(generateAdapter = true)
data class NominatimPlaceDto(
    @Json(name = "place_id") val placeId: Long = 0L,
    val lat: String = "0.0",
    val lon: String = "0.0",
    @Json(name = "display_name") val displayName: String = "",
    val name: String? = null,
    val category: String? = null,
    val type: String? = null,
    val address: NominatimAddressDto? = null,
    val extratags: NominatimExtraTagsDto? = null,
)

interface NominatimApi {
    @GET("search")
    suspend fun searchPakistan(
        @Query("q") query: String,
        @Query("format") format: String = "jsonv2",
        @Query("countrycodes") countryCodes: String = "pk",
        @Query("addressdetails") addressDetails: Int = 1,
        @Query("extratags") extraTags: Int = 1,
        @Query("limit") limit: Int = 20,
    ): List<NominatimPlaceDto>

    @GET("reverse")
    suspend fun reverseGeocode(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("format") format: String = "jsonv2",
        @Query("addressdetails") addressDetails: Int = 1,
    ): NominatimPlaceDto
}
