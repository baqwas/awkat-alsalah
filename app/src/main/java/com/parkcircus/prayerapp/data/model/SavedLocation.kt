package com.parkcircus.prayerapp.data.model

data class SavedLocation(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val lat: Double,
    val lng: Double,
    val country: String = "",
    val timezone: String = "",
    val isFavorite: Boolean = false
) {
    val latitude: Double get() = lat
    val longitude: Double get() = lng
}