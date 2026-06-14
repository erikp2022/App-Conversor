package com.uth.conversor.Database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "CurrencyConverter.db";
    private static final int DATABASE_VERSION = 1;

    // Tabla de Tasas de Cambio
    public static final String TABLE_RATES = "rates";
    public static final String COLUMN_RATE_ID = "id";
    public static final String COLUMN_FROM_CODE = "from_code";
    public static final String COLUMN_TO_CODE = "to_code";
    public static final String COLUMN_RATE_VALUE = "rate";

    // Tabla de Historial de Conversiones
    public static final String TABLE_CONVERSIONS = "conversions";
    public static final String COLUMN_CONV_ID = "id";
    public static final String COLUMN_CONV_FROM = "from_code";
    public static final String COLUMN_CONV_TO = "to_code";
    public static final String COLUMN_CONV_AMOUNT = "amount";
    public static final String COLUMN_CONV_RESULT = "result";
    public static final String COLUMN_CONV_DATE = "date";
    public static final String COLUMN_CONV_FAVORITE = "is_favorite";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Crear tabla rates
        String CREATE_RATES_TABLE = "CREATE TABLE " + TABLE_RATES + "("
                + COLUMN_RATE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_FROM_CODE + " TEXT,"
                + COLUMN_TO_CODE + " TEXT,"
                + COLUMN_RATE_VALUE + " REAL" + ")";
        db.execSQL(CREATE_RATES_TABLE);

        // Crear tabla conversions
        String CREATE_CONVERSIONS_TABLE = "CREATE TABLE " + TABLE_CONVERSIONS + "("
                + COLUMN_CONV_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_CONV_FROM + " TEXT,"
                + COLUMN_CONV_TO + " TEXT,"
                + COLUMN_CONV_AMOUNT + " REAL,"
                + COLUMN_CONV_RESULT + " REAL,"
                + COLUMN_CONV_DATE + " TEXT,"
                + COLUMN_CONV_FAVORITE + " INTEGER DEFAULT 0" + ")";
        db.execSQL(CREATE_CONVERSIONS_TABLE);


        preloadRates(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RATES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CONVERSIONS);
        onCreate(db);
    }

    private void preloadRates(SQLiteDatabase db) {
        String[][] initialRates = {
                {"HNL", "USD", "0.040"},
                {"USD", "HNL", "24.75"},
                {"GTQ", "USD", "0.13"},
                {"USD", "GTQ", "7.73"},
                {"CRC", "USD", "0.0019"},
                {"USD", "CRC", "515.00"},
                {"NIO", "USD", "0.027"},
                {"USD", "NIO", "36.65"},
                {"SVC", "USD", "0.11"},
                {"USD", "SVC", "8.75"}
        };

        for (String[] rate : initialRates) {
            ContentValues values = new ContentValues();
            values.put(COLUMN_FROM_CODE, rate[0]);
            values.put(COLUMN_TO_CODE, rate[1]);
            values.put(COLUMN_RATE_VALUE, Double.parseDouble(rate[2]));
            db.insert(TABLE_RATES, null, values);
        }
    }

    // --- MÉTODOS OPERACIONALES ---

    // Obtener la tasa de cambio específica entre dos monedas
    public double getExchangeRate(String from, String to) {
        SQLiteDatabase db = this.getReadableDatabase();
        double rate = 1.0;

        if (from.equals(to)) return rate;

        Cursor cursor = db.query(TABLE_RATES, new String[]{COLUMN_RATE_VALUE},
                COLUMN_FROM_CODE + "=? AND " + COLUMN_TO_CODE + "=?",
                new String[]{from, to}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            rate = cursor.getDouble(0);
            cursor.close();
        }
        return rate;
    }

    // Insertar en el historial una nueva conversión
    public long insertConversion(String from, String to, double amount, double result, String date) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_CONV_FROM, from);
        values.put(COLUMN_CONV_TO, to);
        values.put(COLUMN_CONV_AMOUNT, amount);
        values.put(COLUMN_CONV_RESULT, result);
        values.put(COLUMN_CONV_DATE, date);
        values.put(COLUMN_CONV_FAVORITE, 0);

        return db.insert(TABLE_CONVERSIONS, null, values);
    }

    // Actualizar estado de favorito de una conversión
    public void toggleFavoriteConversion(int id, int isFavorite) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_CONV_FAVORITE, isFavorite);
        db.update(TABLE_CONVERSIONS, values, COLUMN_CONV_ID + "=?", new String[]{String.valueOf(id)});
    }

    // Insertar o actualizar tasa personalizada
    public void saveCustomRate(String from, String to, double rateValue) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_RATE_VALUE, rateValue);

        int rows = db.update(TABLE_RATES, values, COLUMN_FROM_CODE + "=? AND " + COLUMN_TO_CODE + "=?", new String[]{from, to});
        if (rows == 0) { // Si no existía esa combinación, la crea
            values.put(COLUMN_FROM_CODE, from);
            values.put(COLUMN_TO_CODE, to);
            db.insert(TABLE_RATES, null, values);
        }
    }
}