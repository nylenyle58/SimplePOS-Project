package com.example.simplepos;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NewSaleActivity extends AppCompatActivity {

    Spinner spinnerProducts;
    TextView tvPrice, tvCurrentStock, tvTotalAmount;
    TextInputEditText etQuantity;
    MaterialButton btnConfirmSale, btnAddToCart;
    RecyclerView recyclerViewCart;
    
    DBHelper dbHelper;
    List<Product> productList;
    Product selectedProduct;
    
    List<CartItem> cartItems = new ArrayList<>();
    CartAdapter cartAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_sale);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DBHelper(this);
        spinnerProducts = findViewById(R.id.spinnerProducts);
        tvPrice = findViewById(R.id.tvPrice);
        tvCurrentStock = findViewById(R.id.tvCurrentStock);
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        etQuantity = findViewById(R.id.etQuantity);
        btnConfirmSale = findViewById(R.id.btnConfirmSale);
        btnAddToCart = findViewById(R.id.btnAddToCart);
        recyclerViewCart = findViewById(R.id.recyclerViewCart);

        // Setup Cart RecyclerView
        recyclerViewCart.setLayoutManager(new LinearLayoutManager(this));
        cartAdapter = new CartAdapter(this, cartItems, this::updateTotalAmount);
        recyclerViewCart.setAdapter(cartAdapter);

        loadProducts();

        btnAddToCart.setOnClickListener(v -> addToCart());
        btnConfirmSale.setOnClickListener(v -> processCheckout());
    }

    private void loadProducts() {
        productList = dbHelper.getAllProducts();
        ArrayAdapter<Product> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, productList);
        spinnerProducts.setAdapter(adapter);

        spinnerProducts.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedProduct = productList.get(position);
                tvPrice.setText(String.format("Price: ₱%.2f", selectedProduct.getPrice()));
                tvCurrentStock.setText("Stock: " + selectedProduct.getStock());
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void addToCart() {
        if (selectedProduct == null) return;

        String qtyStr = etQuantity.getText().toString();
        if (qtyStr.isEmpty()) {
            etQuantity.setError("Enter quantity");
            return;
        }

        int qty = Integer.parseInt(qtyStr);

        if (qty <= 0) {
            etQuantity.setError("Invalid quantity");
            return;
        }

        if (qty > selectedProduct.getStock()) {
            etQuantity.setError("Insufficient stock");
            return;
        }
        
        // Check if item already in cart, if so update quantity
        boolean exists = false;
        for (CartItem item : cartItems) {
            if (item.getProduct().getId() == selectedProduct.getId()) {
                int newQty = item.getQuantity() + qty;
                if (newQty > selectedProduct.getStock()) {
                    Toast.makeText(this, "Total quantity exceeds stock!", Toast.LENGTH_SHORT).show();
                    return;
                }
                item.setQuantity(newQty);
                exists = true;
                break;
            }
        }
        
        if (!exists) {
            cartItems.add(new CartItem(selectedProduct, qty));
        }

        cartAdapter.notifyDataSetChanged();
        updateTotalAmount();
        etQuantity.setText("");
        Toast.makeText(this, "Added to Cart", Toast.LENGTH_SHORT).show();
    }

    private void updateTotalAmount() {
        double total = 0;
        for (CartItem item : cartItems) {
            total += item.getTotalAmount();
        }
        tvTotalAmount.setText(String.format("₱%.2f", total));
    }

    private void processCheckout() {
        if (cartItems.isEmpty()) {
            Toast.makeText(this, "Cart is empty!", Toast.LENGTH_SHORT).show();
            return;
        }

        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
        boolean allSuccess = true;

        for (CartItem item : cartItems) {
            boolean success = dbHelper.addSale(item.getProduct().getId(), item.getQuantity(), item.getTotalAmount(), timestamp);
            if (success) {
                // Update local stock for next items in cart if duplicates exist (though UI prevents this)
                // Better: update DB stock immediately
                int newStock = item.getProduct().getStock() - item.getQuantity();
                dbHelper.updateStock(item.getProduct().getId(), newStock);
            } else {
                allSuccess = false;
            }
        }

        if (allSuccess) {
            showSuccessDialog();
        } else {
            Toast.makeText(this, "Some items failed to process.", Toast.LENGTH_SHORT).show();
        }
    }

    private void showSuccessDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Success")
                .setMessage("Checkout completed successfully!")
                .setPositiveButton("OK", (dialog, which) -> {
                    cartItems.clear();
                    cartAdapter.notifyDataSetChanged();
                    updateTotalAmount();
                    loadProducts(); // Refresh stock
                })
                .setCancelable(false)
                .show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}