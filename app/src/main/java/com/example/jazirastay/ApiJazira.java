package com.example.jazirastay;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

// Cette classe communique avec Google Apps Script (Google Sheets)
public class ApiJazira {

    public interface Reponse {
        void resultat(boolean ok, String message, JSONObject json);
    }

    private static final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build();
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private static final Handler ecran = new Handler(Looper.getMainLooper());
    private static final String TAG = "JaziraStay";

    // ---------- 1) Envoyer un nouveau client ----------
    public static void inscription(String nom, String prenom, String email,
                                   String telephone, Reponse rep) {
        try {
            JSONObject d = new JSONObject();
            d.put("cle", Config.CLE);
            d.put("action", "inscription");
            d.put("nom", nom);
            d.put("prenom", prenom);
            d.put("email", email);
            d.put("telephone", telephone);
            envoyerPost(d, rep);
        } catch (Exception e) {
            rep.resultat(false, "Erreur : " + e.getMessage(), null);
        }
    }

    // ---------- 2) Envoyer une réservation complète ----------
    public static void reservation(String email, String prenom, String chambre,
                                   String arrivee, String depart, String heure,
                                   int nuits, double total, int adultes, String enfants,
                                   String options, String detailPrix, String paiement, Reponse rep) {
        try {
            JSONObject d = new JSONObject();
            d.put("cle", Config.CLE);
            d.put("action", "reservation");
            d.put("email", email);
            d.put("prenom", prenom);
            d.put("chambre", chambre);
            d.put("arrivee", arrivee);
            d.put("depart", depart);
            d.put("heure", heure);
            d.put("nuits", nuits);
            d.put("total", total);
            d.put("adultes", adultes);
            d.put("enfants", enfants);
            d.put("options", options);
            d.put("detail_prix", detailPrix);
            d.put("paiement", paiement);
            envoyerPost(d, rep);
        } catch (Exception e) {
            rep.resultat(false, "Erreur : " + e.getMessage(), null);
        }
    }

    // ---------- 3) Vérifier la disponibilité d'une chambre ----------
    public static void verifierDisponibilite(String chambre, String arrivee, String depart, Reponse rep) {
        String url = Config.URL_API + "?cle=" + Config.CLE + "&action=disponibilite&chambre=" + chambre + "&arrivee=" + arrivee + "&depart=" + depart;
        Request req = new Request.Builder().url(url).get().build();
        executer(req, rep);
    }

    // ---------- 4) Effectuer le Check-in par QR code / code ----------
    public static void checkin(String codeReservation, Reponse rep) {
        try {
            JSONObject d = new JSONObject();
            d.put("cle", Config.CLE);
            d.put("action", "checkin");
            d.put("code", codeReservation);
            envoyerPost(d, rep);
        } catch (Exception e) {
            rep.resultat(false, "Erreur : " + e.getMessage(), null);
        }
    }

    // ---------- 5) Lire une feuille ("Clients" ou "Reservations") ----------
    public static void lire(String feuille, Reponse rep) {
        String url = Config.URL_API + "?cle=" + Config.CLE + "&feuille=" + feuille;
        Request req = new Request.Builder().url(url).get().build();
        executer(req, rep);
    }

    // ---------- 6) Envoyer un avis client ----------
    public static void avis(String email, String prenom, String chambre,
                           float note, String commentaire, Reponse rep) {
        try {
            JSONObject d = new JSONObject();
            d.put("cle", Config.CLE);
            d.put("action", "avis");
            d.put("email", email);
            d.put("prenom", prenom);
            d.put("chambre", chambre);
            d.put("note", note);
            d.put("commentaire", commentaire);
            envoyerPost(d, rep);
        } catch (Exception e) {
            rep.resultat(false, "Erreur : " + e.getMessage(), null);
        }
    }

    // ---------- 7) Annuler une réservation ----------
    public static void annuler(String codeReservation, Reponse rep) {
        try {
            JSONObject d = new JSONObject();
            d.put("cle", Config.CLE);
            d.put("action", "annuler");
            d.put("code", codeReservation);
            envoyerPost(d, rep);
            Log.d(TAG, "ApiJazira.annuler envoyé pour le code : " + codeReservation);
        } catch (Exception e) {
            rep.resultat(false, "Erreur : " + e.getMessage(), null);
        }
    }

    // ----- Fonctions internes -----
    private static void envoyerPost(JSONObject donnees, Reponse rep) {
        RequestBody corps = RequestBody.create(donnees.toString(), JSON);
        Request req = new Request.Builder().url(Config.URL_API).post(corps).build();
        executer(req, rep);
    }

    private static void executer(Request req, Reponse rep) {
        client.newCall(req).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Erreur réseau ApiJazira : ", e);
                ecran.post(() -> rep.resultat(false, "Pas de connexion Internet", null));
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String texte = response.body() != null ? response.body().string() : "";
                Log.d(TAG, "Réponse API (" + response.code() + ") : " + texte);
                ecran.post(() -> {
                    try {
                        JSONObject j = new JSONObject(texte);
                        rep.resultat(j.optBoolean("ok"), j.optString("message"), j);
                    } catch (Exception e) {
                        Log.e(TAG, "Erreur parsing JSON API : ", e);
                        rep.resultat(false, "Réponse invalide du serveur", null);
                    }
                });
            }
        });
    }
}
