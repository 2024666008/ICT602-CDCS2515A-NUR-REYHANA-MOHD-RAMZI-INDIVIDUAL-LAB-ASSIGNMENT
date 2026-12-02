package com.example.ict602_labassessment_reyhana;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    ListView lvBills;
    DatabaseHelper db;

    ArrayList<String> billList;
    ArrayList<Integer> billIds;
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        lvBills = findViewById(R.id.lvBills);
        db = new DatabaseHelper(this);

        billList = new ArrayList<>();
        billIds = new ArrayList<>();

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                billList
        );

        lvBills.setAdapter(adapter);

        lvBills.setOnItemClickListener((parent, view, position, id) -> {
            int billId = billIds.get(position);

            Intent intent = new Intent(
                    HistoryActivity.this,
                    DetailActivity.class
            );

            intent.putExtra("BILL_ID", billId);
            startActivity(intent);
        });
    }

    private void loadBills() {

        billList.clear();
        billIds.clear();

        Cursor cursor = db.getAllBills();

        if (cursor != null) {
            try {
                while (cursor.moveToNext()) {

                    int id = cursor.getInt(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_ID));

                    String month = cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_MONTH));

                    double finalCost = cursor.getDouble(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_FINAL));

                    billIds.add(id);

                    billList.add(String.format(Locale.US,
                            "%s\nFinal Cost: RM %.2f",
                            month, finalCost));
                }
            } finally {
                cursor.close();
            }
        }

        adapter.notifyDataSetChanged();

        if (billList.isEmpty()) {
            Toast.makeText(this, "No saved bills found",
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
    }
}
