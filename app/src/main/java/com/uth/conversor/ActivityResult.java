package com.uth.conversor;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class ActivityResult extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_result);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextView tvFinalResult = findViewById(R.id.tvFinalResult);
        TextView tvOriginalAmount = findViewById(R.id.tvOriginalAmount);
        TextView tvAppliedRate = findViewById(R.id.tvAppliedRate);
        Button btnBack = findViewById(R.id.btnBack);

        // Recibir los datos del Intent
        String fromCode = getIntent().getStringExtra("FROM_CODE");
        String toCode = getIntent().getStringExtra("TO_CODE");
        double amount = getIntent().getDoubleExtra("AMOUNT", 0.0);
        double result = getIntent().getDoubleExtra("RESULT", 0.0);
        double rate = getIntent().getDoubleExtra("RATE", 1.0);

        // Asignar los textos con formato profesional
        tvFinalResult.setText(String.format(Locale.US, "%.2f %s", result, toCode));
        tvOriginalAmount.setText(String.format(Locale.US, "%s: %.2f %s", getString(R.string.label_original_amount), amount, fromCode));
        tvAppliedRate.setText(String.format(Locale.US, "%s: 1 %s = %.4f %s", getString(R.string.label_applied_rate), fromCode, rate, toCode));

        btnBack.setOnClickListener(v -> finish()); // Cierra esta actividad y vuelve atrás
    }
}