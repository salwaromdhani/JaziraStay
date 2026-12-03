package com.example.jazirastay;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class FicheClientActivity extends AppCompatActivity {

    private String clientEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fiche_client);

        ImageButton btnRetourFiche = findViewById(R.id.btnRetourFiche);
        btnRetourFiche.setOnClickListener(v -> finish());

        clientEmail = getIntent().getStringExtra("client_email");
        chargerInfosClient();

        AppCompatButton btnModifier = findViewById(R.id.btnModifierClientFiche);
        btnModifier.setOnClickListener(v -> {
            Intent intent = new Intent(FicheClientActivity.this, FormulaireClientActivity.class);
            intent.putExtra("client_email", clientEmail);
            startActivity(intent);
        });

        AppCompatButton btnSupprimer = findViewById(R.id.btnSupprimerClientFiche);
        btnSupprimer.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Supprimer le client")
                    .setMessage("Êtes-vous sûr de vouloir supprimer ce client ?")
                    .setPositiveButton("Oui, supprimer", (dialog, which) -> {
                        if (clientEmail != null) {
                            UserDB userDB = new UserDB(FicheClientActivity.this);
                            userDB.open();
                            userDB.deleteUser(clientEmail);
                            userDB.close();
                            Toast.makeText(FicheClientActivity.this, "Client supprimé avec succès", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    })
                    .setNegativeButton("Annuler", null)
                    .show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        chargerInfosClient();
    }

    private void chargerInfosClient() {
        if (clientEmail != null) {
            UserDB userDB = new UserDB(this);
            userDB.open();
            User client = userDB.getUserWithEmail(clientEmail);
            userDB.close();

            if (client != null) {
                TextView txtNom = findViewById(R.id.txtFicheNom);
                TextView txtEmail = findViewById(R.id.txtFicheEmail);
                TextView txtTel = findViewById(R.id.txtFicheTel);

                txtNom.setText(client.getLastname() + " " + client.getFirstname());
                txtEmail.setText(client.getEmail());
                txtTel.setText(client.getTelephone());
            }
        }
    }
}
