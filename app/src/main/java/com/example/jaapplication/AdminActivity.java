package com.example.jaapplication;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class AdminActivity extends AppCompatActivity implements ProductAdapter.OnItemClickListener {

    private EditText productNameInput, productDescriptionInput, productPriceInput, productImageUrlInput;
    private Button addButton, updateButton, deleteButton, viewButton, resetButton;
    private Spinner categorySpinner;
    private RecyclerView recordsRecyclerView;
    private DatabaseReference mDatabase;
    private ProductAdapter adapter;
    private List<Product> productList;
    private Product selectedProduct;
    private String selectedCategory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        mDatabase = FirebaseDatabase.getInstance().getReference("products");

        productNameInput = findViewById(R.id.product_name_input);
        productDescriptionInput = findViewById(R.id.product_description_input);
        productPriceInput = findViewById(R.id.product_price_input);
        productImageUrlInput = findViewById(R.id.product_image_url_input);
        categorySpinner = findViewById(R.id.category_spinner);
        addButton = findViewById(R.id.add_button);
        updateButton = findViewById(R.id.update_button);
        deleteButton = findViewById(R.id.delete_button);
        viewButton = findViewById(R.id.view_button);
        resetButton = findViewById(R.id.reset_button);
        recordsRecyclerView = findViewById(R.id.records_recycler_view);

        recordsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        productList = new ArrayList<>();
        adapter = new ProductAdapter(productList, this);
        recordsRecyclerView.setAdapter(adapter);

        setupCategorySpinner();

        addButton.setOnClickListener(v -> addProduct());
        updateButton.setOnClickListener(v -> updateProduct());
        deleteButton.setOnClickListener(v -> deleteProduct());
        viewButton.setOnClickListener(v -> viewProduct());
        resetButton.setOnClickListener(v -> clearInputFields());

        fetchProducts();
    }

    private void setupCategorySpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.categories_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(adapter);
        categorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedCategory = parent.getItemAtPosition(position).toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }

    private void fetchProducts() {
        mDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                productList.clear();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    Product product = dataSnapshot.getValue(Product.class);
                    product.setId(dataSnapshot.getKey());
                    productList.add(product);
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(AdminActivity.this, "Failed to load products.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addProduct() {
        String name = productNameInput.getText().toString().trim();
        String description = productDescriptionInput.getText().toString().trim();
        String priceStr = productPriceInput.getText().toString().trim();
        String imageUrl = productImageUrlInput.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(description) || TextUtils.isEmpty(priceStr)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double price = Double.parseDouble(priceStr);
        String productId = mDatabase.push().getKey();
        Product product = new Product(name, description, price, imageUrl, selectedCategory);

        mDatabase.child(productId).setValue(product);
        clearInputFields();
    }

    private void updateProduct() {
        String name = productNameInput.getText().toString().trim();
        String description = productDescriptionInput.getText().toString().trim();
        String priceStr = productPriceInput.getText().toString().trim();
        String imageUrl = productImageUrlInput.getText().toString().trim();

        if (selectedProduct == null) {
            Toast.makeText(this, "Please select a product to update", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(description) || TextUtils.isEmpty(priceStr)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double price = Double.parseDouble(priceStr);
        Product product = new Product(name, description, price, imageUrl, selectedCategory);

        mDatabase.child(selectedProduct.getId()).setValue(product);
        clearInputFields();
    }

    private void deleteProduct() {
        if (selectedProduct == null) {
            Toast.makeText(this, "Please select a product to delete", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Delete Product")
                .setMessage("Are you sure you want to delete this product?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    mDatabase.child(selectedProduct.getId()).removeValue();
                    clearInputFields();
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void viewProduct() {
        if (selectedProduct != null) {
            productNameInput.setText(selectedProduct.getName());
            productDescriptionInput.setText(selectedProduct.getDescription());
            productPriceInput.setText(String.valueOf(selectedProduct.getPrice()));
            productImageUrlInput.setText(selectedProduct.getImageUrl());
            selectCategoryInSpinner(selectedProduct.getCategory());
        } else {
            Toast.makeText(this, "Please select a product to view", Toast.LENGTH_SHORT).show();
        }
    }

    private void selectCategoryInSpinner(String category) {
        ArrayAdapter<CharSequence> adapter = (ArrayAdapter<CharSequence>) categorySpinner.getAdapter();
        if (category != null) {
            int spinnerPosition = adapter.getPosition(category);
            categorySpinner.setSelection(spinnerPosition);
        }
    }

    private void clearInputFields() {
        productNameInput.setText("");
        productDescriptionInput.setText("");
        productPriceInput.setText("");
        productImageUrlInput.setText("");
        selectedProduct = null;
        categorySpinner.setSelection(0);
    }

    @Override
    public void onItemClick(Product product) {
        selectedProduct = product;
        Toast.makeText(this, "Selected: " + product.getName(), Toast.LENGTH_SHORT).show();
    }
}
