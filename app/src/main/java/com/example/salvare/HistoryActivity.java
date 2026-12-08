package com.example.salvare;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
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

    private BottomNavigationView navigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_history);

        databaseHelper = new DatabaseHelper(this);

        transactionContainer =
                findViewById(R.id.transactionContainer);

        historyIncome = findViewById(R.id.historyIncome);
        historyExpenses = findViewById(R.id.historyExpenses);
        historyBalance = findViewById(R.id.historyBalance);

        transactionCount = findViewById(R.id.transactionCount);
        emptyMessage = findViewById(R.id.emptyMessage);

        Button addNewTransaction =
                findViewById(R.id.addNewTransaction);

        addNewTransaction.setOnClickListener(v ->
                startActivity(new Intent(
                        this,
                        AddTransactionActivity.class
                ))
        );

        setupBottomNavigation();
    }

    @Override
    protected void onResume() {

        super.onResume();

        navigation.setSelectedItemId(R.id.nav_transactions);

        loadTransactions();
    }

    private void loadTransactions() {

        transactionContainer.removeAllViews();

        double totalIncome = 0;
        double totalExpenses = 0;

        int count = 0;

        try (Cursor cursor =
                     databaseHelper.getAllTransactions()) {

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

                if ("Income".equalsIgnoreCase(type)) {

                    totalIncome += amount;

                } else if ("Expense".equalsIgnoreCase(type)) {

                    totalExpenses += amount;
                }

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

            Log.e("Salvare", "History loading failed", e);

            transactionContainer.removeAllViews();

            emptyMessage.setText(
                    "Unable to load transaction history"
            );

            emptyMessage.setVisibility(View.VISIBLE);

            historyIncome.setText("—");
            historyExpenses.setText("—");
            historyBalance.setText("—");
            transactionCount.setText("UNAVAILABLE");

            Toast.makeText(
                    this,
                    "Could not load transactions",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        double balance = totalIncome - totalExpenses;

        historyIncome.setText(formatCurrency(totalIncome));

        historyExpenses.setText(
                formatCurrency(totalExpenses)
        );

        historyBalance.setText(formatCurrency(balance));

        historyBalance.setTextColor(
                balance < 0
                        ? Color.parseColor("#FF8585")
                        : Color.WHITE
        );

        transactionCount.setText(
                count + (count == 1 ? " RECORD" : " RECORDS")
        );

        if (count == 0) {

            emptyMessage.setText("No transactions recorded yet");

            emptyMessage.setVisibility(View.VISIBLE);

        } else {

            emptyMessage.setVisibility(View.GONE);
        }
    }

    private void addTransactionCard(
            String type,
            double amount,
            String category,
            String description,
            String date) {

        View card = getLayoutInflater().inflate(
                R.layout.item_history_transaction,
                transactionContainer,
                false
        );

        TextView iconText =
                card.findViewById(R.id.historyIcon);

        TextView descriptionText =
                card.findViewById(R.id.historyDescription);

        TextView categoryText =
                card.findViewById(R.id.historyCategory);

        TextView dateText =
                card.findViewById(R.id.historyDate);

        TextView amountText =
                card.findViewById(R.id.historyAmount);

        if (description == null ||
                description.trim().isEmpty()) {

            descriptionText.setText(category);

        } else {

            descriptionText.setText(description);
        }

        categoryText.setText(category);
        dateText.setText(date);

        if ("Income".equalsIgnoreCase(type)) {

            amountText.setText("+" + formatCurrency(amount));

            amountText.setTextColor(
                    Color.parseColor("#C4F500")
            );

            iconText.setText("↗");

            iconText.setTextColor(
                    Color.parseColor("#C4F500")
            );

        } else if ("Expense".equalsIgnoreCase(type)) {

            amountText.setText("-" + formatCurrency(amount));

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
        }

        transactionContainer.addView(card);
    }

    private String formatCurrency(double amount) {

        return String.format(
                Locale.UK,
                "€%,.2f",
                amount
        );
    }

    private void setupBottomNavigation() {

        navigation = findViewById(R.id.bottomNavigation);

        navigation.setSelectedItemId(R.id.nav_transactions);

        navigation.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_transactions) {

                return true;

            } else if (id == R.id.nav_home) {

                openPage(MainActivity.class);

            } else if (id == R.id.nav_statistics) {

                openPage(StatisticsActivity.class);

            } else if (id == R.id.nav_profile) {

                openPage(ProfileActivity.class);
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

    @Override
    protected void onDestroy() {

        if (databaseHelper != null) {

            databaseHelper.close();
        }

        super.onDestroy();
    }
}


