package com.example.simplepos;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class DashboardActivity extends AppCompatActivity {

    TextView tvWelcomeUser;
    CardView cardNewSale, cardManageProducts, cardSalesReport;
    FloatingActionButton fabNewSale;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        tvWelcomeUser = findViewById(R.id.tvWelcomeUser);
        cardNewSale = findViewById(R.id.cardNewSale);
        cardManageProducts = findViewById(R.id.cardManageProducts);
        cardSalesReport = findViewById(R.id.cardSalesReport);
        fabNewSale = findViewById(R.id.fabNewSale);

        // Get Username from Session
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
        String username = sharedPreferences.getString("username", "User");
        tvWelcomeUser.setText("Welcome, " + username);

        // Navigation
        cardNewSale.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, NewSaleActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        cardManageProducts.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, ManageProductsActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        cardSalesReport.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, SalesReportActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        fabNewSale.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, NewSaleActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.dashboard_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            logout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void logout() {
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();

        Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}