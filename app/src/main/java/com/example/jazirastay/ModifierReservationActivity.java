package com.example.jazirastay;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class ModifierReservationActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_modifier_reservation);

        ImageButton btnRetourModif = findViewById(R.id.btnRetourModif);
        btnRetourModif.setOnClickListener(v -> finish());

        Spinner spinnerModifChambre = findViewById(R.id.spinnerModifChambre);
        String[] chambres = {
                "204 - Double",
                "101 - Simple",
                "310 - Suite"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, chambres);
        spinnerModifChambre.setAdapter(adapter);

        AppCompatButton btnEnregistrer = findViewById(R.id.btnEnregistrer);
        btnEnregistrer.setOnClickListener(v -> {
            Toast.makeText(this, "Réservation modifiée avec succès !", Toast.LENGTH_LONG).show();
            finish();
        });

        AppCompatButton btnAnnuler = findViewById(R.id.btnAnnuler);
        btnAnnuler.setOnClickListener(v -> finish());
    }
}
