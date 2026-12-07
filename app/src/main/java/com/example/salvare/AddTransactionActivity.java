package com.example.salvare;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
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

    private EditText amountInput, descriptionInput;
    private Spinner typeSpinner, categorySpinner;
    private ImageView receiptImage;

    private ActivityResultLauncher<Void> cameraLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

        // Database connection
        databaseHelper = new DatabaseHelper(this);

        // Connect XML elements
        amountInput = findViewById(R.id.amountInput);
        descriptionInput = findViewById(R.id.descriptionInput);
        typeSpinner = findViewById(R.id.typeSpinner);
        categorySpinner = findViewById(R.id.categorySpinner);
        receiptImage = findViewById(R.id.receiptImage);

        Button saveButton = findViewById(R.id.saveButton);
        Button cameraButton = findViewById(R.id.cameraButton);

        // Set up dropdown menus
        setupSpinners();

        // Set up bottom navigation
        setupBottomNavigation();

        // Receipt camera functionality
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

        // Open camera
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

        // Save transaction
        saveButton.setOnClickListener(v -> saveTransaction());
    }

    // Transaction dropdown menus
    private void setupSpinners() {

        String[] transactionTypes = {
                "Income",
                "Expense"
        };

        String[] categories = {
                "Food",
                "Shopping",
                "Transport",
                "Rent",
                "Bills",
                "Salary",
                "Savings",
                "Entertainment",
                "Education",
                "Health",
                "Other"
        };

        typeSpinner.setAdapter(
                createDarkAdapter(transactionTypes)
        );

        categorySpinner.setAdapter(
                createDarkAdapter(categories)
        );
    }

    // Dark theme dropdown adapter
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

                        View view = super.getView(
                                position,
                                convertView,
                                parent
                        );

                        TextView textView = (TextView) view;

                        textView.setTextColor(Color.WHITE);
                        textView.setTextSize(16);

                        return view;
                    }

                    @Override
                    public View getDropDownView(
                            int position,
                            View convertView,
                            ViewGroup parent) {

                        View view = super.getDropDownView(
                                position,
                                convertView,
                                parent
                        );

                        TextView textView = (TextView) view;

                        textView.setTextColor(Color.WHITE);

                        textView.setBackgroundColor(
                                Color.parseColor("#252A23")
                        );

                        return view;
                    }
                };

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        return adapter;
    }

    // Bottom navigation functionality
    private void setupBottomNavigation() {

        BottomNavigationView bottomNavigation =
                findViewById(R.id.bottomNavigation);

        // Highlight Transactions
        bottomNavigation.setSelectedItemId(
                R.id.nav_transactions
        );

        bottomNavigation.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            // Home page
            if (id == R.id.nav_home) {

                Intent intent = new Intent(
                        AddTransactionActivity.this,
                        MainActivity.class
                );

                intent.setFlags(
                        Intent.FLAG_ACTIVITY_CLEAR_TOP |
                                Intent.FLAG_ACTIVITY_SINGLE_TOP
                );

                startActivity(intent);
                finish();

                return true;

                // Transactions page
            } else if (id == R.id.nav_transactions) {

                openTransactionHistory();

                return true;

                // Statistics page
            } else if (id == R.id.nav_statistics) {

                Intent intent = new Intent(
                        this,
                        StatisticsActivity.class
                );

                intent.setFlags(
                        Intent.FLAG_ACTIVITY_CLEAR_TOP |
                                Intent.FLAG_ACTIVITY_SINGLE_TOP
                );

                startActivity(intent);

                return true;
            }else if (id == R.id.nav_profile) {

                    Intent intent = new Intent(
                            this,
                            ProfileActivity.class
                    );

                    intent.setFlags(
                            Intent.FLAG_ACTIVITY_CLEAR_TOP |
                                    Intent.FLAG_ACTIVITY_SINGLE_TOP
                    );

                    startActivity(intent);

                    return true;
                }

            return false;
        });

        // Open Transactions when already selected
        bottomNavigation.setOnItemReselectedListener(item -> {

            if (item.getItemId() == R.id.nav_transactions) {

                openTransactionHistory();
            }
        });
    }

    // Open transaction history
    private void openTransactionHistory() {

        Intent intent = new Intent(
                AddTransactionActivity.this,
                HistoryActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP |
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
        );

        startActivity(intent);
        finish();
    }

    // Save transaction to SQLite database
    private void saveTransaction() {

        String amountText =
                amountInput.getText().toString().trim();

        String description =
                descriptionInput.getText().toString().trim();

        // Validate empty amount
        if (amountText.isEmpty()) {

            amountInput.setError("Enter an amount");
            amountInput.requestFocus();

            return;
        }

        double amount;

        // Validate numeric amount
        try {

            amount = Double.parseDouble(amountText);

        } catch (NumberFormatException e) {

            amountInput.setError("Enter a valid amount");
            amountInput.requestFocus();

            return;
        }

        // Validate positive amount
        if (amount <= 0 ||
                Double.isNaN(amount) ||
                Double.isInfinite(amount)) {

            amountInput.setError(
                    "Enter a valid amount greater than zero"
            );

            amountInput.requestFocus();

            return;
        }

        // Get selected transaction details
        String type =
                typeSpinner.getSelectedItem().toString();

        String category =
                categorySpinner.getSelectedItem().toString();

        // Generate current date
        String date = new SimpleDateFormat(
                "dd/MM/yyyy",
                Locale.UK
        ).format(new Date());

        // Save transaction to database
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
                    "Transaction saved!",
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
    }
}


