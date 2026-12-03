package com.example.jazirastay;

import android.os.Bundle;
import android.util.Log;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DashboardActivity extends AppCompatActivity {

    private TextView txtTotalRes, txtTurnover, txtTotalNights, txtCommission, txtTotalClients;
    private BarChart barChart;
    private LinearLayout layoutChambresPopulaires;
    private AppCompatButton btnActualiserDashboard;
    private static final String TAG = "JaziraStay";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        ImageButton btnRetourDashboard = findViewById(R.id.btnRetourDashboard);
        btnRetourDashboard.setOnClickListener(v -> finish());

        txtTotalRes = findViewById(R.id.txtTotalRes);
        txtTurnover = findViewById(R.id.txtTurnover);
        txtTotalNights = findViewById(R.id.txtTotalNights);
        txtCommission = findViewById(R.id.txtCommission);
        txtTotalClients = findViewById(R.id.txtTotalClients);
        barChart = findViewById(R.id.barChart);
        layoutChambresPopulaires = findViewById(R.id.layoutChambresPopulaires);
        btnActualiserDashboard = findViewById(R.id.btnActualiserDashboard);

        btnActualiserDashboard.setOnClickListener(v -> chargerDonnees());

        chargerDonnees();
    }

    private void chargerDonnees() {
        Toast.makeText(this, "Actualisation en cours...", Toast.LENGTH_SHORT).show();

        // 1. Lire la feuille Clients
        ApiJazira.lire("Clients", (okClients, messageClients, jsonClients) -> {
            if (okClients && jsonClients != null) {
                try {
                    JSONArray data = jsonClients.getJSONArray("data");
                    txtTotalClients.setText(String.valueOf(data.length()));
                } catch (Exception e) {
                    Log.e(TAG, "Erreur parsing clients", e);
                }
            }
        });

        // 2. Lire la feuille Reservations
        ApiJazira.lire("Reservations", (okRes, messageRes, jsonRes) -> {
            if (okRes && jsonRes != null) {
                try {
                    JSONArray data = jsonRes.getJSONArray("data");
                    analyserReservations(data);
                } catch (Exception e) {
                    Log.e(TAG, "Erreur parsing reservations", e);
                    Toast.makeText(this, "Erreur chargement des réservations", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Erreur réseau : " + messageRes, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void analyserReservations(JSONArray reservations) {
        int totalResVal = 0;
        double turnoverVal = 0.0;
        int totalNightsVal = 0;

        // Suivi par mois (0 = Jan, 11 = Déc)
        int[] reservationsParMois = new int[12];
        // Suivi par chambre
        Map<String, Integer> chambresCount = new HashMap<>();

        for (int i = 0; i < reservations.length(); i++) {
            JSONObject r = reservations.optJSONObject(i);
            if (r == null) continue;

            String statut = r.optString("statut", "Confirmée");
            // Exclure les réservations annulées
            if ("Annulée".equalsIgnoreCase(statut)) {
                continue;
            }

            totalResVal++;

            double total = r.optDouble("total", 0.0);
            if (total == 0.0) {
                total = r.optDouble("montant", 0.0);
            }
            turnoverVal += total;

            int nuits = r.optInt("nuits", 1);
            totalNightsVal += nuits;

            // Analyse mois (format date_reservation "yyyy-MM-dd HH:mm" ou arrivee "dd/MM/yyyy")
            String dateRes = r.optString("date_reservation", "");
            if (dateRes.length() >= 7) {
                try {
                    String moisStr = dateRes.substring(5, 7);
                    int mois = Integer.parseInt(moisStr) - 1;
                    if (mois >= 0 && mois < 12) {
                        reservationsParMois[mois]++;
                    }
                } catch (Exception ignored) {}
            }

            // Analyse chambre
            String chambre = r.optString("chambre", "Chambre Standard");
            chambresCount.put(chambre, chambresCount.getOrDefault(chambre, 0) + 1);
        }

        // Mettre à jour les tuiles
        txtTotalRes.setText(String.valueOf(totalResVal));
        txtTurnover.setText(String.format(Locale.getDefault(), "%.0f TND", turnoverVal));
        txtTotalNights.setText(String.valueOf(totalNightsVal));

        double commission = turnoverVal * 0.15;
        txtCommission.setText(String.format(Locale.getDefault(), "%.0f TND", commission));

        // Mettre à jour le graphique MPAndroidChart
        configurerGraphique(reservationsParMois);

        // Mettre à jour la liste des chambres populaires
        afficherChambresPopulaires(chambresCount);
    }

    private void configurerGraphique(int[] moisData) {
        List<BarEntry> entries = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            entries.add(new BarEntry(i, moisData[i]));
        }

        BarDataSet dataSet = new BarDataSet(entries, "Réservations");
        dataSet.setColor(getResources().getColor(R.color.principale)); // Cyan / lagon
        dataSet.setValueTextColor(getResources().getColor(R.color.titre));
        dataSet.setValueTextSize(12f);

        BarData barData = new BarData(dataSet);
        barChart.setData(barData);
        barChart.getDescription().setEnabled(false);
        barChart.getLegend().setEnabled(false);

        String[] months = new String[]{"Jan", "Fév", "Mar", "Avr", "Mai", "Juin", "Juil", "Août", "Sep", "Oct", "Nov", "Déc"};
        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(months));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setGranularityEnabled(true);
        xAxis.setTextColor(getResources().getColor(R.color.texteSecondaire));

        barChart.getAxisLeft().setTextColor(getResources().getColor(R.color.texteSecondaire));
        barChart.getAxisRight().setEnabled(false);
        barChart.invalidate();
    }

    private void afficherChambresPopulaires(Map<String, Integer> chambresCount) {
        if (layoutChambresPopulaires != null) {
            layoutChambresPopulaires.removeAllViews();

            if (chambresCount.isEmpty()) {
                TextView tv = new TextView(this);
                tv.setText("Aucune réservation pour le moment");
                tv.setTextColor(getResources().getColor(R.color.texteSecondaire));
                layoutChambresPopulaires.addView(tv);
                return;
            }

            // Trier par nombre de réservations décroissant
            List<Map.Entry<String, Integer>> list = new ArrayList<>(chambresCount.entrySet());
            list.sort((a, b) -> b.getValue().compareTo(a.getValue()));

            for (Map.Entry<String, Integer> entry : list) {
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setPadding(0, 8, 0, 8);

                TextView tvNom = new TextView(this);
                tvNom.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                tvNom.setText(entry.getKey());
                tvNom.setTextColor(getResources().getColor(R.color.texte));
                tvNom.setTextSize(14f);

                TextView tvCount = new TextView(this);
                tvCount.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
                tvCount.setText(entry.getValue() + " rés.");
                tvCount.setTextColor(getResources().getColor(R.color.or));
                tvCount.setTextSize(14f);
                tvCount.setTypeface(null, android.graphics.Typeface.BOLD);

                row.addView(tvNom);
                row.addView(tvCount);
                layoutChambresPopulaires.addView(row);
            }
        }
    }
}
