package com.example.jaapplication;

import com.google.gson.annotations.SerializedName;

public class GoldPriceResponse {
    @SerializedName("price")
    private double price;

    public double getPrice() {
        return price;
    }
}
