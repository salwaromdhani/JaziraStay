package com.example.jazirastay;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AdminReservationsActivity extends AppCompatActivity {

    private SwipeRefreshLayout swipeRefreshLayout;
    private RecyclerView recyclerView;
    private TextView txtAdminTotalSomme, txtAdminEmpty;
    private final List<JSONObject> reservationList = new ArrayList<>();
    private ReservationAdapter adapter;
    private static final String TAG = "JaziraStay";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_reservations);

        ImageButton btnRetour = findViewById(R.id.btnRetourAdminRes);
        if (btnRetour != null) btnRetour.setOnClickListener(v -> finish());

        swipeRefreshLayout = findViewById(R.id.swipeRefreshAdminRes);
        recyclerView = findViewById(R.id.recyclerViewAdminRes);
        txtAdminTotalSomme = findViewById(R.id.txtAdminTotalSomme);
        txtAdminEmpty = findViewById(R.id.txtAdminEmpty);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ReservationAdapter(reservationList, null);
        recyclerView.setAdapter(adapter);

        swipeRefreshLayout.setOnRefreshListener(this::chargerToutesLesReservations);

        chargerToutesLesReservations();
    }

    private void chargerToutesLesReservations() {
        swipeRefreshLayout.setRefreshing(true);
        txtAdminEmpty.setVisibility(View.GONE);

        ApiJazira.lire("Reservations", (ok, message, json) -> {
            swipeRefreshLayout.setRefreshing(false);
            if (ok && json != null) {
                try {
                    JSONArray data = json.getJSONArray("data");
                    reservationList.clear();
                    double sommeTotale = 0.0;

                    for (int i = 0; i < data.length(); i++) {
                        JSONObject r = data.optJSONObject(i);
                        if (r == null) continue;

                        String statut = r.optString("statut", "Confirmée");
                        if (!"Annulée".equalsIgnoreCase(statut)) {
                            double montant = r.optDouble("total", r.optDouble("montant", 0.0));
                            sommeTotale += montant;
                        }

                        String paiement = r.optString("paiement", "Paiement à l'hôtel");
                        String modePaiementAffiche = paiement.equals("Paiement à l'hôtel") ? "Sur place (Paiement à l'hôtel)" : "Total en ligne (" + paiement + ")";
                        r.put("paiement_affiche", modePaiementAffiche);

                        reservationList.add(r);
                    }

                    txtAdminTotalSomme.setText(String.format(Locale.getDefault(), "%.2f TND", sommeTotale));
                    adapter.notifyDataSetChanged();

                    if (reservationList.isEmpty()) {
                        txtAdminEmpty.setVisibility(View.VISIBLE);
                    }

                    Log.d(TAG, "AdminReservationsActivity - Total réservations chargées : " + reservationList.size() + " - Somme: " + sommeTotale);
                } catch (Exception e) {
                    Log.e(TAG, "Erreur parsing admin reservations", e);
                    chargerReservationsAdminSQLite();
                }
            } else {
                chargerReservationsAdminSQLite();
            }
        });
    }

    private void chargerReservationsAdminSQLite() {
        Log.d(TAG, "Chargement des réservations Admin depuis SQLite...");
        reservationList.clear();
        double sommeTotale = 0.0;

        try {
            MabaseSQLite dbHelper = new MabaseSQLite(this);
            android.database.sqlite.SQLiteDatabase db = dbHelper.getReadableDatabase();
            android.database.Cursor cursor = db.rawQuery("SELECT * FROM " + MabaseSQLite.TABLE_RESERVATIONS, null);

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

                    if (!"Annulée".equalsIgnoreCase(statut)) {
                        sommeTotale += montant;
                    }

                    String modePaiementAffiche = (paiement != null && paiement.equals("Paiement à l'hôtel")) ?
                            "Sur place (Paiement à l'hôtel)" : "Total en ligne (" + (paiement != null ? paiement : "Sur place") + ")";
                    r.put("paiement_affiche", modePaiementAffiche);

                    r.put("code", (code != null && !code.isEmpty()) ? code : "JZ-" + (10000 + resId));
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
                } while (cursor.moveToNext());
            }
            cursor.close();
            db.close();
        } catch (Exception e) {
            Log.e(TAG, "Erreur lecture SQLite admin reservations", e);
        }

        txtAdminTotalSomme.setText(String.format(Locale.getDefault(), "%.2f TND", sommeTotale));
        adapter.notifyDataSetChanged();

        if (reservationList.isEmpty()) {
            txtAdminEmpty.setVisibility(View.VISIBLE);
        } else {
            txtAdminEmpty.setVisibility(View.GONE);
        }
    }
}
