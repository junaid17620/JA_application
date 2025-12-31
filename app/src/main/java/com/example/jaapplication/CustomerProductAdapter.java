package com.example.jaapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class CustomerProductAdapter extends RecyclerView.Adapter<CustomerProductAdapter.ProductViewHolder> {

    private List<Product> productList;
    private OnProductClickListener onProductClickListener;

    public interface OnProductClickListener {
        void onAddToCartClick(Product product, int quantity);
    }

    public CustomerProductAdapter(List<Product> productList, OnProductClickListener onProductClickListener) {
        this.productList = productList;
        this.onProductClickListener = onProductClickListener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.customer_product_item, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);
        holder.productName.setText(product.getName());
        holder.productDescription.setText(product.getDescription());
        holder.productPrice.setText(String.format("$%.2f", product.getPrice()));

        if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
            Glide.with(holder.productImage.getContext())
                    .load(product.getImageUrl())
                    .into(holder.productImage);
        }

        holder.increaseQuantityButton.setOnClickListener(v -> {
            int quantity = Integer.parseInt(holder.quantityText.getText().toString());
            quantity++;
            holder.quantityText.setText(String.valueOf(quantity));
        });

        holder.decreaseQuantityButton.setOnClickListener(v -> {
            int quantity = Integer.parseInt(holder.quantityText.getText().toString());
            if (quantity > 1) {
                quantity--;
                holder.quantityText.setText(String.valueOf(quantity));
            }
        });

        holder.addToCartButton.setOnClickListener(v -> {
            int quantity = Integer.parseInt(holder.quantityText.getText().toString());
            onProductClickListener.onAddToCartClick(product, quantity);
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {

        ImageView productImage;
        TextView productName, productDescription, productPrice, quantityText;
        TextView increaseQuantityButton, decreaseQuantityButton;
        Button addToCartButton;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            productImage = itemView.findViewById(R.id.product_image);
            productName = itemView.findViewById(R.id.product_name);
            productDescription = itemView.findViewById(R.id.product_description);
            productPrice = itemView.findViewById(R.id.product_price);
            quantityText = itemView.findViewById(R.id.quantity_text);
            increaseQuantityButton = itemView.findViewById(R.id.increase_quantity_button);
            decreaseQuantityButton = itemView.findViewById(R.id.decrease_quantity_button);
            addToCartButton = itemView.findViewById(R.id.add_to_cart_button);
        }
    }
}