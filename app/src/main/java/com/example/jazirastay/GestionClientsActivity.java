package com.example.jazirastay;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GestionClientsActivity extends AppCompatActivity {

    // ===== Adresse du script Google Apps Script =====
    private static final String URL_API = Config.URL_API;
    private static final String CLE = Config.CLE;
    private static final String TAG = "JaziraStay";

    private LinearLayout containerClients;
    private TextView txtAucunClient;
    private EditText editRecherche;
    private final List<User> allClientsList = new ArrayList<>();
    private final List<User> filteredClientsList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gestion_clients);

        containerClients = findViewById(R.id.containerClients);
        txtAucunClient = findViewById(R.id.txtAucunClient);
        editRecherche = findViewById(R.id.editRecherche);

        // Bouton retour
        ImageButton btnRetourClients = findViewById(R.id.btnRetourClients);
        btnRetourClients.setOnClickListener(v -> {
            Intent intent = new Intent(GestionClientsActivity.this, AccueilActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        // Recherche en direct
        if (editRecherche != null) {
            editRecherche.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filtrerClients(s.toString());
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        // Ajouter un client -> Formulaire
        AppCompatButton btnAjouterClient = findViewById(R.id.btnAjouterClient);
        btnAjouterClient.setOnClickListener(v -> {
            Intent intent = new Intent(GestionClientsActivity.this, FormulaireClientActivity.class);
            startActivity(intent);
        });

        // Onglets du bas
        findViewById(R.id.navReservationsTab).setOnClickListener(v -> {
            Intent intent = new Intent(GestionClientsActivity.this, MesReservationsActivity.class);
            startActivity(intent);
        });
        findViewById(R.id.navProfilTab).setOnClickListener(v -> {
            Intent intent = new Intent(GestionClientsActivity.this, ProfilAdminActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        chargerClients();
    }

    // ================== CHARGEMENT ==================
    private void chargerClients() {
        // 1. Clients enregistrés sur le téléphone (SQLite) : affichage immédiat
        allClientsList.clear();
        try {
            UserDB userDB = new UserDB(this);
            userDB.open();
            List<User> clientsSqlite = userDB.getAllClients();
            userDB.close();
            Set<String> emails = new HashSet<>();
            for (User u : clientsSqlite) {
                String e = u.getEmail() != null ? u.getEmail().trim().toLowerCase() : "";
                if (!e.isEmpty() && emails.add(e)) allClientsList.add(u);
            }
        } catch (Exception e) {
            Log.e(TAG, "Erreur SQLite", e);
        }
        filtrerClients(texteRecherche());

        // 2. Clients de Google Sheets : chargés en arrière-plan (pas sur le thread principal)
        new Thread(() -> {
            List<User> distants = new ArrayList<>();
            String erreur = null;

            // Feuille "Clients"
            try {
                JSONArray data = lireFeuille("Clients");
                for (int i = 0; i < data.length(); i++) {
                    JSONObject c = data.optJSONObject(i);
                    if (c == null) continue;
                    String email = c.optString("email", "").trim();
                    if (email.isEmpty()) continue;
                    distants.add(new User(0, email, "",
                            c.optString("telephone", ""),
                            c.optString("prenom", ""),
                            c.optString("nom", "")));
                }
            } catch (Exception e) {
                Log.e(TAG, "Erreur lecture feuille Clients:"+e, e);
                erreur = e.getMessage();
            }

            // Feuille "Reservations" : ajoute aussi les personnes qui ont réservé
            try {
                JSONArray dataRes = lireFeuille("Reservations");
                for (int i = 0; i < dataRes.length(); i++) {
                    JSONObject r = dataRes.optJSONObject(i);
                    if (r == null) continue;
                    String email = r.optString("email", "").trim();
                    if (email.isEmpty()) continue;
                    distants.add(new User(0, email, "", "",
                            r.optString("prenom", "Client"), ""));
                }
            } catch (Exception e) {
                Log.e(TAG, "Erreur lecture feuille Reservations:"+e, e);
            }

            final String erreurFinale = erreur;
            runOnUiThread(() -> {
                if (isFinishing()) return;

                // Fusion sans doublons (par e-mail)
                Set<String> deja = new HashSet<>();
                for (User u : allClientsList) {
                    if (u.getEmail() != null) deja.add(u.getEmail().trim().toLowerCase());
                }
                List<User> nouveaux = new ArrayList<>();
                for (User u : distants) {
                    if (deja.add(u.getEmail().toLowerCase())) {
                        allClientsList.add(u);
                        nouveaux.add(u);
                    }
                }
                filtrerClients(texteRecherche());

                // Sauvegarde des nouveaux clients sur le téléphone
                if (!nouveaux.isEmpty()) {
                    try {
                        UserDB db = new UserDB(this);
                        db.open();
                        for (User u : nouveaux) db.insertUser(u);
                        db.close();
                    } catch (Exception e) {
                        Log.e(TAG, "Erreur sauvegarde SQLite", e);
                    }
                }

                if (erreurFinale != null && allClientsList.isEmpty()) {
                    Toast.makeText(this, "Connexion impossible : " + erreurFinale,
                            Toast.LENGTH_LONG).show();
                }
            });
        }).start();
    }

    // Lit une feuille Google Sheets et renvoie la liste "data"
    private JSONArray lireFeuille(String feuille) throws Exception {
        URL url = new URL(URL_API + "?cle=" + CLE + "&feuille=" + URLEncoder.encode(feuille, "UTF-8"));
        HttpURLConnection c = (HttpURLConnection) url.openConnection();
        c.setInstanceFollowRedirects(true);
        c.setConnectTimeout(15000);
        c.setReadTimeout(20000);

        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"))) {
            String ligne;
            while ((ligne = br.readLine()) != null) sb.append(ligne);
        } finally {
            c.disconnect();
        }
        Log.d(TAG, "Réponse " + feuille + " : " + sb);

        JSONObject rep = new JSONObject(sb.toString());
        if (!rep.optBoolean("ok")) throw new Exception(rep.optString("message", "Erreur script"));
        return rep.getJSONArray("data");
    }

    private String texteRecherche() {
        return editRecherche != null ? editRecherche.getText().toString() : "";
    }

    // ================== RECHERCHE + AFFICHAGE ==================
    private void filtrerClients(String query) {
        filteredClientsList.clear();
        String q = query != null ? query.trim().toLowerCase() : "";

        for (User client : allClientsList) {
            String prenom = client.getFirstname() != null ? client.getFirstname() : "";
            String nom = client.getLastname() != null ? client.getLastname() : "";
            String nomComplet = (nom + " " + prenom).toLowerCase();
            String prenomNom = (prenom + " " + nom).toLowerCase();
            String email = client.getEmail() != null ? client.getEmail().toLowerCase() : "";
            String tel = client.getTelephone() != null ? client.getTelephone().toLowerCase() : "";

            if (q.isEmpty() || nomComplet.contains(q) || prenomNom.contains(q)
                    || email.contains(q) || tel.contains(q)) {
                filteredClientsList.add(client);
            }
        }
        afficherClientsView();
    }

    private void afficherClientsView() {
        if (containerClients == null) return;

        // Supprime les anciennes lignes, garde l'en-tête (Nom / Téléphone / Action)
        if (containerClients.getChildCount() > 1) {
            containerClients.removeViews(1, containerClients.getChildCount() - 1);
        }

        if (filteredClientsList.isEmpty()) {
            if (txtAucunClient != null) txtAucunClient.setVisibility(View.VISIBLE);
            return;
        }
        if (txtAucunClient != null) txtAucunClient.setVisibility(View.GONE);

        for (User client : filteredClientsList) {
            View row = getLayoutInflater().inflate(R.layout.item_client_row, containerClients, false);
            TextView tvNom = row.findViewById(R.id.tvNomClient);
            TextView tvTel = row.findViewById(R.id.tvTelClient);

            String prenom = client.getFirstname() != null ? client.getFirstname() : "";
            String nom = client.getLastname() != null ? client.getLastname() : "";
            String nomAffiche = (nom + " " + prenom).trim();
            if (nomAffiche.isEmpty()) nomAffiche = client.getEmail();

            tvNom.setText(nomAffiche);
            tvTel.setText(client.getTelephone() != null && !client.getTelephone().isEmpty()
                    ? client.getTelephone() : "—");

            row.setOnClickListener(v -> {
                Intent intent = new Intent(GestionClientsActivity.this, FicheClientActivity.class);
                intent.putExtra("client_email", client.getEmail());
                startActivity(intent);
            });

            containerClients.addView(row);
        }
    }
}