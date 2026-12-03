package com.example.jazirastay;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class FormulaireClientActivity extends AppCompatActivity {

    private EditText editNom, editPrenom, editEmail, editTel, editPwd;
    private String clientEmail;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_formulaire_client);

        ImageButton btnRetourForm = findViewById(R.id.btnRetourForm);
        btnRetourForm.setOnClickListener(v -> finish());

        editNom = findViewById(R.id.editFormNom);
        editPrenom = findViewById(R.id.editFormPrenom);
        editEmail = findViewById(R.id.editFormEmail);
        editTel = findViewById(R.id.editFormTel);
        editPwd = findViewById(R.id.editFormPwd);
        setupPasswordToggle(editPwd);

        clientEmail = getIntent().getStringExtra("client_email");

        if (clientEmail != null && !clientEmail.isEmpty()) {
            isEditMode = true;
            chargerDonneesClient();
        }

        AppCompatButton btnEnregistrer = findViewById(R.id.btnEnregistrerClientForm);
        btnEnregistrer.setOnClickListener(v -> enregistrerClient());

        AppCompatButton btnAnnuler = findViewById(R.id.btnAnnulerClientForm);
        btnAnnuler.setOnClickListener(v -> finish());
    }

    private void chargerDonneesClient() {
        UserDB userDB = new UserDB(this);
        userDB.open();
        User client = userDB.getUserWithEmail(clientEmail);
        userDB.close();

        if (client != null) {
            editNom.setText(client.getLastname());
            editPrenom.setText(client.getFirstname());
            editEmail.setText(client.getEmail());
            editTel.setText(client.getTelephone());
            editPwd.setText(client.getPwd());
        }
    }

    private void enregistrerClient() {
        String nom = editNom.getText().toString().trim();
        String prenom = editPrenom.getText().toString().trim();
        String email = editEmail.getText().toString().trim();
        String tel = editTel.getText().toString().trim();
        String pwd = editPwd.getText().toString().trim();

        if (TextUtils.isEmpty(nom) || TextUtils.isEmpty(prenom) || TextUtils.isEmpty(email)) {
            Toast.makeText(this, "Veuillez remplir le nom, prénom et email.", Toast.LENGTH_SHORT).show();
            return;
        }

        UserDB userDB = new UserDB(this);
        userDB.open();

        if (isEditMode) {
            User u = new User(0, email, pwd, tel, prenom, nom);
            userDB.updateUser(clientEmail, u);
            userDB.close();
            Toast.makeText(this, "Client mis à jour avec succès !", Toast.LENGTH_SHORT).show();
        } else {
            User u = new User(0, email, pwd, tel, prenom, nom);
            userDB.insertUser(u);
            userDB.close();
            Toast.makeText(this, "Client enregistré avec succès !", Toast.LENGTH_SHORT).show();
        }

        // Synchroniser également avec l'API Google Sheets si connecté
        ApiJazira.inscription(nom, prenom, email, tel, (ok, message, json) -> {});

        finish();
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
