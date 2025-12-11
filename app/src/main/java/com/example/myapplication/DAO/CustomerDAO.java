package com.example.myapplication.DAO;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.myapplication.database.DBHelper;
import com.example.myapplication.model.Customer;

import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    SQLiteDatabase db;

    public CustomerDAO(Context context) {
        db = new DBHelper(context).getWritableDatabase();
    }
    private String now() {
        return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                .format(new java.util.Date());
    }

    // Get customer by phone
    public Customer getCustomer(String phone) {
        Cursor c = db.rawQuery(
                "SELECT * FROM customers WHERE phone=?",
                new String[]{phone}
        );

        if (c.moveToFirst()) {
            Customer cust = new Customer(
                    c.getInt(c.getColumnIndexOrThrow("id")),
                    c.getString(c.getColumnIndexOrThrow("phone")),
                    c.getInt(c.getColumnIndexOrThrow("point")),
                    c.getString(c.getColumnIndexOrThrow("created_at")),
                    c.getString(c.getColumnIndexOrThrow("updated_at")),
                    c.getString(c.getColumnIndexOrThrow("note"))
            );
            c.close();
            return cust;
        }

        c.close();
        return null;
    }

    public boolean insertOrUpdate(Customer c) {
        if (c == null) return false;

        Customer existing = getCustomer(c.getPhone());

        ContentValues values = new ContentValues();
        values.put("phone", c.getPhone());
        values.put("point", c.getPoint());
        values.put("note", c.getNote());

        // keep dates from XML if provided
        values.put("updated_at",
                c.getUpdatedAt() == null ? now() : c.getUpdatedAt()
        );

        if (existing == null) {
            values.put("created_at",
                    c.getCreatedAt() == null ? now() : c.getCreatedAt()
            );
            return db.insert("customers", null, values) > 0;
        } else {
            return db.update("customers", values, "phone=?", new String[]{c.getPhone()}) > 0;
        }
    }



    public boolean addPoint(String phone, int pointAdd, String note) {
        Customer c = getCustomer(phone);

        ContentValues values = new ContentValues();
        values.put("phone", phone);
        values.put("point", (c == null ? 0 : c.getPoint()) + pointAdd);
        values.put("updated_at", now());
        values.put("note", note);

        if (c == null) {
            values.put("created_at", now());
            return db.insert("customers", null, values) > 0;
        }
        return db.update("customers", values, "phone=?", new String[]{phone}) > 0;
    }


    // Use points
    public boolean usePoint(String phone, int pointUsed, String note) {
        Customer c = getCustomer(phone);
        if (c == null) return false;
        if (c.getPoint() < pointUsed) return false;

        ContentValues values = new ContentValues();
        values.put("point", c.getPoint() - pointUsed);
        values.put("updated_at", now());
        values.put("note", note);

        return db.update("customers", values, "phone=?", new String[]{phone}) > 0;
    }


    // List all
    public List<Customer> getAll() {
        List<Customer> list = new ArrayList<>();
        Cursor c = db.rawQuery("SELECT * FROM customers ORDER BY updated_at DESC", null);

        while (c.moveToNext()) {
            list.add(new Customer(
                    c.getInt(c.getColumnIndexOrThrow("id")),
                    c.getString(c.getColumnIndexOrThrow("phone")),
                    c.getInt(c.getColumnIndexOrThrow("point")),
                    c.getString(c.getColumnIndexOrThrow("created_at")),
                    c.getString(c.getColumnIndexOrThrow("updated_at")),
                    c.getString(c.getColumnIndexOrThrow("note"))
            ));
        }
        c.close();
        return list;
    }
}
