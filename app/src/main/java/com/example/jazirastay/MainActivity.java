package com.example.jazirastay;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "JaziraStay";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Activation de l'icône œil pour afficher/masquer le mot de passe
        android.widget.EditText editTextPassword = findViewById(R.id.editTextPassword);
        setupPasswordToggle(editTextPassword);

        // Bouton retour vers l'accueil
        findViewById(R.id.btnRetourLogin).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AccueilActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        // ---------- LIEN « Mot de passe oublié ? » ----------
        TextView txtoublie = findViewById(R.id.txtoublie);
        txtoublie.setOnClickListener(v -> {
            android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(MainActivity.this);
            builder.setTitle("Mot de passe oublié");
            builder.setMessage("Entrez votre email pour recevoir les instructions de réinitialisation :");

            final android.widget.EditText input = new android.widget.EditText(MainActivity.this);
            input.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
            input.setHint("exemple@mail.com");
            builder.setView(input);

            builder.setPositiveButton(R.string.res_enregistrer, (dialog, which) -> {
                String email = input.getText().toString().trim();
                if (!email.isEmpty() && android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    android.widget.Toast.makeText(MainActivity.this, getString(R.string.toast_instructions_sent, email), android.widget.Toast.LENGTH_LONG).show();
                } else {
                    android.widget.Toast.makeText(MainActivity.this, R.string.toast_valid_email_req, android.widget.Toast.LENGTH_SHORT).show();
                }
            });
            builder.setNegativeButton(R.string.res_annuler, (dialog, which) -> dialog.cancel());
            builder.show();
        });

        // ---------- LIEN « Créer un compte » → page Inscription ----------
        TextView txtinscriptionjava = findViewById(R.id.txtinscription);
        txtinscriptionjava.setOnClickListener(v -> {
            Intent inscriptionActivity = new Intent(MainActivity.this, Inscription.class);
            startActivity(inscriptionActivity);
        });

        // ---------- BOUTON « Se connecter » (btnconnect1) ----------
        android.widget.Button btnConnect = findViewById(R.id.btnconnect1);
        btnConnect.setOnClickListener(v -> {
            String email = ((android.widget.EditText) findViewById(R.id.editTextEmail)).getText().toString().trim();
            String pwd = ((android.widget.EditText) findViewById(R.id.editTextPassword)).getText().toString();

            android.widget.TextView txtFormVal = findViewById(R.id.txtformval);

            if (email.isEmpty() || pwd.isEmpty()) {
                txtFormVal.setText(R.string.log_err_fields);
                return;
            }

            // Accès Admin si l'email contient "admin"
            if (email.toLowerCase().contains("admin")) {
                txtFormVal.setText("");
                // Enregistrement de la session admin dans SharedPreferences "session"
                getSharedPreferences("session", MODE_PRIVATE).edit()
                        .putString("email", email)
                        .putString("prenom", "Administrateur")
                        .apply();
                Log.d(TAG, "Session administrateur enregistrée pour : " + email);

                android.widget.Toast.makeText(MainActivity.this, R.string.toast_admin_login_success, android.widget.Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(MainActivity.this, GestionClientsActivity.class);
                startActivity(intent);
                finish();
                return;
            }

            User user = new User();
            user.setEmail(email);
            user.setPwd(pwd);

            UserDB userDB = new UserDB(MainActivity.this);
            userDB.open();
            int count = userDB.getUserWithlog(user);
            User u = userDB.getUserWithEmail(email);
            userDB.close();

            if (count > 0) {
                txtFormVal.setText("");
                String prenom = (u != null && u.getFirstname() != null) ? u.getFirstname() : "Client";

                // Enregistrement de la session utilisateur dans SharedPreferences "session"
                getSharedPreferences("session", MODE_PRIVATE).edit()
                        .putString("email", email)
                        .putString("prenom", prenom)
                        .apply();
                Log.d(TAG, "Session utilisateur enregistrée - Email: " + email + ", Prénom: " + prenom);

                android.widget.Toast.makeText(MainActivity.this, R.string.toast_login_success, android.widget.Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(MainActivity.this, ReservationActivity.class);
                startActivity(intent);
                finish();
            } else {
                Log.d(TAG, "Échec de connexion pour l'email : " + email);
                txtFormVal.setText(R.string.log_err_cnx);
            }
        });
    }

    private void setupPasswordToggle(final android.widget.EditText editText) {
        if (editText == null) return;
        editText.setOnTouchListener((v, event) -> {
            final int DRAWABLE_RIGHT = 2;
            if (event.getAction() == android.view.MotionEvent.ACTION_UP) {
                android.graphics.drawable.Drawable drawable = editText.getCompoundDrawables()[DRAWABLE_RIGHT];
                if (drawable != null) {
                    if (event.getX() >= (editText.getWidth() - editText.getPaddingRight() - drawable.getBounds().width() - 30)) {
                        int selection = editText.getSelectionEnd();
                        if (editText.getTransformationMethod() instanceof android.text.method.HideReturnsTransformationMethod) {
                            editText.setTransformationMethod(android.text.method.PasswordTransformationMethod.getInstance());
                        } else {
                            editText.setTransformationMethod(android.text.method.HideReturnsTransformationMethod.getInstance());
                        }
                        if (selection >= 0) {
                            editText.setSelection(selection);
                        }
                        v.performClick();
                        return true;
                    }
                }
            }
            return false;
        });
    }
}
