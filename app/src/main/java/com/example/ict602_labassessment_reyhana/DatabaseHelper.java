package com.example.ict602_labassessment_reyhana;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    //Database information
    private static final String DATABASE_NAME = "ElectricityDB";
    private static final int DATABASE_VERSION = 1;

    //Table information
    private static final String TABLE_BILLS = "ElectricityBills";

    //Column names
    public static final String COL_ID = "id";
    public static final String COL_MONTH = "month";
    public static final String COL_UNITS = "units";
    public static final String COL_TOTAL = "totalCharges";
    public static final String COL_REBATE = "rebate";
    public static final String COL_FINAL = "finalCost";

    //Constructor
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    //Create database table
    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable = "CREATE TABLE " + TABLE_BILLS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_MONTH + " TEXT, " +
                COL_UNITS + " INTEGER, " +
                COL_TOTAL + " REAL, " +
                COL_REBATE + " REAL, " +
                COL_FINAL + " REAL)";

        db.execSQL(createTable);
    }

    //Upgrade database
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion,
                          int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILLS);
        onCreate(db);
    }

    //Save electricity bill
    public long insertBill(String month, int units,
                           double totalCharges,
                           double rebate,
                           double finalCost) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COL_MONTH, month);
        values.put(COL_UNITS, units);
        values.put(COL_TOTAL, totalCharges);
        values.put(COL_REBATE, rebate);
        values.put(COL_FINAL, finalCost);

        long result = db.insert(TABLE_BILLS, null, values);

        db.close();

        return result;
    }

    //Retrieve all electricity bills
    public Cursor getAllBills() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.query(
                TABLE_BILLS,
                null,
                null,
                null,
                null,
                null,
                COL_ID + " DESC"
        );
    }

    //Retrieve one electricity bill by ID
    public Cursor getBillById(int id) {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.query(
                TABLE_BILLS,
                null,
                COL_ID + "=?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        );
    }

    //Edit electricity bill
    public int updateBill(int id, String month, int units,
                          double totalCharges,
                          double rebate,
                          double finalCost) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COL_MONTH, month);
        values.put(COL_UNITS, units);
        values.put(COL_TOTAL, totalCharges);
        values.put(COL_REBATE, rebate);
        values.put(COL_FINAL, finalCost);

        int result = db.update(
                TABLE_BILLS,
                values,
                COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );

        db.close();

        return result;
    }

    //Remove electricity bill
    public int deleteBill(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                TABLE_BILLS,
                COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );

        db.close();

        return result;
    }
}

