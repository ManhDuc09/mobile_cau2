package com.example.myapplication.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.DAO.UserDAO;
import com.example.myapplication.R;

public class ChangePasswordActivity extends AppCompatActivity {

    private String username;
    private String currentPassword;  // we will load from DB

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        // --- GET USERNAME FROM HOME ---
        username = getIntent().getStringExtra("username");

        // --- LOAD PASSWORD FROM DATABASE ---
        UserDAO dao = new UserDAO(this);
        currentPassword = dao.getUserByUsername(username).getPassword();
        // now currentPassword = real password in DB

        EditText edtOld = findViewById(R.id.edtOldPass);
        EditText edtNew = findViewById(R.id.edtNewPass);
        EditText edtConfirm = findViewById(R.id.edtConfirmPass);
        Button btnChange = findViewById(R.id.btnChangePass);

        btnChange.setOnClickListener(v -> {
            String oldPass = edtOld.getText().toString().trim();
            String newPass = edtNew.getText().toString().trim();
            String confirmPass = edtConfirm.getText().toString().trim();

            // VALIDATIONS
            if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
                toast("Please fill all fields");
                return;
            }

            if (!oldPass.equals(currentPassword)) {
                toast("Old password is incorrect!");
                return;
            }

            if (newPass.length() < 6) {
                toast("New password must be at least 6 characters");
                return;
            }

            if (!newPass.equals(confirmPass)) {
                toast("Confirm password does not match");
                return;
            }

            // --- SAVE TO DATABASE ---
            boolean done = dao.updatePassword(username, newPass);

            if (done) {
                toast("Password changed successfully!");
                finish(); // return back
            } else {
                toast("Error updating password...");
            }
        });
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}
