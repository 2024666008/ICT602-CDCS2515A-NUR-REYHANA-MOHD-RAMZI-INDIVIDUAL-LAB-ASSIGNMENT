package com.example.ict602_labassessment_reyhana;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    Spinner spMonth;
    EditText etUnits;
    SeekBar seekRebate;
    TextView tvRebate, tvTotalCharges, tvFinalCost;
    Button btnCalculate, btnSave, btnHistory, btnAbout;

    DatabaseHelper db;

    double totalCharges = 0;
    double finalCost = 0;
    int rebatePercentage = 0;
    int electricityUnits = 0;
    String selectedMonth = "";
    boolean calculationCompleted = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);

        spMonth = findViewById(R.id.spMonth);
        etUnits = findViewById(R.id.etUnits);
        seekRebate = findViewById(R.id.seekRebate);
        tvRebate = findViewById(R.id.tvRebate);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);

        btnCalculate = findViewById(R.id.btnCalculate);
        btnSave = findViewById(R.id.btnSave);
        btnHistory = findViewById(R.id.btnHistory);
        btnAbout = findViewById(R.id.btnAbout);

        String[] months = {
                "January", "February", "March", "April",
                "May", "June", "July", "August",
                "September", "October", "November", "December"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spMonth.setAdapter(adapter);

        seekRebate.setMax(5);
        seekRebate.setProgress(0);

        seekRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(SeekBar seekBar,
                                                  int progress,
                                                  boolean fromUser) {
                        rebatePercentage = progress;
                        tvRebate.setText(progress + "%");
                        calculationCompleted = false;
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {}

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {}
                });

        btnCalculate.setOnClickListener(v -> calculateBill());

        btnSave.setOnClickListener(v -> saveBill());

        btnHistory.setOnClickListener(v -> {
            startActivity(new Intent(this, HistoryActivity.class));
        });

        btnAbout.setOnClickListener(v -> {
            startActivity(new Intent(this, AboutActivity.class));
        });
    }

    private void calculateBill() {

        String input = etUnits.getText().toString().trim();

        if (input.isEmpty()) {
            etUnits.setError("Please enter electricity units");
            etUnits.requestFocus();
            return;
        }

        int units;

        try {
            units = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            etUnits.setError("Enter a valid number");
            return;
        }

        if (units < 1 || units > 1000) {
            etUnits.setError("Units must be between 1 and 1000");
            etUnits.requestFocus();
            return;
        }

        electricityUnits = units;
        selectedMonth = spMonth.getSelectedItem().toString();

        totalCharges = calculateCharges(units);

        finalCost = totalCharges -
                (totalCharges * rebatePercentage / 100.0);

        tvTotalCharges.setText(String.format(Locale.US,
                "Total Charges: RM %.2f", totalCharges));

        tvFinalCost.setText(String.format(Locale.US,
                "Final Cost: RM %.2f", finalCost));

        calculationCompleted = true;

        Toast.makeText(this, "Calculation successful!",
                Toast.LENGTH_SHORT).show();
    }

    private double calculateCharges(int units) {

        double charges = 0;

        int block1 = Math.min(units, 200);
        charges += block1 * 0.218;

        if (units > 200) {
            int block2 = Math.min(units - 200, 100);
            charges += block2 * 0.334;
        }

        if (units > 300) {
            int block3 = Math.min(units - 300, 300);
            charges += block3 * 0.516;
        }

        if (units > 600) {
            int block4 = Math.min(units - 600, 400);
            charges += block4 * 0.546;
        }

        return charges;
    }

    private void saveBill() {

        if (!calculationCompleted) {
            Toast.makeText(this,
                    "Please calculate the bill first",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        long result = db.insertBill(
                selectedMonth,
                electricityUnits,
                totalCharges,
                rebatePercentage,
                finalCost
        );

        if (result != -1) {
            Toast.makeText(this,
                    "Bill saved successfully!",
                    Toast.LENGTH_SHORT).show();

            calculationCompleted = false;
        } else {
            Toast.makeText(this,
                    "Unable to save bill",
                    Toast.LENGTH_SHORT).show();
        }
    }
}

