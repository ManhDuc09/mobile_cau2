package com.example.myapplication.DAO;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.myapplication.database.DBHelper;
import com.example.myapplication.model.User;

public class UserDAO {

    private SQLiteDatabase db;

    public UserDAO(Context context) {
        db = new DBHelper(context).getWritableDatabase();
    }

    // --------------------------
    // LOGIN
    // --------------------------
    public User login(String username, String password) {
        Cursor c = db.rawQuery(
                "SELECT * FROM users WHERE username=? AND password=?",
                new String[]{username, password}
        );

        if (c.moveToFirst()) {
            User u = new User(
                    c.getInt(c.getColumnIndexOrThrow("id")),
                    c.getString(c.getColumnIndexOrThrow("username")),
                    c.getString(c.getColumnIndexOrThrow("password"))
            );
            c.close();
            return u;
        }

        c.close();
        return null;
    }

    public boolean updatePassword(String username, String newPass) {
        ContentValues cv = new ContentValues();
        cv.put("password", newPass);

        int rows = db.update("users", cv, "username=?", new String[]{username});
        return rows > 0;
    }

    public User getUserByUsername(String username) {
        Cursor c = db.rawQuery(
                "SELECT * FROM users WHERE username=?",
                new String[]{username}
        );

        if (c.moveToFirst()) {
            User u = new User(
                    c.getInt(c.getColumnIndexOrThrow("id")),
                    c.getString(c.getColumnIndexOrThrow("username")),
                    c.getString(c.getColumnIndexOrThrow("password"))
            );
            c.close();
            return u;
        }

        c.close();
        return null;
    }




}
