package com.example.salvare;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class ProfileActivity extends AppCompatActivity {

    private SharedPreferences preferences;

    private TextView displayName;
    private TextView profileName;
    private TextView profileEmail;

    private BottomNavigationView navigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_profile);

        displayName = findViewById(R.id.profileDisplayName);

        profileName = findViewById(R.id.profileName);

        profileEmail = findViewById(R.id.profileEmail);

        preferences = getSharedPreferences(
                "SalvareProfile",
                MODE_PRIVATE
        );

        loadProfile();

        displayName.setOnClickListener(v ->
                editProfile("name", "Full Name")
        );

        profileName.setOnClickListener(v ->
                editProfile("name", "Full Name")
        );

        profileEmail.setOnClickListener(v ->
                editProfile("email", "Email Address")
        );

        setupBottomNavigation();
    }

    private void loadProfile() {

        String name = preferences.getString(
                "name",
                "Salvare User"
        );

        String email = preferences.getString(
                "email",
                "Tap to add email"
        );

        displayName.setText(name);

        profileName.setText(name);

        profileEmail.setText(email);
    }

    private void editProfile(String key, String title) {

        EditText input = new EditText(this);

        input.setSingleLine(true);

        input.setText(preferences.getString(key, ""));

        if ("email".equals(key)) {

            input.setInputType(
                    InputType.TYPE_CLASS_TEXT |
                            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
            );

        } else {

            input.setInputType(
                    InputType.TYPE_CLASS_TEXT |
                            InputType.TYPE_TEXT_FLAG_CAP_WORDS
            );
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Edit " + title)
                .setView(input)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(v -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(button -> {

                        String value =
                                input.getText().toString().trim();

                        if (value.isEmpty()) {

                            input.setError("Enter a value");

                            return;
                        }

                        if ("email".equals(key) &&
                                !android.util.Patterns.EMAIL_ADDRESS
                                        .matcher(value).matches()) {

                            input.setError("Enter a valid email");

                            return;
                        }

                        preferences.edit()
                                .putString(key, value)
                                .apply();

                        loadProfile();

                        Toast.makeText(
                                this,
                                "Profile updated",
                                Toast.LENGTH_SHORT
                        ).show();

                        dialog.dismiss();
                    });
        });

        dialog.show();
    }

    @Override
    protected void onResume() {

        super.onResume();

        navigation.setSelectedItemId(R.id.nav_profile);

        loadProfile();
    }

    private void setupBottomNavigation() {

        navigation = findViewById(R.id.bottomNavigation);

        navigation.setSelectedItemId(R.id.nav_profile);

        navigation.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_profile) {

                return true;

            } else if (id == R.id.nav_home) {

                openPage(MainActivity.class);

            } else if (id == R.id.nav_transactions) {

                openPage(HistoryActivity.class);

            } else if (id == R.id.nav_statistics) {

                openPage(StatisticsActivity.class);
            }

            return false;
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
