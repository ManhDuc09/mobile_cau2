package com.example.myapplication.activities;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.myapplication.R;
import com.example.myapplication.fragments.InputFragment;
import com.example.myapplication.fragments.UseFragment;
import com.example.myapplication.fragments.ListFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class PointsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_points);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        // Default fragment
        loadFragment(new InputFragment());

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment;

            int id = item.getItemId();

            if (id == R.id.nav_input) {
                fragment = new InputFragment();
            } else if (id == R.id.nav_use) {
                fragment = new UseFragment();
            } else if (id == R.id.nav_list) {
                fragment = new ListFragment();
            } else {
                return false;
            }

            loadFragment(fragment);
            return true;
        });

    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}
