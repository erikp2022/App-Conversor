package com.uth.conversor;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.android.material.textfield.TextInputLayout;
import com.uth.conversor.Database.DatabaseHelper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText etAmount;
    private Spinner spinnerFrom, spinnerTo;
    private Button btnConvert, btnGoHistory;
    private DatabaseHelper dbHelper;

    // Lista de monedas de Centroamérica + USD
    private final String[] currencies = {"USD", "HNL", "GTQ", "CRC", "NIO", "SVC"};
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);

        etAmount = findViewById(R.id.etAmount);
        spinnerFrom = findViewById(R.id.spinnerFrom);
        spinnerTo = findViewById(R.id.spinnerTo);
        btnConvert = findViewById(R.id.btnConvert);
        btnGoHistory = findViewById(R.id.btnGoHistory);
        findViewById(R.id.btnSwap).setOnClickListener(v -> {
            int fromPos = spinnerFrom.getSelectedItemPosition();
            spinnerFrom.setSelection(spinnerTo.getSelectedItemPosition());
            spinnerTo.setSelection(fromPos);
        });

        // Configurar adaptadores para los Spinners
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_item, currencies);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFrom.setAdapter(adapter);
        spinnerTo.setAdapter(adapter);

        // Valores por defecto iniciales estéticos
        spinnerFrom.setSelection(1); // HNL
        spinnerTo.setSelection(0);   // USD

        btnConvert.setOnClickListener(v -> {
            String amountStr = etAmount.getText().toString().trim();
            if (amountStr.isEmpty()) {
                etAmount.setError(getString(R.string.error_invalid_amount));
                return;
            }

            double amount = Double.parseDouble(amountStr);
            String fromCode = spinnerFrom.getSelectedItem().toString();
            String toCode = spinnerTo.getSelectedItem().toString();

            // Obtener tasa desde la BD SQLite
            double rate = dbHelper.getExchangeRate(fromCode, toCode);
            double result = amount * rate;

            // Obtener fecha actual estructurada
            String currentDate = new SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.getDefault()).format(new Date());

            // Guardar en Historial local
            dbHelper.insertConversion(fromCode, toCode, amount, result, currentDate);

            // Enviar datos detallados a la pantalla de Resultado
            Intent intent = new Intent(MainActivity.this, ActivityResult.class);
            intent.putExtra("FROM_CODE", fromCode);
            intent.putExtra("TO_CODE", toCode);
            intent.putExtra("AMOUNT", amount);
            intent.putExtra("RESULT", result);
            intent.putExtra("RATE", rate);
            startActivity(intent);
        });

        btnGoHistory.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ActivityHistory.class);
            startActivity(intent);
        });
    }
}