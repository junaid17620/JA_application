package com.example.jaapplication

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Path

interface CurrencyApi {
    @GET("v6/{apiKey}/latest/USD")
    fun getLatestRates(@Path("apiKey") apiKey: String): Call<CurrencyResponse>
}
