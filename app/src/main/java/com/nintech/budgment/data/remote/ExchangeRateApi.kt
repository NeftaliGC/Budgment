package com.nintech.budgment.data.remote

import androidx.annotation.Keep
import retrofit2.http.GET
import retrofit2.http.Query

/** Gson la crea por reflexión: sin @Keep, R8 la elimina en release y la descarga falla. */
@Keep
data class FrankfurterResponse(
    val base: String,
    val date: String,
    val rates: Map<String, Double>
)

interface ExchangeRateApi {
    @GET("latest")
    suspend fun getLatestRates(
        @Query("from") from: String,
        @Query("symbols") symbols: String
    ): FrankfurterResponse
}