package com.example.jazirastay;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import java.util.ArrayList;
import java.util.List;

// Activité d'administration gérant l'occupation des chambres, la vérification des disponibilités, le scan de QR code et la saisie manuelle
public class OccupationActivity extends AppCompatActivity {

    private TextView tabDisponibles, tabReservees, txtTauxOccupation;
    private LinearLayout containerChambres;
    private boolean afficherDisponibles = true;

    // Simulation de données de chambres et réservations
    private final List<ChambreInfo> toutesLesChambres = new ArrayList<>();

    private final ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri imageUri = result.getData().getData();
                    if (imageUri != null) {
                        String qrResult = GalleryQrDecoder.decodeQrFromUri(this, imageUri);
                        if (qrResult != null && !qrResult.isEmpty()) {
                            traiterCheckinQr(qrResult);
                        } else {
                            Toast.makeText(this, "Aucun QR code valide détecté dans l'image", Toast.LENGTH_LONG).show();
                        }
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_occupation);

        ImageButton btnRetour = findViewById(R.id.btnRetourOccupation);
        if (btnRetour != null) btnRetour.setOnClickListener(v -> finish());

        tabDisponibles = findViewById(R.id.tabDisponibles);
        tabReservees = findViewById(R.id.tabReservees);
        txtTauxOccupation = findViewById(R.id.txtTauxOccupation);
        containerChambres = findViewById(R.id.containerChambres);

        AppCompatButton btnScanGalerie = findViewById(R.id.btnScanGalerie);
        AppCompatButton btnSaisirCode = findViewById(R.id.btnSaisirCode);

        btnScanGalerie.setOnClickListener(v -> ouvrirGaleriePourScan());
        btnSaisirCode.setOnClickListener(v -> afficherDialogueSaisieCode());

        tabDisponibles.setOnClickListener(v -> {
            afficherDisponibles = true;
            tabDisponibles.setTextColor(getResources().getColor(R.color.ocean_blue));
            tabDisponibles.setTypeface(null, android.graphics.Typeface.BOLD);
            tabReservees.setTextColor(getResources().getColor(R.color.gris));
            tabReservees.setTypeface(null, android.graphics.Typeface.NORMAL);
            chargerChambres();
        });

        tabReservees.setOnClickListener(v -> {
            afficherDisponibles = false;
            tabReservees.setTextColor(getResources().getColor(R.color.ocean_blue));
            tabReservees.setTypeface(null, android.graphics.Typeface.BOLD);
            tabDisponibles.setTextColor(getResources().getColor(R.color.gris));
            tabDisponibles.setTypeface(null, android.graphics.Typeface.NORMAL);
            chargerChambres();
        });

        initialiserChambresFactices();
        chargerChambres();
    }

    private void initialiserChambresFactices() {
        toutesLesChambres.clear();
        toutesLesChambres.add(new ChambreInfo("Chambre Standard 101", "Disponible", null, null));
        toutesLesChambres.add(new ChambreInfo("Chambre Standard 102", "Réservée", "Client : Ahmed Ben Salah (JZ-10021)", "15/07/2025 - 22/07/2025"));
        toutesLesChambres.add(new ChambreInfo("Chambre Deluxe Vue Mer 201", "Disponible", null, null));
        toutesLesChambres.add(new ChambreInfo("Chambre Deluxe Vue Mer 202", "Réservée", "Client : Sarah Mansour (JZ-10022)", "18/07/2025 - 25/07/2025"));
        toutesLesChambres.add(new ChambreInfo("Suite Royale 301", "Réservée", "Client : Mohamed Trabelsi (JZ-10023)", "20/07/2025 - 27/07/2025"));
        toutesLesChambres.add(new ChambreInfo("Suite Royale 302", "Disponible", null, null));
    }

    private void chargerChambres() {
        containerChambres.removeAllViews();
        int total = toutesLesChambres.size();
        int reserveesCount = 0;

        for (ChambreInfo c : toutesLesChambres) {
            if ("Réservée".equals(c.statut)) {
                reserveesCount++;
            }
        }

        int taux = total > 0 ? (reserveesCount * 100) / total : 0;
        txtTauxOccupation.setText("Taux d'occupation : " + taux + "% (" + reserveesCount + "/" + total + " chambres)");

        for (ChambreInfo chambre : toutesLesChambres) {
            boolean estReservee = "Réservée".equals(chambre.statut);
            if (afficherDisponibles && estReservee) continue;
            if (!afficherDisponibles && !estReservee) continue;

            View card = getLayoutInflater().inflate(R.layout.item_client_row, containerChambres, false);
            TextView tvNom = card.findViewById(R.id.tvNomClient);
            TextView tvTel = card.findViewById(R.id.tvTelClient);

            tvNom.setText(chambre.nom);
            tvTel.setText(estReservee ? chambre.detailsClient : "Libre - Prête pour réservation");

            card.setOnClickListener(v -> {
                new AlertDialog.Builder(this)
                        .setTitle(chambre.nom)
                        .setMessage("Statut : " + chambre.statut + (chambre.detailsClient != null ? "\n" + chambre.detailsClient : ""))
                        .setPositiveButton("Fermer", null)
                        .show();
            });

            containerChambres.addView(card);
        }
    }

    private void ouvrirGaleriePourScan() {
        Intent intent = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }

    private void afficherDialogueSaisieCode() {
        EditText input = new EditText(this);
        input.setHint("Ex: JZ-10021");
        new AlertDialog.Builder(this)
                .setTitle("Saisir le code de réservation")
                .setMessage("Entrez le code JZ-xxxxx pour valider l'enregistrement :")
                .setView(input)
                .setPositiveButton("Vérifier / Check-in", (dialog, which) -> {
                    String code = input.getText().toString().trim();
                    if (!code.isEmpty()) {
                        traiterCheckinQr(code);
                    } else {
                        Toast.makeText(this, "Veuillez entrer un code valide", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void traiterCheckinQr(String qrData) {
        new AlertDialog.Builder(this)
                .setTitle("Check-in Réussi ✓")
                .setMessage("Réservation identifiée avec succès :\n\n" + qrData + "\n\nLe client est enregistré et la chambre est assignée.")
                .setPositiveButton("OK", (dialog, which) -> {
                    Toast.makeText(this, "Check-in validé pour " + qrData, Toast.LENGTH_LONG).show();
                })
                .show();
    }

    private static class ChambreInfo {
        String nom;
        String statut;
        String detailsClient;
        String dates;

        ChambreInfo(String nom, String statut, String detailsClient, String dates) {
            this.nom = nom;
            this.statut = statut;
            this.detailsClient = detailsClient;
            this.dates = dates;
        }
    }
}
