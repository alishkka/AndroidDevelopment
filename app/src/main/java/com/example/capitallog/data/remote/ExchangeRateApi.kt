package com.example.capitallog.data.remote

import retrofit2.http.GET
import retrofit2.http.Path

// Data / remote
// Retrofit API: free exchange rates, no key needed.
// Base URL: https://open.er-api.com/
interface ExchangeRateApi {

    // GET https://open.er-api.com/v6/latest/USD
    @GET("v6/latest/{base}")
    suspend fun getLatestRates(
        @Path("base") base: String = "USD"
    ): ExchangeRatesDto
}
