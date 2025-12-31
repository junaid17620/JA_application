package com.example.jaapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity implements CategoryAdapter.OnCategoryClickListener {

    private RecyclerView categoryRecyclerView;
    private CategoryAdapter adapter;
    private List<Category> categoryList;
    private FirebaseAuth mAuth;
    private FloatingActionButton viewCartFab;
    private TextView price24kText, price22kText, price21kText;

    private static final double TROY_OUNCE_TO_GRAMS = 31.1035;
    private static final String GOLD_API_KEY = "YOUR_GOLD_API_KEY"; // Replace with your gold-api.com key
    private static final String CURRENCY_API_KEY = "b10ebc735c08c2226e556470";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();

        categoryRecyclerView = findViewById(R.id.category_recycler_view);
        categoryRecyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        categoryList = new ArrayList<>();
        adapter = new CategoryAdapter(categoryList, this);
        categoryRecyclerView.setAdapter(adapter);

        viewCartFab = findViewById(R.id.view_cart_fab);
        viewCartFab.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, CartActivity.class)));

        price24kText = findViewById(R.id.price_24k_text);
        price22kText = findViewById(R.id.price_22k_text);
        price21kText = findViewById(R.id.price_21k_text);

        loadCategories();
        fetchAndConvertGoldPrice();
    }

    private void loadCategories() {
        categoryList.add(new Category("Necklaces", R.drawable.necklace));
        categoryList.add(new Category("Rings", R.drawable.ring));
        categoryList.add(new Category("Bracelets", R.drawable.bracelet));
        categoryList.add(new Category("Men", R.drawable.man));
        adapter.notifyDataSetChanged();
    }

    private void fetchAndConvertGoldPrice() {
        new Thread(() -> {
            try {
                // Step 1: Fetch Gold Price in USD
                Retrofit goldRetrofit = new Retrofit.Builder().baseUrl("https://api.gold-api.com/").addConverterFactory(GsonConverterFactory.create()).build();
                GoldApi goldApi = goldRetrofit.create(GoldApi.class);
                Response<GoldPriceResponse> goldResponse = goldApi.getGoldPrice("XAU", GOLD_API_KEY).execute();

                if (!goldResponse.isSuccessful() || goldResponse.body() == null) {
                    throw new IOException("Failed to fetch gold price");
                }
                double pricePerOunceUSD = goldResponse.body().getPrice();

                // Step 2: Fetch USD to OMR Conversion Rate
                Retrofit currencyRetrofit = new Retrofit.Builder().baseUrl("https://v6.exchangerate-api.com/").addConverterFactory(GsonConverterFactory.create()).build();
                CurrencyApi currencyApi = currencyRetrofit.create(CurrencyApi.class);
                Response<CurrencyResponse> currencyResponse = currencyApi.getLatestRates(CURRENCY_API_KEY).execute();

                if (!currencyResponse.isSuccessful() || currencyResponse.body() == null) {
                    throw new IOException("Failed to fetch currency rate");
                }
                double omrRate = currencyResponse.body().getConversionRates().getOmr();

                // Step 3: Calculate and Display Prices in OMR
                double pricePerGramUSD = pricePerOunceUSD / TROY_OUNCE_TO_GRAMS;
                double pricePerGramOMR24k = pricePerGramUSD * omrRate;
                double pricePerGramOMR22k = pricePerGramOMR24k * (22.0 / 24.0);
                double pricePerGramOMR21k = pricePerGramOMR24k * (21.0 / 24.0);

                runOnUiThread(() -> {
                    price24kText.setText(String.format("OMR %.2f", pricePerGramOMR24k));
                    price22kText.setText(String.format("OMR %.2f", pricePerGramOMR22k));
                    price21kText.setText(String.format("OMR %.2f", pricePerGramOMR21k));
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    price24kText.setText("Error");
                    price22kText.setText("Error");
                    price21kText.setText("Error");
                    Toast.makeText(MainActivity.this, "API Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }

    @Override
    public void onCategoryClick(Category category) {
        Intent intent = new Intent(MainActivity.this, ProductListActivity.class);
        intent.putExtra("categoryName", category.getName());
        startActivity(intent);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            mAuth.signOut();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
