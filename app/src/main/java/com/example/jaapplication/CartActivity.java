package com.example.jaapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class CartActivity extends AppCompatActivity implements CartAdapter.OnQuantityChangeListener {

    private RecyclerView cartRecyclerView;
    private CartAdapter adapter;
    private TextView totalPriceText;
    private Button calculateTotalButton;
    public static ArrayList<CartItem> cartItems = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        cartRecyclerView = findViewById(R.id.cart_recycler_view);
        totalPriceText = findViewById(R.id.total_price_text);
        calculateTotalButton = findViewById(R.id.calculate_total_button);

        cartRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CartAdapter(cartItems, this);
        cartRecyclerView.setAdapter(adapter);

        calculateTotalButton.setOnClickListener(v -> calculateTotalPrice());
    }

    private void calculateTotalPrice() {
        double totalPrice = 0;
        for (CartItem item : cartItems) {
            totalPrice += item.getProduct().getPrice() * item.getQuantity();
        }
        totalPriceText.setText(String.format("Total: $%.2f", totalPrice));
    }

    @Override
    public void onQuantityChange() {
        adapter.notifyDataSetChanged();
        // The total price will not be updated automatically anymore.
        totalPriceText.setText("");
    }
}
