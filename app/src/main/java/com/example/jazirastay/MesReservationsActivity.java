package com.example.jazirastay;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

// Activité gérant l'affichage des réservations dynamiques, programme fidélité et actions utilisateur
public class MesReservationsActivity extends AppCompatActivity implements ReservationAdapter.OnReservationActionListener {

    private SwipeRefreshLayout swipeRefreshLayout;
    private RecyclerView recyclerViewReservations;
    private LinearLayout layoutEmpty, layoutError;
    private TextView txtFidelitePoints, txtFidelitePalier, txtErrorMsg;
    private ProgressBar progressFidelite;
    private AppCompatButton btnRetry;

    private String userEmail, userPrenom;
    private final List<JSONObject> reservationList = new ArrayList<>();
    private ReservationAdapter adapter;
    private static final String TAG = "JaziraStay";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mes_reservations);

        // 1. Vérification de la session (SharedPreferences "session")
        SharedPreferences prefs = getSharedPreferences("session", MODE_PRIVATE);
        userEmail = prefs.getString("email", null);
        userPrenom = prefs.getString("prenom", "Client");

        Log.d(TAG, "MesReservationsActivity session check - email: " + userEmail + ", prenom: " + userPrenom);

        if (userEmail == null || userEmail.isEmpty()) {
            Log.d(TAG, "Aucune session active. Affichage du prompt de connexion.");
            new AlertDialog.Builder(this)
                    .setTitle("Connexion requise")
                    .setMessage("Veuillez vous connecter pour voir vos réservations.")
                    .setPositiveButton("Se connecter", (dialog, which) -> {
                        Intent intent = new Intent(MesReservationsActivity.this, MainActivity.class);
                        startActivity(intent);
                        finish();
                    })
                    .setNegativeButton("Retour", (dialog, which) -> {
                        finish();
                    })
                    .setCancelable(false)
                    .show();
            return;
        }

        // 2. Initialisation des composants UI
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        recyclerViewReservations = findViewById(R.id.recyclerViewReservations);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        layoutError = findViewById(R.id.layoutError);
        txtFidelitePoints = findViewById(R.id.txtFidelitePoints);
        txtFidelitePalier = findViewById(R.id.txtFidelitePalier);
        progressFidelite = findViewById(R.id.progressFidelite);
        txtErrorMsg = findViewById(R.id.txtErrorMsg);
        btnRetry = findViewById(R.id.btnRetry);

        recyclerViewReservations.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ReservationAdapter(reservationList, this);
        recyclerViewReservations.setAdapter(adapter);

        swipeRefreshLayout.setOnRefreshListener(this::chargerReservations);
        btnRetry.setOnClickListener(v -> chargerReservations());

        // Bouton Retour
        ImageButton btnRetourMesRes = findViewById(R.id.btnRetourMesRes);
        btnRetourMesRes.setOnClickListener(v -> {
            Intent intent = new Intent(MesReservationsActivity.this, AccueilActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        // Bouton Nouvelle Réservation
        AppCompatButton btnNouvelleRes = findViewById(R.id.btnNouvelleRes);
        btnNouvelleRes.setOnClickListener(v -> {
            Intent intent = new Intent(MesReservationsActivity.this, ReservationActivity.class);
            startActivity(intent);
        });

        // Bottom Nav Bar tabs
        TextView navAccueil = findViewById(R.id.navAccueil);
        if (navAccueil != null) {
            navAccueil.setOnClickListener(v -> {
                Intent intent = new Intent(MesReservationsActivity.this, AccueilActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            });
        }

        TextView navProfil = findViewById(R.id.navProfil);
        if (navProfil != null) {
            navProfil.setOnClickListener(v -> {
                Intent intent = new Intent(MesReservationsActivity.this, GestionClientsActivity.class);
                startActivity(intent);
            });
        }

        // 3. Charger les réservations dynamiques
        chargerReservations();
    }

    private void chargerReservations() {
        swipeRefreshLayout.setRefreshing(true);
        layoutEmpty.setVisibility(View.GONE);
        layoutError.setVisibility(View.GONE);

        Log.d(TAG, "Chargement des réservations pour l'email : " + userEmail);

        ApiJazira.lire("Reservations", (ok, message, json) -> {
            swipeRefreshLayout.setRefreshing(false);
            if (ok && json != null) {
                try {
                    JSONArray data = json.getJSONArray("data");
                    reservationList.clear();
                    double totalSpentTerminated = 0.0;

                    for (int i = 0; i < data.length(); i++) {
                        JSONObject r = data.optJSONObject(i);
                        if (r == null) continue;

                        String emailRes = r.optString("email", "").trim();
                        // Filtrer par email connecté (ou si admin, afficher tout)
                        if (emailRes.equalsIgnoreCase(userEmail) || userEmail.toLowerCase().contains("admin")) {
                            reservationList.add(r);

                            String statut = r.optString("statut", "Confirmée");
                            if ("Terminée".equalsIgnoreCase(statut)) {
                                double montant = r.optDouble("total", r.optDouble("montant", 0.0));
                                totalSpentTerminated += montant;
                            }
                        }
                    }

                    if (reservationList.isEmpty()) {
                        chargerReservationsDepuisSQLite();
                    } else {
                        Collections.sort(reservationList, (r1, r2) -> {
                            String d1 = r1.optString("arrivee", r1.optString("date_arrivee", ""));
                            String d2 = r2.optString("arrivee", r2.optString("date_arrivee", ""));
                            return parseDate(d1).compareTo(parseDate(d2));
                        });

                        adapter.notifyDataSetChanged();

                        // Programme de fidélité : 1 point par 100 TND dépensés sur réservations "Terminée"
                        int points = (int) (totalSpentTerminated / 100.0);
                        mettreAJourFidelite(points);
                        Log.d(TAG, "Nombre de réservations affichées : " + reservationList.size());
                    }

                } catch (Exception e) {
                    Log.e(TAG, "Erreur parsing réservations", e);
                    chargerReservationsDepuisSQLite();
                }
            } else {
                Log.d(TAG, "Erreur chargement API réservations : " + message);
                chargerReservationsDepuisSQLite();
            }
        });
    }

    private void chargerReservationsDepuisSQLite() {
        Log.d(TAG, "Chargement des réservations depuis SQLite local pour : " + userEmail);
        reservationList.clear();
        double totalSpentTerminated = 0.0;

        try {
            int clientId = -1;
            UserDB userDB = new UserDB(this);
            userDB.open();
            User u = userDB.getUserWithEmail(userEmail);
            if (u != null) clientId = u.getId();
            userDB.close();

            MabaseSQLite dbHelper = new MabaseSQLite(this);
            android.database.sqlite.SQLiteDatabase db = dbHelper.getReadableDatabase();

            String query = "SELECT * FROM " + MabaseSQLite.TABLE_RESERVATIONS;
            String[] selectionArgs = null;
            if (clientId != -1 && !userEmail.toLowerCase().contains("admin")) {
                query = "SELECT * FROM " + MabaseSQLite.TABLE_RESERVATIONS + " WHERE " + MabaseSQLite.COL_RES_CLIENT_ID + " = ? OR " + MabaseSQLite.COL_RES_CLIENT_ID + " = -1 OR " + MabaseSQLite.COL_RES_CLIENT_ID + " IS NULL";
                selectionArgs = new String[]{String.valueOf(clientId)};
            }

            android.database.Cursor cursor = db.rawQuery(query, selectionArgs);

            if (cursor.moveToFirst()) {
                do {
                    JSONObject r = new JSONObject();
                    int resId = cursor.getInt(cursor.getColumnIndexOrThrow(MabaseSQLite.COL_RES_ID));
                    String code = cursor.getString(cursor.getColumnIndexOrThrow(MabaseSQLite.COL_CODE));
                    String chambre = cursor.getString(cursor.getColumnIndexOrThrow(MabaseSQLite.COL_CHAMBRE));
                    String arrivee = cursor.getString(cursor.getColumnIndexOrThrow(MabaseSQLite.COL_ARRIVEE));
                    String depart = cursor.getString(cursor.getColumnIndexOrThrow(MabaseSQLite.COL_DEPART));
                    double montant = cursor.getDouble(cursor.getColumnIndexOrThrow(MabaseSQLite.COL_MONTANT));
                    String statut = cursor.getString(cursor.getColumnIndexOrThrow(MabaseSQLite.COL_STATUT));
                    String heure = cursor.getString(cursor.getColumnIndexOrThrow(MabaseSQLite.COL_HEURE_ARRIVEE));
                    int adultes = cursor.getInt(cursor.getColumnIndexOrThrow(MabaseSQLite.COL_ADULTES));
                    String enfants = cursor.getString(cursor.getColumnIndexOrThrow(MabaseSQLite.COL_ENFANTS));
                    String options = cursor.getString(cursor.getColumnIndexOrThrow(MabaseSQLite.COL_OPTIONS));
                    String detailPrix = cursor.getString(cursor.getColumnIndexOrThrow(MabaseSQLite.COL_DETAIL_PRIX));
                    String paiement = cursor.getString(cursor.getColumnIndexOrThrow(MabaseSQLite.COL_PAIEMENT));

                    r.put("code", (code != null && !code.isEmpty()) ? code : "JZ-" + (10000 + resId));
                    r.put("email", userEmail);
                    r.put("prenom", userPrenom);
                    r.put("chambre", chambre != null ? chambre : "Chambre Standard");
                    r.put("arrivee", arrivee != null ? arrivee : "");
                    r.put("depart", depart != null ? depart : "");
                    r.put("statut", statut != null ? statut : "Confirmée");
                    r.put("total", montant);
                    r.put("heure", heure != null ? heure : "14:00");
                    r.put("adultes", adultes > 0 ? adultes : 2);
                    r.put("enfants", enfants != null ? enfants : "");
                    r.put("options", options != null ? options : "");
                    r.put("detail_prix", detailPrix != null ? detailPrix : "");
                    r.put("paiement", paiement != null ? paiement : "Sur place");

                    reservationList.add(r);

                    if ("Terminée".equalsIgnoreCase(statut)) {
                        totalSpentTerminated += montant;
                    }
                } while (cursor.moveToNext());
            }
            cursor.close();
            db.close();
        } catch (Exception e) {
            Log.e(TAG, "Erreur lecture SQLite réservations", e);
        }

        Collections.sort(reservationList, (r1, r2) -> {
            String d1 = r1.optString("arrivee", r1.optString("date_arrivee", ""));
            String d2 = r2.optString("arrivee", r2.optString("date_arrivee", ""));
            return parseDate(d1).compareTo(parseDate(d2));
        });

        adapter.notifyDataSetChanged();

        int points = (int) (totalSpentTerminated / 100.0);
        mettreAJourFidelite(points);

        if (reservationList.isEmpty()) {
            layoutEmpty.setVisibility(View.VISIBLE);
            layoutError.setVisibility(View.GONE);
        } else {
            layoutEmpty.setVisibility(View.GONE);
            layoutError.setVisibility(View.GONE);
        }
    }

    private Date parseDate(String dateStr) {
        try {
            SimpleDateFormat sdf1 = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            return sdf1.parse(dateStr);
        } catch (Exception e) {
            try {
                SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                return sdf2.parse(dateStr);
            } catch (Exception ex) {
                return new Date(0);
            }
        }
    }

    private void mettreAJourFidelite(int points) {
        txtFidelitePoints.setText(getString(R.string.loyalty_points, points));
        progressFidelite.setProgress(Math.min(points, 50));
        if (points >= 50) {
            txtFidelitePalier.setText(getString(R.string.loyalty_palier_reached));
        } else {
            int reste = 50 - points;
            txtFidelitePalier.setText(getString(R.string.loyalty_palier_need, reste));
        }
        Log.d(TAG, "Programme fidélité mis à jour : " + points + " points.");
    }

    @Override
    public void onQrCodeClick(JSONObject reservation) {
        String code = reservation.optString("code", "JZ-12345");
        String chambre = reservation.optString("chambre", "Chambre Standard");
        String arrivee = reservation.optString("arrivee", reservation.optString("date_arrivee", ""));
        String depart = reservation.optString("depart", reservation.optString("date_depart", ""));
        String dates = arrivee + " - " + depart;
        String heure = reservation.optString("heure", "14:00");
        String adultes = reservation.optString("adultes", "2");
        String options = reservation.optString("options", "Wi-Fi");
        double total = reservation.optDouble("total", reservation.optDouble("montant", 580.0));

        Log.d(TAG, "Ouverture QrCheckinActivity pour le code : " + code);
        Intent intent = new Intent(MesReservationsActivity.this, QrCheckinActivity.class);
        intent.putExtra("client", userEmail);
        intent.putExtra("chambre", chambre);
        intent.putExtra("dates", dates);
        intent.putExtra("heure", heure);
        intent.putExtra("personnes", adultes + " adultes");
        intent.putExtra("options", options);
        intent.putExtra("total", total + " TND");
        intent.putExtra("code", code);
        startActivity(intent);
    }

    @Override
    public void onAnnulerClick(JSONObject reservation) {
        String code = reservation.optString("code", "");
        if (code.isEmpty()) {
            Toast.makeText(this, "Code de réservation introuvable", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Annuler la réservation")
                .setMessage("Êtes-vous sûr de vouloir annuler la réservation " + code + " ?")
                .setPositiveButton("Oui, annuler", (dialog, which) -> {
                    Log.d(TAG, "Demande d'annulation pour la réservation : " + code);
                    ApiJazira.annuler(code, (ok, message, json) -> {
                        if (ok) {
                            Toast.makeText(this, "Réservation annulée avec succès", Toast.LENGTH_SHORT).show();
                            chargerReservations();
                        } else {
                            Toast.makeText(this, "Erreur : " + message, Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Non", null)
                .show();
    }

    @Override
    public void onAvisClick(JSONObject reservation) {
        String chambre = reservation.optString("chambre", "Chambre Standard");
        dialogLaisserAvis(chambre);
    }

    @Override
    public void onModifierClick(JSONObject reservation) {
        Log.d(TAG, "Ouverture ModifierReservationActivity");
        Intent intent = new Intent(MesReservationsActivity.this, ModifierReservationActivity.class);
        startActivity(intent);
    }

    private void dialogLaisserAvis(String chambre) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 32, 32, 32);

        RatingBar ratingBar = new RatingBar(this);
        ratingBar.setNumStars(5);
        ratingBar.setRating(5f);
        layout.addView(ratingBar);

        EditText editComment = new EditText(this);
        editComment.setHint("Votre commentaire sur votre séjour...");
        layout.addView(editComment);

        new AlertDialog.Builder(this)
                .setTitle("Laisser un avis vérifié")
                .setView(layout)
                .setPositiveButton("Envoyer", (dialog, which) -> {
                    float note = ratingBar.getRating();
                    String commentaire = editComment.getText().toString().trim();
                    Log.d(TAG, "Envoi d'un avis vérifié pour " + chambre + " - Note: " + note);
                    ApiJazira.avis(userEmail, userPrenom, chambre, note, commentaire, (ok, message, json) -> {
                        if (ok) {
                            Toast.makeText(this, "Avis envoyé avec succès !", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "Erreur : " + message, Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Annuler", null)
                .show();
    }
}
