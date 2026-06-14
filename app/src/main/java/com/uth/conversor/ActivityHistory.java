package com.uth.conversor;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.uth.conversor.Models.ConversionAdapter;
import com.uth.conversor.Database.DatabaseHelper;
import com.uth.conversor.Models.Conversion;

import java.util.ArrayList;
import java.util.List;

public class ActivityHistory extends AppCompatActivity {

    private RecyclerView rvHistory;
    private ConversionAdapter adapter;
    private List<Conversion> conversionList;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_history);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);
        rvHistory = findViewById(R.id.rvHistory);
        rvHistory.setLayoutManager(new LinearLayoutManager(this));

        conversionList = new ArrayList<>();
        loadHistoryFromDatabase();

        adapter = new ConversionAdapter(conversionList, (conversion, position) -> {
            int newFavoriteStatus = (conversion.getIsFavorite() == 1) ? 0 : 1;
            conversion.setIsFavorite(newFavoriteStatus);

            // Actualizar en SQLite
            dbHelper.toggleFavoriteConversion(conversion.getId(), newFavoriteStatus);

            // Notificar al adaptador para refrescar la estrella visualmente
            adapter.notifyItemChanged(position);
        });

        rvHistory.setAdapter(adapter);
    }

    private void loadHistoryFromDatabase() {
        conversionList.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // Consultar el historial ordenado por ID descendente
        Cursor cursor = db.query(DatabaseHelper.TABLE_CONVERSIONS, null,
                null, null, null, null, DatabaseHelper.COLUMN_CONV_ID + " DESC");

        if (cursor != null) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CONV_ID));
                String from = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CONV_FROM));
                String to = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CONV_TO));
                double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CONV_AMOUNT));
                double result = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CONV_RESULT));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CONV_DATE));
                int isFav = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CONV_FAVORITE));

                conversionList.add(new Conversion(id, from, to, amount, result, date, isFav));
            }
            cursor.close();
        }
    }
}