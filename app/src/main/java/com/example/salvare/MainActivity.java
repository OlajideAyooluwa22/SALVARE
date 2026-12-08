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
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;

    private TextView balanceText;
    private TextView incomeText;
    private TextView expenseText;

    private LinearLayout recentTransactionsContainer;
    private BarChart weeklySpendingChart;
    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        databaseHelper = new DatabaseHelper(this);

        balanceText = findViewById(R.id.balanceText);
        incomeText = findViewById(R.id.incomeText);
        expenseText = findViewById(R.id.expenseText);

        recentTransactionsContainer =
                findViewById(R.id.recentTransactionsContainer);

        weeklySpendingChart =
                findViewById(R.id.weeklySpendingChart);

        bottomNavigation =
                findViewById(R.id.bottomNavigation);

        Button addButton = findViewById(R.id.addButton);
        Button historyButton = findViewById(R.id.historyButton);

        addButton.setOnClickListener(v ->
                startActivity(new Intent(
                        this,
                        AddTransactionActivity.class
                ))
        );

        historyButton.setOnClickListener(v ->
                openPage(HistoryActivity.class)
        );

        setupBottomNavigation();

        Log.d("Salvare", "Dashboard loaded successfully");
    }

    @Override
    protected void onResume() {

        super.onResume();

        bottomNavigation.setSelectedItemId(R.id.nav_home);

        updateDashboard();
    }

    private void setupBottomNavigation() {

        bottomNavigation.setSelectedItemId(R.id.nav_home);

        bottomNavigation.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_home) {

                return true;

            } else if (id == R.id.nav_transactions) {

                openPage(HistoryActivity.class);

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
    }

    private void updateDashboard() {

        try {

            double income = databaseHelper.getTotal("Income");
            double expenses = databaseHelper.getTotal("Expense");
            double balance = income - expenses;

            incomeText.setText(formatCurrency(income));
            expenseText.setText(formatCurrency(expenses));
            balanceText.setText(formatCurrency(balance));

        } catch (Exception e) {

            Log.e("Salvare", "Balance loading error", e);

            Toast.makeText(
                    this,
                    "Unable to load financial totals",
                    Toast.LENGTH_SHORT
            ).show();
        }

        try {

            displayRecentTransactions();

        } catch (Exception e) {

            Log.e("Salvare", "Transaction loading error", e);
        }

        try {

            setupWeeklySpendingChart(getWeeklySpending());

        } catch (Exception e) {

            Log.e("Salvare", "Chart loading error", e);
        }
    }

    private String formatCurrency(double amount) {

        return String.format(
                Locale.UK,
                "€%,.2f",
                amount
        );
    }

    private void displayRecentTransactions() {

        recentTransactionsContainer.removeAllViews();

        try (Cursor cursor =
                     databaseHelper.getReadableDatabase().rawQuery(
                             "SELECT * FROM transactions " +
                                     "ORDER BY id DESC LIMIT 5",
                             null
                     )) {

            while (cursor.moveToNext()) {

                View card = getLayoutInflater().inflate(
                        R.layout.item_transaction,
                        recentTransactionsContainer,
                        false
                );

                TextView description = card.findViewById(
                        R.id.transactionDescription
                );

                TextView details = card.findViewById(
                        R.id.transactionDetails
                );

                TextView amount = card.findViewById(
                        R.id.transactionAmount
                );

                String descriptionValue = cursor.getString(
                        cursor.getColumnIndexOrThrow("description")
                );

                String category = cursor.getString(
                        cursor.getColumnIndexOrThrow("category")
                );

                String date = cursor.getString(
                        cursor.getColumnIndexOrThrow("date")
                );

                String type = cursor.getString(
                        cursor.getColumnIndexOrThrow("type")
                );

                double value = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("amount")
                );

                if (descriptionValue == null ||
                        descriptionValue.trim().isEmpty()) {

                    descriptionValue = category;
                }

                description.setText(descriptionValue);

                details.setText(category + " • " + date);

                if ("Expense".equalsIgnoreCase(type)) {

                    amount.setText("-" + formatCurrency(value));
                    amount.setTextColor(
                            Color.parseColor("#FF8277")
                    );

                } else {

                    amount.setText("+" + formatCurrency(value));
                    amount.setTextColor(
                            Color.parseColor("#C4F500")
                    );
                }

                recentTransactionsContainer.addView(card);
            }
        }

        if (recentTransactionsContainer.getChildCount() == 0) {

            TextView empty = new TextView(this);

            empty.setText(
                    "No transactions yet. Add your first transaction!"
            );

            empty.setTextColor(Color.parseColor("#999F96"));
            empty.setTextSize(14);
            empty.setPadding(0, 20, 0, 20);

            recentTransactionsContainer.addView(empty);
        }
    }

    private float[] getWeeklySpending() {

        float[] spending = new float[7];

        SimpleDateFormat format =
                new SimpleDateFormat("dd/MM/yyyy", Locale.UK);

        format.setLenient(false);

        Calendar start = Calendar.getInstance();

        int offset =
                (start.get(Calendar.DAY_OF_WEEK) + 5) % 7;

        start.add(Calendar.DAY_OF_MONTH, -offset);

        start.set(Calendar.HOUR_OF_DAY, 0);
        start.set(Calendar.MINUTE, 0);
        start.set(Calendar.SECOND, 0);
        start.set(Calendar.MILLISECOND, 0);

        Calendar end = (Calendar) start.clone();

        end.add(Calendar.DAY_OF_MONTH, 7);

        try (Cursor cursor =
                     databaseHelper.getReadableDatabase().rawQuery(
                             "SELECT amount, date FROM transactions " +
                                     "WHERE LOWER(type) = 'expense'",
                             null
                     )) {

            while (cursor.moveToNext()) {

                try {

                    String dateString = cursor.getString(1);

                    if (dateString == null) {
                        continue;
                    }

                    Date date = format.parse(dateString);

                    if (date == null ||
                            date.before(start.getTime()) ||
                            !date.before(end.getTime())) {

                        continue;
                    }

                    Calendar day = Calendar.getInstance();

                    day.setTime(date);

                    int index =
                            (day.get(Calendar.DAY_OF_WEEK) + 5) % 7;

                    spending[index] += cursor.getFloat(0);

                } catch (Exception e) {

                    Log.e("Salvare", "Invalid date", e);
                }
            }
        }

        return spending;
    }

    private void setupWeeklySpendingChart(float[] spending) {

        ArrayList<BarEntry> entries = new ArrayList<>();

        for (int i = 0; i < spending.length; i++) {

            entries.add(new BarEntry(i, spending[i]));
        }

        BarDataSet dataSet =
                new BarDataSet(entries, "Weekly Expenses (€)");

        dataSet.setColor(Color.parseColor("#C4F500"));
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(10f);

        BarData data = new BarData(dataSet);

        data.setBarWidth(0.55f);

        weeklySpendingChart.setData(data);

        String[] days = {
                "Mon", "Tue", "Wed", "Thu",
                "Fri", "Sat", "Sun"
        };

        XAxis xAxis = weeklySpendingChart.getXAxis();

        xAxis.setValueFormatter(
                new IndexAxisValueFormatter(days)
        );

        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(7);
        xAxis.setTextColor(Color.WHITE);
        xAxis.setDrawGridLines(false);

        weeklySpendingChart.getAxisLeft()
                .setTextColor(Color.WHITE);

        weeklySpendingChart.getAxisLeft()
                .setAxisMinimum(0f);

        weeklySpendingChart.getAxisRight()
                .setEnabled(false);

        weeklySpendingChart.getDescription()
                .setEnabled(false);

        weeklySpendingChart.getLegend()
                .setTextColor(Color.WHITE);

        weeklySpendingChart.setDrawGridBackground(false);
        weeklySpendingChart.setDoubleTapToZoomEnabled(false);
        weeklySpendingChart.setScaleEnabled(false);
        weeklySpendingChart.setFitBars(true);
        weeklySpendingChart.notifyDataSetChanged();
        weeklySpendingChart.setTouchEnabled(false);
        weeklySpendingChart.setDragEnabled(false);
        weeklySpendingChart.setScaleEnabled(false);
        weeklySpendingChart.setPinchZoom(false);
        weeklySpendingChart.setDoubleTapToZoomEnabled(false);
        weeklySpendingChart.invalidate();
    }

    @Override
    protected void onDestroy() {

        if (databaseHelper != null) {

            databaseHelper.close();
        }

        super.onDestroy();
    }
}
