package com.example.salvare;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;

import java.util.ArrayList;
import java.util.Locale;

public class StatisticsActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;

    private TextView incomeText;
    private TextView expensesText;
    private TextView balanceText;

    private PieChart pieChart;

    private LinearLayout categoryContainer;

    private BottomNavigationView navigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_statistics);

        databaseHelper = new DatabaseHelper(this);

        incomeText = findViewById(R.id.statisticsIncome);

        expensesText = findViewById(R.id.statisticsExpenses);

        balanceText = findViewById(R.id.statisticsBalance);

        pieChart = findViewById(R.id.financePieChart);

        categoryContainer =
                findViewById(R.id.categoryContainer);

        // SCROLLING FIX
        // Prevent the pie chart from intercepting scroll gestures.

        pieChart.setTouchEnabled(false);
        pieChart.setRotationEnabled(false);
        pieChart.setHighlightPerTapEnabled(false);

        setupBottomNavigation();
    }

    @Override
    protected void onResume() {

        super.onResume();

        navigation.setSelectedItemId(R.id.nav_statistics);

        loadStatistics();
    }

    private void loadStatistics() {

        try {

            double income = databaseHelper.getTotal("Income");

            double expenses = databaseHelper.getTotal("Expense");

            double balance = income - expenses;

            incomeText.setText(formatCurrency(income));

            expensesText.setText(formatCurrency(expenses));

            balanceText.setText(formatCurrency(balance));

            balanceText.setTextColor(
                    balance < 0
                            ? Color.parseColor("#FF8585")
                            : Color.WHITE
            );

            setupPieChart(income, expenses);

            loadCategories();

        } catch (Exception e) {

            Log.e(
                    "Salvare",
                    "Statistics loading error",
                    e
            );

            Toast.makeText(
                    this,
                    "Unable to load statistics",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void setupPieChart(
            double income,
            double expenses) {

        ArrayList<PieEntry> entries = new ArrayList<>();

        ArrayList<Integer> colors = new ArrayList<>();

        if (income > 0) {

            entries.add(
                    new PieEntry((float) income, "Income")
            );

            colors.add(Color.parseColor("#C4F500"));
        }

        if (expenses > 0) {

            entries.add(
                    new PieEntry((float) expenses, "Expenses")
            );

            colors.add(Color.parseColor("#8B5CF6"));
        }

        if (entries.isEmpty()) {

            pieChart.clear();

            pieChart.setNoDataText("No transactions yet");

            pieChart.setNoDataTextColor(Color.WHITE);

            pieChart.invalidate();

            return;
        }

        PieDataSet dataSet = new PieDataSet(entries, "");

        dataSet.setColors(colors);

        dataSet.setSliceSpace(3f);

        dataSet.setDrawValues(false);

        PieData data = new PieData(dataSet);

        pieChart.setData(data);

        pieChart.setDrawEntryLabels(false);

        pieChart.setDrawHoleEnabled(true);

        pieChart.setHoleRadius(65f);

        pieChart.setHoleColor(
                Color.parseColor("#10120F")
        );

        pieChart.setCenterText("SALVARE");

        pieChart.setCenterTextColor(Color.WHITE);

        pieChart.setCenterTextSize(18f);

        pieChart.getDescription().setEnabled(false);

        pieChart.getLegend().setTextColor(Color.WHITE);

        // Prevent chart interaction from blocking scrolling.

        pieChart.setTouchEnabled(false);

        pieChart.setRotationEnabled(false);

        pieChart.setHighlightPerTapEnabled(false);

        // Refresh chart.

        pieChart.notifyDataSetChanged();

        pieChart.animateY(800);

        pieChart.invalidate();
    }

    private void loadCategories() {

        categoryContainer.removeAllViews();

        try (Cursor cursor =
                     databaseHelper.getReadableDatabase().rawQuery(
                             "SELECT category, SUM(amount) AS total " +
                                     "FROM transactions " +
                                     "WHERE LOWER(type) = 'expense' " +
                                     "GROUP BY category " +
                                     "ORDER BY total DESC",
                             null
                     )) {

            while (cursor.moveToNext()) {

                String category = cursor.getString(0);

                double total = cursor.getDouble(1);

                TextView categoryView = new TextView(this);

                categoryView.setText(
                        category + "     " +
                                formatCurrency(total)
                );

                categoryView.setTextColor(Color.WHITE);

                categoryView.setTextSize(16);

                categoryView.setBackgroundColor(
                        Color.parseColor("#191C18")
                );

                int padding = (int) (
                        18 * getResources()
                                .getDisplayMetrics().density
                );

                categoryView.setPadding(
                        padding,
                        padding,
                        padding,
                        padding
                );

                LinearLayout.LayoutParams params =
                        new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                        );

                params.bottomMargin = padding / 2;

                categoryContainer.addView(
                        categoryView,
                        params
                );
            }
        }

        if (categoryContainer.getChildCount() == 0) {

            TextView empty = new TextView(this);

            empty.setText("No expenses recorded yet");

            empty.setTextColor(Color.LTGRAY);

            categoryContainer.addView(empty);
        }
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

        navigation.setSelectedItemId(R.id.nav_statistics);

        navigation.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_statistics) {

                return true;

            } else if (id == R.id.nav_home) {

                openPage(MainActivity.class);

            } else if (id == R.id.nav_transactions) {

                openPage(HistoryActivity.class);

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

