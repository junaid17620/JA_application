package com.example.jaapplication;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Path;

public interface GoldApi {
    @GET("price/{symbol}")
    Call<GoldPriceResponse> getGoldPrice(
        @Path("symbol") String symbol,
        @Header("x-access-token") String apiKey
    );
}
