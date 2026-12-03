package com.example.jazirastay;

import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.journeyapps.barcodescanner.BarcodeEncoder;

import java.io.OutputStream;
import java.util.EnumMap;
import java.util.Map;

// Activité affichant le QR Code d'enregistrement (Check-in) 800x800 noir sur blanc (contenant juste le code), luminosité maximale
public class QrCheckinActivity extends AppCompatActivity {

    private Bitmap qrBitmap;
    private String reservationCode;
    private static final String TAG = "JaziraStay";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_checkin);

        // Forcer la luminosité maximale de l'écran pour faciliter le scan à la réception
        WindowManager.LayoutParams layoutParams = getWindow().getAttributes();
        layoutParams.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_FULL;
        getWindow().setAttributes(layoutParams);

        // Bouton retour
        ImageButton btnRetour = findViewById(R.id.btnRetourQr);
        if (btnRetour != null) {
            btnRetour.setOnClickListener(v -> finish());
        }

        // Récupérer les données passées par l'intent
        String client = getIntent().getStringExtra("client");
        String chambre = getIntent().getStringExtra("chambre");
        String dates = getIntent().getStringExtra("dates");
        String heure = getIntent().getStringExtra("heure");
        String personnes = getIntent().getStringExtra("personnes");
        String options = getIntent().getStringExtra("options");
        String total = getIntent().getStringExtra("total");
        reservationCode = getIntent().getStringExtra("code");

        if (reservationCode == null || reservationCode.isEmpty()) {
            reservationCode = "JZ-48217";
        }

        Log.d(TAG, "QrCheckinActivity - Code de réservation : " + reservationCode);

        // Mettre à jour les TextViews
        TextView txtClient = findViewById(R.id.txtQrClient);
        TextView txtChambre = findViewById(R.id.txtQrChambre);
        TextView txtDates = findViewById(R.id.txtQrDates);
        TextView txtHeure = findViewById(R.id.txtQrHeure);
        TextView txtPersonnes = findViewById(R.id.txtQrPersonnes);
        TextView txtOptions = findViewById(R.id.txtQrOptions);
        TextView txtTotal = findViewById(R.id.txtQrTotal);

        if (txtClient != null) txtClient.setText("Client : " + (client != null ? client : "client@jazirastay.com"));
        if (txtChambre != null) txtChambre.setText("Chambre : " + (chambre != null ? chambre : "Chambre Standard"));
        if (txtDates != null) txtDates.setText("Dates : " + (dates != null ? dates : "15/07/2025 - 22/07/2025"));
        if (txtHeure != null) txtHeure.setText("Heure d'arrivée : " + (heure != null ? heure : "14:00"));
        if (txtPersonnes != null) txtPersonnes.setText("Personnes : " + (personnes != null ? personnes : "2 adultes"));
        if (txtOptions != null) txtOptions.setText("Options : " + (options != null ? options : "Wi-Fi, Climatisation"));
        if (txtTotal != null) txtTotal.setText("Total : " + (total != null ? total : "580 TND"));

        // Générer le QR Code (800x800, marge 2, noir sur blanc, contenant JUSTE le code ex: "JZ-48217")
        genererQrCode(reservationCode);

        // Bouton Enregistrer
        AppCompatButton btnSave = findViewById(R.id.btnSaveQr);
        if (btnSave != null) {
            btnSave.setOnClickListener(v -> sauvegarderQrCode());
        }

        // Bouton Partager
        AppCompatButton btnShare = findViewById(R.id.btnShareQr);
        if (btnShare != null) {
            btnShare.setOnClickListener(v -> partagerQrCode());
        }
    }

    private void genererQrCode(String contenu) {
        try {
            Log.d(TAG, "Génération du QR Code 800x800 pour le contenu : " + contenu);
            Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
            hints.put(EncodeHintType.MARGIN, 2); // Marge 2 requise

            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix bitMatrix = writer.encode(contenu, BarcodeFormat.QR_CODE, 800, 800, hints);
            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            qrBitmap = barcodeEncoder.createBitmap(bitMatrix);

            ImageView imgQr = findViewById(R.id.imgQrCode);
            if (imgQr != null) {
                imgQr.setImageBitmap(qrBitmap);
            }
        } catch (Exception e) {
            Log.e(TAG, "Erreur génération QR Code", e);
            Toast.makeText(this, "Erreur génération QR Code", Toast.LENGTH_SHORT).show();
        }
    }

    private void sauvegarderQrCode() {
        if (qrBitmap == null) {
            Toast.makeText(this, "Aucun QR code à enregistrer", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            String filename = "JaziraStay_QR_" + reservationCode + ".png";
            Uri imageUri;
            ContentValues values = new ContentValues();
            values.put(MediaStore.Images.Media.DISPLAY_NAME, filename);
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/JaziraStay");
            }
            imageUri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
            if (imageUri != null) {
                try (OutputStream out = getContentResolver().openOutputStream(imageUri)) {
                    qrBitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
                    Toast.makeText(this, "QR Code enregistré dans la galerie !", Toast.LENGTH_LONG).show();
                    Log.d(TAG, "QR Code enregistré : " + filename);
                }
            } else {
                Toast.makeText(this, "Erreur lors de l'enregistrement", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "Erreur sauvegarde QR Code", e);
            Toast.makeText(this, "Erreur : " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void partagerQrCode() {
        if (qrBitmap == null) return;
        try {
            String path = MediaStore.Images.Media.insertImage(getContentResolver(), qrBitmap, "JaziraStay QR", "Mon QR code de réservation JaziraStay");
            Uri uri = Uri.parse(path);
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("image/png");
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.putExtra(Intent.EXTRA_TEXT, "Voici mon QR code de réservation JaziraStay (" + reservationCode + ")");
            startActivity(Intent.createChooser(intent, "Partager le QR Code"));
            Log.d(TAG, "Partage QR Code initié pour : " + reservationCode);
        } catch (Exception e) {
            Log.e(TAG, "Erreur partage QR Code", e);
            Toast.makeText(this, "Erreur partage : " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
