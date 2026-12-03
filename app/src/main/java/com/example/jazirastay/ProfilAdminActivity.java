package com.example.jazirastay;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class ProfilAdminActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profil_admin);

        ImageButton btnRetourProfil = findViewById(R.id.btnRetourProfil);
        btnRetourProfil.setOnClickListener(v -> finish());

        // Bouton pour ouvrir le Tableau de bord (DashboardActivity)
        AppCompatButton btnDashboard = findViewById(R.id.btnOuvrirDashboard);
        if (btnDashboard != null) {
            btnDashboard.setOnClickListener(v -> {
                Intent intent = new Intent(ProfilAdminActivity.this, DashboardActivity.class);
                startActivity(intent);
            });
        }

        // Bouton pour ouvrir la gestion d'occupation des chambres
        AppCompatButton btnOccupation = findViewById(R.id.btnOuvrirOccupation);
        if (btnOccupation != null) {
            btnOccupation.setOnClickListener(v -> {
                Intent intent = new Intent(ProfilAdminActivity.this, OccupationActivity.class);
                startActivity(intent);
            });
        }

        // Bouton pour ouvrir la gestion des réservations et paiements admin
        AppCompatButton btnAdminRes = findViewById(R.id.btnOuvrirAdminRes);
        if (btnAdminRes != null) {
            btnAdminRes.setOnClickListener(v -> {
                Intent intent = new Intent(ProfilAdminActivity.this, AdminReservationsActivity.class);
                startActivity(intent);
            });
        }

        AppCompatButton btnDeconnexion = findViewById(R.id.btnDeconnexion);
        btnDeconnexion.setOnClickListener(v -> {
            Toast.makeText(this, "Déconnexion réussie", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(ProfilAdminActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }
}
