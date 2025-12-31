package com.example.jaapplication;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface CurrencyApi {
    @GET("v6/{apiKey}/latest/USD")
    Call<CurrencyResponse> getLatestRates(@Path("apiKey") String apiKey);
}
