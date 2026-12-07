package com.example.salvare;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;

    private LinearLayout transactionContainer;

    private TextView historyIncome;
    private TextView historyExpenses;
    private TextView historyBalance;
    private TextView transactionCount;
    private TextView emptyMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        // Connect to SQLite database
        databaseHelper = new DatabaseHelper(this);

        // Connect XML elements
        transactionContainer =
                findViewById(R.id.transactionContainer);

        historyIncome =
                findViewById(R.id.historyIncome);

        historyExpenses =
                findViewById(R.id.historyExpenses);

        historyBalance =
                findViewById(R.id.historyBalance);

        transactionCount =
                findViewById(R.id.transactionCount);

        emptyMessage =
                findViewById(R.id.emptyMessage);

        Button addNewTransaction =
                findViewById(R.id.addNewTransaction);

        // Open Add Transaction page
        addNewTransaction.setOnClickListener(v -> {

            Intent intent = new Intent(
                    HistoryActivity.this,
                    AddTransactionActivity.class
            );

            startActivity(intent);
        });

        // Connect bottom navigation
        setupBottomNavigation();
    }

    // Refresh history whenever the page opens
    @Override
    protected void onResume() {

        super.onResume();

        loadTransactions();
    }

    // Load saved transactions
    private void loadTransactions() {

        transactionContainer.removeAllViews();

        double totalIncome = 0;
        double totalExpenses = 0;

        int count = 0;

        SQLiteDatabase db =
                databaseHelper.getReadableDatabase();

        try (Cursor cursor = db.rawQuery(
                "SELECT id, type, amount, category, " +
                        "description, date FROM transactions " +
                        "ORDER BY id DESC",
                null
        )) {

            while (cursor.moveToNext()) {

                String type = cursor.getString(
                        cursor.getColumnIndexOrThrow("type")
                );

                double amount = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("amount")
                );

                String category = cursor.getString(
                        cursor.getColumnIndexOrThrow("category")
                );

                String description = cursor.getString(
                        cursor.getColumnIndexOrThrow("description")
                );

                String date = cursor.getString(
                        cursor.getColumnIndexOrThrow("date")
                );

                // Calculate financial totals
                if ("Income".equalsIgnoreCase(type)) {

                    totalIncome += amount;

                } else if ("Expense".equalsIgnoreCase(type)) {

                    totalExpenses += amount;
                }

                // Create transaction card
                addTransactionCard(
                        type,
                        amount,
                        category,
                        description,
                        date
                );

                count++;
            }

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Could not load transactions",
                    Toast.LENGTH_SHORT
            ).show();

            android.util.Log.e(
                    "HistoryActivity",
                    "Error loading transactions",
                    e
            );

            transactionContainer.removeAllViews();

            emptyMessage.setText(
                    "Unable to load transaction history"
            );

            emptyMessage.setVisibility(View.VISIBLE);

            historyIncome.setText("—");
            historyExpenses.setText("—");
            historyBalance.setText("—");
            transactionCount.setText("UNAVAILABLE");

            return;
        }

        // Calculate available balance
        double balance = totalIncome - totalExpenses;

        historyIncome.setText(
                formatCurrency(totalIncome)
        );

        historyExpenses.setText(
                formatCurrency(totalExpenses)
        );

        historyBalance.setText(
                formatCurrency(balance)
        );

        // Display negative balance in red
        if (balance < 0) {

            historyBalance.setTextColor(
                    Color.parseColor("#FF8585")
            );

        } else {

            historyBalance.setTextColor(Color.WHITE);
        }

        // Update transaction count
        transactionCount.setText(
                count + (count == 1 ? " RECORD" : " RECORDS")
        );

        // Display empty message when necessary
        if (count == 0) {

            emptyMessage.setText(
                    "No transactions recorded yet"
            );

            emptyMessage.setVisibility(View.VISIBLE);

        } else {

            emptyMessage.setVisibility(View.GONE);
        }
    }

    // Create individual transaction cards
    private void addTransactionCard(
            String type,
            double amount,
            String category,
            String description,
            String date) {

        View transactionView =
                getLayoutInflater().inflate(
                        R.layout.item_history_transaction,
                        transactionContainer,
                        false
                );

        TextView iconText =
                transactionView.findViewById(
                        R.id.historyIcon
                );

        TextView descriptionText =
                transactionView.findViewById(
                        R.id.historyDescription
                );

        TextView categoryText =
                transactionView.findViewById(
                        R.id.historyCategory
                );

        TextView dateText =
                transactionView.findViewById(
                        R.id.historyDate
                );

        TextView amountText =
                transactionView.findViewById(
                        R.id.historyAmount
                );

        // Display transaction information
        if (description == null ||
                description.trim().isEmpty()) {

            descriptionText.setText(category);

        } else {

            descriptionText.setText(description);
        }

        categoryText.setText(category);
        dateText.setText(date);

        // Income styling
        if ("Income".equalsIgnoreCase(type)) {

            amountText.setText(
                    "+" + formatCurrency(amount)
            );

            amountText.setTextColor(
                    Color.parseColor("#C4F500")
            );

            iconText.setText("↗");

            iconText.setTextColor(
                    Color.parseColor("#C4F500")
            );

            // Expense styling
        } else if ("Expense".equalsIgnoreCase(type)) {

            amountText.setText(
                    "-" + formatCurrency(amount)
            );

            amountText.setTextColor(
                    Color.parseColor("#FF8585")
            );

            iconText.setText("↘");

            iconText.setTextColor(
                    Color.parseColor("#FF8585")
            );

        } else {

            amountText.setText(formatCurrency(amount));
            amountText.setTextColor(Color.WHITE);
            iconText.setText("•");
            iconText.setTextColor(Color.WHITE);
        }

        // Add card to transaction list
        transactionContainer.addView(transactionView);
    }

    // Format money in euros
    private String formatCurrency(double amount) {

        return String.format(
                Locale.UK,
                "€%,.2f",
                amount
        );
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
                        HistoryActivity.this,
                        MainActivity.class
                );

                intent.setFlags(
                        Intent.FLAG_ACTIVITY_CLEAR_TOP |
                                Intent.FLAG_ACTIVITY_SINGLE_TOP
                );

                startActivity(intent);
                finish();

                return true;

                // Already on Transactions page
            } else if (id == R.id.nav_transactions) {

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
            } else if (id == R.id.nav_profile) {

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
    }

    @Override
    protected void onDestroy() {

        if (databaseHelper != null) {

            databaseHelper.close();
        }

        super.onDestroy();
    }
}

