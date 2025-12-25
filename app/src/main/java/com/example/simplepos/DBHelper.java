package com.example.simplepos;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class DBHelper extends SQLiteOpenHelper {

    public static final String DBNAME = "SimplePOS.db";

    public DBHelper(Context context) {
        super(context, DBNAME, null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase MyDB) {
        MyDB.execSQL("create Table users(id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT unique, password TEXT)");
        MyDB.execSQL("create Table products(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, price REAL, stock INTEGER)");
        MyDB.execSQL("create Table sales(id INTEGER PRIMARY KEY AUTOINCREMENT, productId INTEGER, quantity INTEGER, totalAmount REAL, timestamp TEXT, FOREIGN KEY(productId) REFERENCES products(id))");

        // Pre-populate products
        insertInitialProducts(MyDB);
    }

    private void insertInitialProducts(SQLiteDatabase db) {
        String[][] products = {
                {"Bottled Water", "20", "50"},
                {"Soft Drink (Can)", "35", "40"},
                {"Cup Noodles", "30", "35"},
                {"Biscuits", "15", "60"},
                {"Coffee Sachet", "12", "80"},
                {"Shampoo Sachet", "10", "100"},
                {"Bath Soap", "35", "30"},
                {"Bread Loaf", "55", "20"},
                {"Chips", "25", "45"},
                {"Milk Drink", "28", "25"}
        };

        for (String[] p : products) {
            ContentValues contentValues = new ContentValues();
            contentValues.put("name", p[0]);
            contentValues.put("price", Double.parseDouble(p[1]));
            contentValues.put("stock", Integer.parseInt(p[2]));
            db.insert("products", null, contentValues);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase MyDB, int oldVersion, int newVersion) {
        MyDB.execSQL("drop Table if exists users");
        MyDB.execSQL("drop Table if exists products");
        MyDB.execSQL("drop Table if exists sales");
        onCreate(MyDB);
    }

    // User Methods
    public Boolean registerUser(String username, String password) {
        SQLiteDatabase MyDB = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("username", username);
        contentValues.put("password", password);
        long result = MyDB.insert("users", null, contentValues);
        return result != -1;
    }

    public Boolean checkUsernameExists(String username) {
        SQLiteDatabase MyDB = this.getWritableDatabase();
        Cursor cursor = MyDB.rawQuery("Select * from users where username = ?", new String[]{username});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public Boolean checkUserLogin(String username, String password) {
        SQLiteDatabase MyDB = this.getWritableDatabase();
        Cursor cursor = MyDB.rawQuery("Select * from users where username = ? and password = ?", new String[]{username, password});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    // Product Methods
    public boolean addProduct(String name, double price, int stock) {
        SQLiteDatabase MyDB = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("name", name);
        contentValues.put("price", price);
        contentValues.put("stock", stock);
        long result = MyDB.insert("products", null, contentValues);
        return result != -1;
    }

    public boolean updateProduct(int id, String name, double price, int stock) {
        SQLiteDatabase MyDB = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("name", name);
        contentValues.put("price", price);
        contentValues.put("stock", stock);
        long result = MyDB.update("products", contentValues, "id=?", new String[]{String.valueOf(id)});
        return result != -1;
    }

    public boolean deleteProduct(int id) {
        SQLiteDatabase MyDB = this.getWritableDatabase();
        long result = MyDB.delete("products", "id=?", new String[]{String.valueOf(id)});
        return result != -1;
    }

    public List<Product> getAllProducts() {
        List<Product> productList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM products", null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String name = cursor.getString(1);
                double price = cursor.getDouble(2);
                int stock = cursor.getInt(3);
                productList.add(new Product(id, name, price, stock));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return productList;
    }

    public boolean updateStock(int productId, int newStock) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("stock", newStock);
        return db.update("products", values, "id=?", new String[]{String.valueOf(productId)}) > 0;
    }

    // Sales Methods
    public boolean addSale(int productId, int quantity, double totalAmount, String timestamp) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("productId", productId);
        values.put("quantity", quantity);
        values.put("totalAmount", totalAmount);
        values.put("timestamp", timestamp);
        long result = db.insert("sales", null, values);
        return result != -1;
    }

    public List<Sale> getAllSales() {
        List<Sale> salesList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT sales.id, products.name, sales.quantity, sales.totalAmount, sales.timestamp " +
                "FROM sales JOIN products ON sales.productId = products.id ORDER BY sales.timestamp DESC";
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String name = cursor.getString(1);
                int quantity = cursor.getInt(2);
                double total = cursor.getDouble(3);
                String time = cursor.getString(4);
                salesList.add(new Sale(id, name, quantity, total, time));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return salesList;
    }

    public List<Sale> getSalesByDateRange(String startDate, String endDate) {
        List<Sale> salesList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        // Assuming timestamp is in format 'yyyy-MM-dd HH:mm:ss'
        // We filter by comparing string representation
        String query = "SELECT sales.id, products.name, sales.quantity, sales.totalAmount, sales.timestamp " +
                "FROM sales JOIN products ON sales.productId = products.id " +
                "WHERE date(sales.timestamp) BETWEEN ? AND ? " +
                "ORDER BY sales.timestamp DESC";
        Cursor cursor = db.rawQuery(query, new String[]{startDate, endDate});

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String name = cursor.getString(1);
                int quantity = cursor.getInt(2);
                double total = cursor.getDouble(3);
                String time = cursor.getString(4);
                salesList.add(new Sale(id, name, quantity, total, time));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return salesList;
    }
}