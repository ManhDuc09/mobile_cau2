package com.example.myapplication.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.DAO.UserDAO;
import com.example.myapplication.database.DBHelper;
import com.example.myapplication.model.User;

public class LoginActivity extends AppCompatActivity {

    EditText edtUsername, edtPassword;
    Button btnLogin;

    DBHelper dbHelper;
    UserDAO userDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        edtUsername = findViewById(R.id.edtUsername);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);

        dbHelper = new DBHelper(this);
        userDao = new UserDAO(this);   // FIXED

        btnLogin.setOnClickListener(v -> doLogin());
    }

    private void doLogin() {
        String username = edtUsername.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter username and password", Toast.LENGTH_SHORT).show();
            return;
        }

        User user = userDao.login(username, password);

        if (user != null) {
            Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show();

            // PASS THE LOGGED-IN USERNAME
            Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
            intent.putExtra("username", user.getUsername());
            startActivity(intent);
            finish();

        } else {
            Toast.makeText(this, "Incorrect username or password!", Toast.LENGTH_SHORT).show();
        }
    }
}
