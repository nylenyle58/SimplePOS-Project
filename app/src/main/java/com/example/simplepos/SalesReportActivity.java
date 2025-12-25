package com.example.simplepos;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SalesReportActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    TextView tvNoSales, tvTotalSales, tvTotalItems, tvTopProduct;
    Spinner spinnerFilter;
    ImageView btnDateRange;
    SaleAdapter adapter;
    DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sales_report);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DBHelper(this);
        recyclerView = findViewById(R.id.recyclerViewSales);
        tvNoSales = findViewById(R.id.tvNoSales);
        tvTotalSales = findViewById(R.id.tvTotalSales);
        tvTotalItems = findViewById(R.id.tvTotalItems);
        tvTopProduct = findViewById(R.id.tvTopProduct);
        spinnerFilter = findViewById(R.id.spinnerFilter);
        btnDateRange = findViewById(R.id.btnDateRange);
        
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        setupFilterSpinner();

        btnDateRange.setOnClickListener(v -> showDateRangePicker());
    }

    private void setupFilterSpinner() {
        String[] filters = {"All Time", "Today", "This Week", "This Month"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, filters);
        spinnerFilter.setAdapter(adapter);

        spinnerFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                switch (position) {
                    case 0: loadSales(null, null); break; // All Time
                    case 1: filterByDate("day"); break;
                    case 2: filterByDate("week"); break;
                    case 3: filterByDate("month"); break;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void filterByDate(String type) {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String endDate = sdf.format(calendar.getTime());
        String startDate = "";

        if (type.equals("day")) {
            startDate = endDate;
        } else if (type.equals("week")) {
            calendar.add(Calendar.DAY_OF_YEAR, -7);
            startDate = sdf.format(calendar.getTime());
        } else if (type.equals("month")) {
            calendar.add(Calendar.MONTH, -1);
            startDate = sdf.format(calendar.getTime());
        }

        loadSales(startDate, endDate);
    }

    private void showDateRangePicker() {
        // Simple implementation: Just pick start date, then assume end date is today for simplicity in this snippet
        // Or implement a Range Date Picker. For now, let's pick a specific single date to filter "Sales on this date"
        // or just let the user know this is for custom range.
        
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year1, monthOfYear, dayOfMonth) -> {
                    Calendar selectedDate = Calendar.getInstance();
                    selectedDate.set(year1, monthOfYear, dayOfMonth);
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    String date = sdf.format(selectedDate.getTime());
                    loadSales(date, date); // Filter for that single day
                    Toast.makeText(this, "Showing sales for: " + date, Toast.LENGTH_SHORT).show();
                }, year, month, day);
        datePickerDialog.show();
    }

    private void loadSales(String startDate, String endDate) {
        List<Sale> saleList;
        if (startDate == null || endDate == null) {
            saleList = dbHelper.getAllSales();
        } else {
            saleList = dbHelper.getSalesByDateRange(startDate, endDate);
        }

        updateStatistics(saleList);

        if (saleList.isEmpty()) {
            tvNoSales.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvNoSales.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            adapter = new SaleAdapter(this, saleList);
            recyclerView.setAdapter(adapter);
        }
    }

    private void updateStatistics(List<Sale> sales) {
        double totalSales = 0;
        int totalItems = 0;
        Map<String, Integer> productCount = new HashMap<>();

        for (Sale sale : sales) {
            totalSales += sale.getTotalAmount();
            totalItems += sale.getQuantity();
            
            // Count for top product
            String prodName = sale.getProductName();
            productCount.put(prodName, productCount.getOrDefault(prodName, 0) + sale.getQuantity());
        }

        tvTotalSales.setText(String.format("₱%.2f", totalSales));
        tvTotalItems.setText(String.valueOf(totalItems));

        String topProduct = "-";
        int maxSold = 0;
        for (Map.Entry<String, Integer> entry : productCount.entrySet()) {
            if (entry.getValue() > maxSold) {
                maxSold = entry.getValue();
                topProduct = entry.getKey();
            }
        }
        tvTopProduct.setText(topProduct + " (" + maxSold + ")");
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