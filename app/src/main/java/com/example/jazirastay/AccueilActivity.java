package com.example.jazirastay;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.os.LocaleListCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Locale;

public class AccueilActivity extends AppCompatActivity {

    private static final String PREF_NAME = "JaziraPrefs";
    private static final String KEY_DARK_MODE = "darkMode";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Charger le mode sombre enregistré avant setContentView
        SharedPreferences prefs = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        boolean isDarkMode = prefs.getBoolean(KEY_DARK_MODE, false);
        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_accueil);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.imgPrincipale), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Animation d'apparition (fade-in + légère montée) de la carte d'information au démarrage
        com.google.android.material.card.MaterialCardView cardInfo = findViewById(R.id.cardInfo);
        cardInfo.setAlpha(0f);
        cardInfo.setTranslationY(100f);
        cardInfo.animate().alpha(1f).translationY(0f).setDuration(600).setStartDelay(100).start();

        ImageView imgPrincipale = findViewById(R.id.imgPrincipale);
        TextView txtTitre = findViewById(R.id.txtTitre);

        // Références des miniatures et gestion de la bordure sélectionnée en corail
        com.google.android.material.card.MaterialCardView miniPiscine = findViewById(R.id.miniPiscine);
        com.google.android.material.card.MaterialCardView miniChambre = findViewById(R.id.miniChambre);
        com.google.android.material.card.MaterialCardView miniSoiree = findViewById(R.id.miniSoiree);
        com.google.android.material.card.MaterialCardView miniCafe = findViewById(R.id.miniCafe);

        int selectedColor = getResources().getColor(R.color.corail, null);
        int defaultColor = getResources().getColor(R.color.white, null);

        miniPiscine.setOnClickListener(v -> {
            imgPrincipale.setImageResource(R.drawable.photo_piscine);
            txtTitre.setText(getString(R.string.mini_pool));
            miniPiscine.setStrokeColor(selectedColor);
            miniChambre.setStrokeColor(defaultColor);
            miniSoiree.setStrokeColor(defaultColor);
            miniCafe.setStrokeColor(defaultColor);
        });
        miniChambre.setOnClickListener(v -> {
            imgPrincipale.setImageResource(R.drawable.photo_chambre);
            txtTitre.setText(getString(R.string.mini_rooms));
            miniPiscine.setStrokeColor(defaultColor);
            miniChambre.setStrokeColor(selectedColor);
            miniSoiree.setStrokeColor(defaultColor);
            miniCafe.setStrokeColor(defaultColor);
        });
        miniSoiree.setOnClickListener(v -> {
            imgPrincipale.setImageResource(R.drawable.photo_soiree);
            txtTitre.setText(getString(R.string.mini_evenings));
            miniPiscine.setStrokeColor(defaultColor);
            miniChambre.setStrokeColor(defaultColor);
            miniSoiree.setStrokeColor(selectedColor);
            miniCafe.setStrokeColor(defaultColor);
        });
        miniCafe.setOnClickListener(v -> {
            imgPrincipale.setImageResource(R.drawable.photo_cafe);
            txtTitre.setText(getString(R.string.mini_cafe));
            miniPiscine.setStrokeColor(defaultColor);
            miniChambre.setStrokeColor(defaultColor);
            miniSoiree.setStrokeColor(defaultColor);
            miniCafe.setStrokeColor(selectedColor);
        });

        findViewById(R.id.btnRetour).setOnClickListener(v -> finish());

        // Bouton Mode Clair / Sombre (Mise à jour dynamique de l'icône lune/soleil)
        ImageView imgThemeIcon = findViewById(R.id.imgThemeIcon);
        if (isDarkMode) {
            imgThemeIcon.setImageResource(R.drawable.ic_dark_mode);
        } else {
            imgThemeIcon.setImageResource(R.drawable.ic_dark_mode);
        }

        findViewById(R.id.btnThemeToggle).setOnClickListener(v -> {
            boolean currentMode = (AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES);
            SharedPreferences.Editor editor = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit();
            if (currentMode) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                editor.putBoolean(KEY_DARK_MODE, false);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                editor.putBoolean(KEY_DARK_MODE, true);
            }
            editor.apply();
            recreate();
        });

        // Bouton Langue et code langue actuel ("FR", "EN", "ع")
        TextView txtLangCode = findViewById(R.id.txtLangCode);
        String currentLocales = AppCompatDelegate.getApplicationLocales().toLanguageTags();
        if (currentLocales.isEmpty()) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("fr"));
            currentLocales = "fr";
        }

        if (currentLocales.contains("ar")) {
            txtLangCode.setText("ع");
        } else if (currentLocales.contains("en")) {
            txtLangCode.setText("EN");
        } else {
            txtLangCode.setText("FR");
        }

        findViewById(R.id.btnLangueToggle).setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(AccueilActivity.this, v);
            popup.getMenu().add(0, 1, 0, "Français");
            popup.getMenu().add(0, 2, 1, "English");
            popup.getMenu().add(0, 3, 2, "العربية");

            popup.setOnMenuItemClickListener(item -> {
                String langTag = "fr";
                int id = item.getItemId();
                if (id == 2) {
                    langTag = "en";
                } else if (id == 3) {
                    langTag = "ar";
                }
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(langTag));
                return true;
            });
            popup.show();
        });

        // Interaction description (voir plus / voir moins)
        TextView txtDescription = findViewById(R.id.txtDescription);
        final String court = getString(R.string.home_desc_text) + " " + getString(R.string.home_see_more);
        final String complet = getString(R.string.home_desc_text) + " " + getString(R.string.home_desc_complet);
        final boolean[] estEtendu = {false};

        txtDescription.setText(court);
        txtDescription.setOnClickListener(v -> {
            estEtendu[0] = !estEtendu[0];
            txtDescription.setText(estEtendu[0] ? complet : court);
        });

        // Bouton flottant Contacter l'hôtel (WhatsApp / Téléphone)
        findViewById(R.id.btnContactWhatsApp).setOnClickListener(v -> {
            String url = "https://wa.me/" + Config.WHATSAPP_NUMBER + "?text=" + Uri.encode("Bonjour, j'ai une question sur une réservation JaziraStay");
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(url));
            try {
                startActivity(intent);
            } catch (Exception e) {
                Intent phoneIntent = new Intent(Intent.ACTION_DIAL);
                phoneIntent.setData(Uri.parse("tel:" + Config.TELEPHONE_HOTEL));
                startActivity(phoneIntent);
            }
        });

        // Charger les avis vérifiés depuis Google Sheets
        chargerAvisVerifier();

        // Boutons bas de page
        findViewById(R.id.btnReserver).setOnClickListener(v -> {
            startActivity(new Intent(AccueilActivity.this, ReservationActivity.class));
        });

        findViewById(R.id.btnCreerCompteHome).setOnClickListener(v -> {
            startActivity(new Intent(AccueilActivity.this, Inscription.class));
        });

        findViewById(R.id.btnConnexionHome).setOnClickListener(v -> {
            startActivity(new Intent(AccueilActivity.this, MainActivity.class));
        });
    }

    private void chargerAvisVerifier() {
        ApiJazira.lire("Avis", (ok, message, json) -> {
            if (ok && json != null) {
                try {
                    JSONArray data = json.getJSONArray("data");
                    TextView txtRating = findViewById(R.id.txtRating);
                    LinearLayout layoutAvis = findViewById(R.id.layoutAvisRecents);

                    if (data.length() == 0) {
                        txtRating.setText(getString(R.string.rating_new));
                        if (layoutAvis != null) {
                            layoutAvis.removeAllViews();
                            TextView tv = new TextView(this);
                            tv.setText(getString(R.string.reviews_empty));
                            tv.setTextColor(getResources().getColor(R.color.texteSecondaire));
                            layoutAvis.addView(tv);
                        }
                    } else {
                        double sum = 0;
                        int count = data.length();
                        for (int i = 0; i < count; i++) {
                            JSONObject r = data.getJSONObject(i);
                            sum += r.optDouble("note", 5.0);
                        }
                        double avg = sum / count;
                        txtRating.setText(String.format(Locale.getDefault(), getString(R.string.rating_reviews_count), avg, count));

                        if (layoutAvis != null) {
                            layoutAvis.removeAllViews();
                            int start = Math.max(0, count - 3);
                            for (int i = count - 1; i >= start; i--) {
                                JSONObject r = data.getJSONObject(i);
                                String prenom = r.optString("prenom", "Client");
                                String chambre = r.optString("chambre", "");
                                double note = r.optDouble("note", 5.0);
                                String comm = r.optString("commentaire", "");

                                TextView reviewTv = new TextView(this);
                                reviewTv.setText("★ " + note + " / 5 - " + prenom + " (" + chambre + ")\n\"" + comm + "\"");
                                reviewTv.setTextColor(getResources().getColor(R.color.texte));
                                reviewTv.setTextSize(13f);
                                reviewTv.setPadding(0, 4, 0, 8);
                                layoutAvis.addView(reviewTv);
                            }
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }
}
