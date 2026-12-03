package com.example.jazirastay;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class Inscription extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inscription);

        // ---------- 1. Bouton retour « < » ----------
        ImageButton btnRetour = (ImageButton) findViewById(R.id.btnRetour);
        btnRetour.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Inscription.this, AccueilActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }
        });

        // ---------- 2. Lien « Se connecter » ----------
        TextView txtSeConnecter = (TextView) findViewById(R.id.txtSeConnecter);
        txtSeConnecter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Activation icône œil pour mot de passe et confirmation
        setupPasswordToggle((EditText) findViewById(R.id.editPwdIns));
        setupPasswordToggle((EditText) findViewById(R.id.editConfirmIns));

        // Validation en temps réel (« invalid tout de suite »)
        EditText editNom = findViewById(R.id.editNom);
        EditText editPrenom = findViewById(R.id.editPrenom);
        EditText editEmailIns = findViewById(R.id.editEmailIns);
        EditText editTelIns = findViewById(R.id.editTelIns);
        EditText editPwdIns = findViewById(R.id.editPwdIns);
        EditText editConfirmIns = findViewById(R.id.editConfirmIns);

        TextView errNom = findViewById(R.id.errNom);
        TextView errPrenom = findViewById(R.id.errPrenom);
        TextView errEmail = findViewById(R.id.errEmail);
        TextView errTel = findViewById(R.id.errTel);
        TextView errPwd = findViewById(R.id.errPwd);
        TextView errConfirm = findViewById(R.id.errConfirm);

        editNom.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.toString().trim().isEmpty()) {
                    errNom.setText(R.string.log_err_requis);
                } else {
                    errNom.setText("");
                }
            }
            @Override public void afterTextChanged(android.text.Editable s) {}
        });

        editPrenom.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.toString().trim().isEmpty()) {
                    errPrenom.setText(R.string.log_err_requis);
                } else {
                    errPrenom.setText("");
                }
            }
            @Override public void afterTextChanged(android.text.Editable s) {}
        });

        editEmailIns.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                String email = s.toString().trim();
                if (!email.isEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    errEmail.setText(R.string.err_email);
                } else {
                    errEmail.setText("");
                }
            }
            @Override public void afterTextChanged(android.text.Editable s) {}
        });

        editTelIns.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                String tel = s.toString().trim();
                if (!tel.isEmpty() && !tel.matches("[0-9]{8}")) {
                    errTel.setText(R.string.err_tel);
                } else {
                    errTel.setText("");
                }
            }
            @Override public void afterTextChanged(android.text.Editable s) {}
        });

        editPwdIns.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 0 && s.length() < 6) {
                    errPwd.setText(R.string.err_court);
                } else {
                    errPwd.setText("");
                }
            }
            @Override public void afterTextChanged(android.text.Editable s) {}
        });

        editConfirmIns.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                String pwd = editPwdIns.getText().toString();
                if (!s.toString().equals(pwd)) {
                    errConfirm.setText(R.string.err_confirm);
                } else {
                    errConfirm.setText("");
                }
            }
            @Override public void afterTextChanged(android.text.Editable s) {}
        });

        // ---------- 3. Bouton « Créer mon compte » ----------
        Button btnCreer = (Button) findViewById(R.id.btnCreerCompte);
        btnCreer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // a. Récupérer le texte des champs
                String nomstr = ((EditText) findViewById(R.id.editNom)).getText().toString().trim();
                String prenomstr = ((EditText) findViewById(R.id.editPrenom)).getText().toString().trim();
                String emailstr = ((EditText) findViewById(R.id.editEmailIns)).getText().toString().trim();
                String telstr = ((EditText) findViewById(R.id.editTelIns)).getText().toString().trim();
                String pwdstr = ((EditText) findViewById(R.id.editPwdIns)).getText().toString();
                String confirmstr = ((EditText) findViewById(R.id.editConfirmIns)).getText().toString();
                CheckBox conditions = (CheckBox) findViewById(R.id.checkConditions);

                // b. Récupérer les TextView des messages d'erreur
                TextView errNom = (TextView) findViewById(R.id.errNom);
                TextView errPrenom = (TextView) findViewById(R.id.errPrenom);
                TextView errEmail = (TextView) findViewById(R.id.errEmail);
                TextView errTel = (TextView) findViewById(R.id.errTel);
                TextView errPwd = (TextView) findViewById(R.id.errPwd);
                TextView errConfirm = (TextView) findViewById(R.id.errConfirm);
                TextView errConditions = (TextView) findViewById(R.id.errConditions);

                // c. Contrôle de saisie (même méthode que le TP4)
                boolean valid = true;

                if (nomstr.matches("")) {
                    errNom.setText(R.string.log_err_requis);
                    valid = false;
                } else {
                    errNom.setText("");
                }

                if (prenomstr.matches("")) {
                    errPrenom.setText(R.string.log_err_requis);
                    valid = false;
                } else {
                    errPrenom.setText("");
                }

                if (!Patterns.EMAIL_ADDRESS.matcher(emailstr).matches()) {
                    errEmail.setText(R.string.err_email);
                    valid = false;
                } else {
                    errEmail.setText("");
                }

                if (!telstr.matches("[0-9]{8}")) {
                    errTel.setText(R.string.err_tel);
                    valid = false;
                } else {
                    errTel.setText("");
                }

                if (pwdstr.length() < 6) {
                    errPwd.setText(R.string.err_court);
                    valid = false;
                } else {
                    errPwd.setText("");
                }

                if (confirmstr.isEmpty() || !confirmstr.equals(pwdstr)) {
                    errConfirm.setText(R.string.err_confirm);
                    valid = false;
                } else {
                    errConfirm.setText("");
                }

                if (!conditions.isChecked()) {
                    errConditions.setText(R.string.err_conditions);
                    valid = false;
                } else {
                    errConditions.setText("");
                }

                // d. Si tout est bon : créer l'utilisateur et l'ajouter dans la base (TP5)
                if (valid) {
                    User u1 = new User();          // constructeur non paramétrique
                    u1.setLastname(nomstr);
                    u1.setFirstname(prenomstr);
                    u1.setEmail(emailstr);
                    u1.setTelephone("+216" + telstr);
                    u1.setPwd(pwdstr);

                    UserDB userdb1 = new UserDB(view.getContext());
                    userdb1.open();

                    if (userdb1.getUserWithEmail(emailstr) != null) {
                        errEmail.setText(R.string.err_existe);
                    } else {
                        long res = userdb1.insertUser(u1);
                        if (res != -1) {
                            Toast.makeText(Inscription.this, R.string.ins_succes,
                                    Toast.LENGTH_LONG).show();

                            // Notification locale d'ouverture de compte
                            NotificationHelper.showAccountCreatedNotification(Inscription.this, prenomstr, emailstr);

                            // Envoi du client vers Google Sheets (onglet "Clients")
                            envoyerVersGoogleSheets(nomstr, prenomstr, emailstr, "+216" + telstr);

                            finish();   // retour à la page de connexion
                        } else {
                            Toast.makeText(Inscription.this, "Erreur lors de l'inscription",
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                    userdb1.close();
                }
            }
        });
    }

    // ---------- 4. Envoi du nouveau client vers Google Sheets ----------
    private void envoyerVersGoogleSheets(String nom, String prenom, String email, String telephone) {
        // On garde le contexte de l'application : la page sera déjà fermée (finish)
        // quand la réponse de Google arrivera.
        final Context appContext = getApplicationContext();

        ApiJazira.inscription(nom, prenom, email, telephone, (ok, message, json) -> {
            Log.d("JaziraStay", "Google Sheets : " + ok + " - " + message);
            if (!ok) {
                Toast.makeText(appContext,
                        "Compte créé, mais non envoyé en ligne : " + message,
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setupPasswordToggle(final EditText editText) {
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