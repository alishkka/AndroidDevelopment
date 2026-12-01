package com.example.capitallog.data.remote

import com.google.gson.annotations.SerializedName

// Data / remote
// What the API returns (JSON -> this class). Only the fields we need.
data class ExchangeRatesDto(
    @SerializedName("result") val result: String?,
    @SerializedName("base_code") val baseCode: String?,
    @SerializedName("time_last_update_utc") val updatedAt: String?,
    @SerializedName("rates") val rates: Map<String, Double>?,
)
