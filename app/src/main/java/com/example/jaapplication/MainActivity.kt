package com.example.jaapplication

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : AppCompatActivity() {

    private lateinit var priceDisplayText: TextView

    // Conversion factor: 1 troy ounce = 31.1035 grams
    private val TROY_OUNCE_TO_GRAMS = 31.1035
    private val API_KEY = "b10ebc735c08c2226e556470"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        priceDisplayText = findViewById(R.id.price_display_text)

        fetchPrices()
    }

    private fun fetchPrices() {
        GlobalScope.launch(Dispatchers.IO) {
            try {
                // 1. Fetch Metal Prices in USD
                val url = URL("https://api.metals.live/v1/spot")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "GET"

                val reader = BufferedReader(InputStreamReader(conn.inputStream))
                val content = StringBuilder()
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    content.append(line)
                }
                reader.close()
                conn.disconnect()

                val jsonArray = JSONArray(content.toString())

                var goldPricePerOunce = 0.0
                var silverPricePerOunce = 0.0

                for (i in 0 until jsonArray.length()) {
                    val metalArray = jsonArray.getJSONArray(i)
                    if (metalArray.length() >= 2) {
                        val metalName = metalArray.getString(0)
                        val metalPrice = metalArray.getDouble(1)
                        if (metalName.equals("gold", ignoreCase = true)) {
                            goldPricePerOunce = metalPrice
                        } else if (metalName.equals("silver", ignoreCase = true)) {
                            silverPricePerOunce = metalPrice
                        }
                    }
                }

                // 2. Fetch Currency Conversion Rate (USD to OMR)
                val retrofit = Retrofit.Builder()
                    .baseUrl("https://v6.exchangerate-api.com/")
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                val currencyApi = retrofit.create(CurrencyApi::class.java)
                val currencyResponse = currencyApi.getLatestRates(API_KEY).execute().body()
                val omrRate = currencyResponse?.conversionRates?.omr ?: 0.0

                if (omrRate == 0.0) throw Exception("Failed to get conversion rate")

                // 3. Convert and Format Prices
                val goldPricePerGramUsd = goldPricePerOunce / TROY_OUNCE_TO_GRAMS
                val silverPricePerGramUsd = silverPricePerOunce / TROY_OUNCE_TO_GRAMS

                val goldPricePerGramOmr = goldPricePerGramUsd * omrRate
                val silverPricePerGramOmr = silverPricePerGramUsd * omrRate

                val displayText = String.format(
                    "Gold: OMR %.2f / gram\nSilver: OMR %.2f / gram",
                    goldPricePerGramOmr,
                    silverPricePerGramOmr
                )

                withContext(Dispatchers.Main) {
                    priceDisplayText.text = displayText
                }

            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    priceDisplayText.text = "Error fetching prices"
                    Toast.makeText(this@MainActivity, "API Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}