package com.example.salvare;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddTransactionActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;

    private EditText amountInput;
    private EditText descriptionInput;

    private Spinner typeSpinner;
    private Spinner categorySpinner;

    private ImageView receiptImage;

    private ActivityResultLauncher<Void> cameraLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_add_transaction);

        databaseHelper = new DatabaseHelper(this);

        amountInput = findViewById(R.id.amountInput);
        descriptionInput = findViewById(R.id.descriptionInput);

        typeSpinner = findViewById(R.id.typeSpinner);
        categorySpinner = findViewById(R.id.categorySpinner);

        receiptImage = findViewById(R.id.receiptImage);

        Button saveButton = findViewById(R.id.saveButton);
        Button cameraButton = findViewById(R.id.cameraButton);

        setupSpinners();
        setupBottomNavigation();

        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicturePreview(),
                (Bitmap bitmap) -> {

                    if (bitmap != null) {

                        receiptImage.setImageBitmap(bitmap);

                        Toast.makeText(
                                this,
                                "Receipt photo captured",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );

        cameraButton.setOnClickListener(v -> {

            try {

                cameraLauncher.launch(null);

            } catch (Exception e) {

                Toast.makeText(
                        this,
                        "Camera is not available",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        saveButton.setOnClickListener(v -> saveTransaction());
    }

    private void setupSpinners() {

        String[] types = getResources()
                .getStringArray(R.array.transaction_types);

        String[] categories = getResources()
                .getStringArray(R.array.categories);

        typeSpinner.setAdapter(createDarkAdapter(types));

        categorySpinner.setAdapter(
                createDarkAdapter(categories)
        );
    }

    private ArrayAdapter<String> createDarkAdapter(
            String[] items) {

        ArrayAdapter<String> adapter =
                new ArrayAdapter<String>(
                        this,
                        android.R.layout.simple_spinner_item,
                        items
                ) {

                    @Override
                    public View getView(
                            int position,
                            View convertView,
                            ViewGroup parent) {

                        TextView textView = (TextView)
                                super.getView(
                                        position,
                                        convertView,
                                        parent
                                );

                        textView.setTextColor(Color.WHITE);
                        textView.setTextSize(16);

                        return textView;
                    }

                    @Override
                    public View getDropDownView(
                            int position,
                            View convertView,
                            ViewGroup parent) {

                        TextView textView = (TextView)
                                super.getDropDownView(
                                        position,
                                        convertView,
                                        parent
                                );

                        textView.setTextColor(Color.WHITE);

                        textView.setBackgroundColor(
                                Color.parseColor("#252A23")
                        );

                        return textView;
                    }
                };

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        return adapter;
    }

    private void setupBottomNavigation() {

        BottomNavigationView navigation =
                findViewById(R.id.bottomNavigation);

        navigation.setSelectedItemId(R.id.nav_transactions);

        navigation.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_home) {

                openPage(MainActivity.class);

            } else if (id == R.id.nav_transactions) {

                openPage(HistoryActivity.class);

            } else if (id == R.id.nav_statistics) {

                openPage(StatisticsActivity.class);

            } else if (id == R.id.nav_profile) {

                openPage(ProfileActivity.class);

            } else {

                return false;
            }

            return false;
        });

        navigation.setOnItemReselectedListener(item -> {

            if (item.getItemId() == R.id.nav_transactions) {

                openPage(HistoryActivity.class);
            }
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

    private void saveTransaction() {

        String amountText =
                amountInput.getText().toString().trim();

        String description =
                descriptionInput.getText().toString().trim();

        if (amountText.isEmpty()) {

            amountInput.setError("Enter an amount");
            amountInput.requestFocus();

            return;
        }

        double amount;

        try {

            amount = Double.parseDouble(amountText);

        } catch (NumberFormatException e) {

            amountInput.setError("Enter a valid amount");
            amountInput.requestFocus();

            return;
        }

        if (amount <= 0 ||
                Double.isNaN(amount) ||
                Double.isInfinite(amount)) {

            amountInput.setError(
                    "Amount must be greater than zero"
            );

            amountInput.requestFocus();

            return;
        }

        String type =
                typeSpinner.getSelectedItem().toString();

        String category =
                categorySpinner.getSelectedItem().toString();

        String date = new SimpleDateFormat(
                "dd/MM/yyyy",
                Locale.UK
        ).format(new Date());

        try {

            boolean saved = databaseHelper.addTransaction(
                    type,
                    amount,
                    category,
                    description,
                    date
            );

            if (saved) {

                Toast.makeText(
                        this,
                        "Transaction saved successfully!",
                        Toast.LENGTH_SHORT
                ).show();

                finish();

            } else {

                Toast.makeText(
                        this,
                        "Could not save transaction",
                        Toast.LENGTH_SHORT
                ).show();
            }

        } catch (Exception e) {

            Log.e("Salvare", "Saving transaction failed", e);

            Toast.makeText(
                    this,
                    "Database error. Please try again.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    @Override
    protected void onDestroy() {

        if (databaseHelper != null) {

            databaseHelper.close();
        }

        super.onDestroy();
    }
}



