package com.example.jaapplication

import com.google.gson.annotations.SerializedName

data class CurrencyResponse(
    @SerializedName("conversion_rates")
    val conversionRates: ConversionRates
)

data class ConversionRates(
    @SerializedName("OMR")
    val omr: Double,
    @SerializedName("USD")
    val usd: Double
    // Add other currencies here if needed
)
