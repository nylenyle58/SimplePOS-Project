package com.example.simplepos;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class ManageProductsActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    ProductAdapter adapter;
    DBHelper dbHelper;
    FloatingActionButton fabAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_products);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        dbHelper = new DBHelper(this);
        recyclerView = findViewById(R.id.recyclerViewProducts);
        fabAdd = findViewById(R.id.fabAddProduct);

        if (recyclerView != null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            loadProducts();
        }

        if (fabAdd != null) {
            fabAdd.setOnClickListener(v -> showAddProductDialog());
        }
    }

    private void loadProducts() {
        List<Product> productList = dbHelper.getAllProducts();
        adapter = new ProductAdapter(this, productList, dbHelper, this::loadProducts);
        if (recyclerView != null) {
            recyclerView.setAdapter(adapter);
        }
    }

    private void showAddProductDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add New Product");

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_product, null);
        final EditText etName = view.findViewById(R.id.etProductName);
        final EditText etPrice = view.findViewById(R.id.etProductPrice);
        final EditText etStock = view.findViewById(R.id.etProductStock);

        builder.setView(view);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String name = etName.getText().toString();
            String priceStr = etPrice.getText().toString();
            String stockStr = etStock.getText().toString();

            if (name.isEmpty() || priceStr.isEmpty() || stockStr.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            double price = Double.parseDouble(priceStr);
            int stock = Integer.parseInt(stockStr);

            if (dbHelper.addProduct(name, price, stock)) {
                Toast.makeText(this, "Product Added", Toast.LENGTH_SHORT).show();
                loadProducts();
            } else {
                Toast.makeText(this, "Error Adding Product", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    public void showEditProductDialog(Product product) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Product");

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_product, null);
        final EditText etName = view.findViewById(R.id.etProductName);
        final EditText etPrice = view.findViewById(R.id.etProductPrice);
        final EditText etStock = view.findViewById(R.id.etProductStock);

        etName.setText(product.getName());
        etPrice.setText(String.valueOf(product.getPrice()));
        etStock.setText(String.valueOf(product.getStock()));

        builder.setView(view);

        builder.setPositiveButton("Update", (dialog, which) -> {
            String name = etName.getText().toString();
            String priceStr = etPrice.getText().toString();
            String stockStr = etStock.getText().toString();

            if (name.isEmpty() || priceStr.isEmpty() || stockStr.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            double price = Double.parseDouble(priceStr);
            int stock = Integer.parseInt(stockStr);

            if (dbHelper.updateProduct(product.getId(), name, price, stock)) {
                Toast.makeText(this, "Product Updated", Toast.LENGTH_SHORT).show();
                loadProducts();
            } else {
                Toast.makeText(this, "Error Updating Product", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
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