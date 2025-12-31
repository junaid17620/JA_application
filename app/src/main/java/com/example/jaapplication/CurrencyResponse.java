package com.example.jaapplication;

import com.google.gson.annotations.SerializedName;

public class CurrencyResponse {
    @SerializedName("conversion_rates")
    private ConversionRates conversionRates;

    public ConversionRates getConversionRates() {
        return conversionRates;
    }
}

class ConversionRates {
    @SerializedName("OMR")
    private double omr;

    public double getOmr() {
        return omr;
    }
}
