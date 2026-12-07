
package com.example.salvare;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        TextView displayName =
                findViewById(R.id.profileDisplayName);

        TextView profileName =
                findViewById(R.id.profileName);

        TextView profileEmail =
                findViewById(R.id.profileEmail);

        SharedPreferences preferences =
                getSharedPreferences(
                        "SalvareProfile",
                        MODE_PRIVATE
                );

        String name = preferences.getString(
                "name",
                "Salvare User"
        );

        String email = preferences.getString(
                "email",
                "Not provided"
        );

        displayName.setText(name);
        profileName.setText(name);
        profileEmail.setText(email);

        setupBottomNavigation();
    }

    private void setupBottomNavigation() {

        BottomNavigationView navigation =
                findViewById(R.id.bottomNavigation);

        navigation.setSelectedItemId(R.id.nav_profile);

        navigation.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_home) {

                openPage(MainActivity.class);

            } else if (id == R.id.nav_transactions) {

                openPage(HistoryActivity.class);

            } else if (id == R.id.nav_statistics) {

                openPage(StatisticsActivity.class);

            } else if (id == R.id.nav_profile) {

                return true;

            } else {

                return false;
            }

            return true;
        });
    }

    private void openPage(Class<?> activity) {

        Intent intent = new Intent(this, activity);

        intent.setFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP |
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
        );

        startActivity(intent);
        finish();
    }
}
