package com.example.ict602_labassessment_reyhana;

import androidx.appcompat.app.AppCompatActivity;
import android.app.AlertDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.*;

import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    Spinner spDetailMonth;
    EditText etDetailUnits;
    SeekBar seekDetailRebate;
    TextView tvDetailRebate, tvDetailTotal, tvDetailFinal;

    Button btnUpdate, btnDelete;

    DatabaseHelper db;

    int billId;
    int rebate = 0;
    double total = 0;
    double finalCost = 0;

    String[] months = {
            "January", "February", "March", "April",
            "May", "June", "July", "August",
            "September", "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        db = new DatabaseHelper(this);

        spDetailMonth = findViewById(R.id.spDetailMonth);
        etDetailUnits = findViewById(R.id.etDetailUnits);
        seekDetailRebate = findViewById(R.id.seekDetailRebate);
        tvDetailRebate = findViewById(R.id.tvDetailRebate);
        tvDetailTotal = findViewById(R.id.tvDetailTotal);
        tvDetailFinal = findViewById(R.id.tvDetailFinal);

        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spDetailMonth.setAdapter(adapter);

        seekDetailRebate.setMax(5);

        seekDetailRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(SeekBar seekBar,
                                                  int progress,
                                                  boolean fromUser) {
                        rebate = progress;
                        tvDetailRebate.setText(progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {}

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {}
                });

        billId = getIntent().getIntExtra("BILL_ID", -1);

        loadBill();

        btnUpdate.setOnClickListener(v -> updateBill());

        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    private void loadBill() {

        Cursor cursor = db.getBillById(billId);

        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {

                    String month = cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_MONTH));

                    int units = cursor.getInt(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_UNITS));

                    total = cursor.getDouble(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_TOTAL));

                    rebate = cursor.getInt(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_REBATE));

                    finalCost = cursor.getDouble(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_FINAL));

                    for (int i = 0; i < months.length; i++) {
                        if (months[i].equals(month)) {
                            spDetailMonth.setSelection(i);
                            break;
                        }
                    }

                    etDetailUnits.setText(String.valueOf(units));
                    seekDetailRebate.setProgress(rebate);

                    displayResults();
                } else {
                    Toast.makeText(this, "Bill not found",
                            Toast.LENGTH_SHORT).show();
                    finish();
                }
            } finally {
                cursor.close();
            }
        }
    }

    private double calculateCharges(int units) {

        double charges = 0;

        charges += Math.min(units, 200) * 0.218;

        if (units > 200) {
            charges += Math.min(units - 200, 100) * 0.334;
        }

        if (units > 300) {
            charges += Math.min(units - 300, 300) * 0.516;
        }

        if (units > 600) {
            charges += Math.min(units - 600, 400) * 0.546;
        }

        return charges;
    }

    private void displayResults() {

        tvDetailRebate.setText(rebate + "%");

        tvDetailTotal.setText(String.format(Locale.US,
                "Total Charges: RM %.2f", total));

        tvDetailFinal.setText(String.format(Locale.US,
                "Final Cost: RM %.2f", finalCost));
    }

    private void updateBill() {

        String input = etDetailUnits.getText().toString().trim();

        if (input.isEmpty()) {
            etDetailUnits.setError("Please enter units");
            return;
        }

        int units;

        try {
            units = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            etDetailUnits.setError("Invalid units");
            return;
        }

        if (units < 1 || units > 1000) {
            etDetailUnits.setError("Units must be 1 to 1000");
            return;
        }

        String month = spDetailMonth.getSelectedItem().toString();

        total = calculateCharges(units);
        finalCost = total - (total * rebate / 100.0);

        int result = db.updateBill(
                billId,
                month,
                units,
                total,
                rebate,
                finalCost
        );

        if (result > 0) {
            Toast.makeText(this, "Bill updated successfully",
                    Toast.LENGTH_SHORT).show();

            finish();
        } else {
            Toast.makeText(this, "Update failed",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete() {

        new AlertDialog.Builder(this)
                .setTitle("Delete Bill")
                .setMessage("Are you sure you want to delete this bill?")
                .setPositiveButton("Yes", (dialog, which) -> {

                    int result = db.deleteBill(billId);

                    if (result > 0) {
                        Toast.makeText(this,
                                "Bill deleted successfully",
                                Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this,
                                "Unable to delete bill",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("No", null)
                .show();
    }
}
