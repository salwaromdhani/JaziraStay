package com.example.jazirastay;

import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointForward;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class ReservationActivity extends AppCompatActivity {

    private long startDateMillis = 0;
    private long endDateMillis = 0;
    private int adultCount = 1;
    private int childUnder6Count = 0;
    private int child612Count = 0;
    private String checkInTimeStr = "14:00";
    private static final String TAG = "JaziraStay";

    private TextView txtArriveeVal, txtDepartVal, txtHeureVal, txtNuits, txtAdultCount, txtChild6Count, txtChild12Count;
    private AppCompatButton btnConfirmerRes;
    private RadioGroup radioGroupPaiement;
    private Spinner spinnerChambre;
    private CheckBox chkClim, chkPetitDej, chkDemiPension, chkParking, chkLitBebe, chkNavette;

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                // Permission gérée
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_reservation);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_reservation), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS);
            }
        }

        ImageButton btnRetourRes = findViewById(R.id.btnRetourRes);
        btnRetourRes.setOnClickListener(v -> {
            Intent intent = new Intent(ReservationActivity.this, AccueilActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        txtArriveeVal = findViewById(R.id.txtArriveeVal);
        txtDepartVal = findViewById(R.id.txtDepartVal);
        txtHeureVal = findViewById(R.id.txtHeureVal);
        txtNuits = findViewById(R.id.txtNuits);
        txtAdultCount = findViewById(R.id.txtAdultCount);
        txtChild6Count = findViewById(R.id.txtChild6Count);
        txtChild12Count = findViewById(R.id.txtChild12Count);
        btnConfirmerRes = findViewById(R.id.btnConfirmerRes);
        radioGroupPaiement = findViewById(R.id.radioGroupPaiement);
        spinnerChambre = findViewById(R.id.spinnerChambre);

        chkClim = findViewById(R.id.chkClim);
        chkPetitDej = findViewById(R.id.chkPetitDej);
        chkDemiPension = findViewById(R.id.chkDemiPension);
        chkParking = findViewById(R.id.chkParking);
        chkLitBebe = findViewById(R.id.chkLitBebe);
        chkNavette = findViewById(R.id.chkNavette);

        // Mutuelle exclusivité Petit-déjeuner / Demi-pension
        chkPetitDej.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked && chkDemiPension.isChecked()) {
                chkDemiPension.setChecked(false);
            }
            if (startDateMillis > 0 && endDateMillis > 0) updateDatesDisplay();
        });
        chkDemiPension.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked && chkPetitDej.isChecked()) {
                chkPetitDej.setChecked(false);
            }
            if (startDateMillis > 0 && endDateMillis > 0) updateDatesDisplay();
        });

        View.OnClickListener optionListener = v -> {
            if (startDateMillis > 0 && endDateMillis > 0) updateDatesDisplay();
        };
        chkClim.setOnClickListener(optionListener);
        chkParking.setOnClickListener(optionListener);
        chkLitBebe.setOnClickListener(optionListener);
        chkNavette.setOnClickListener(optionListener);

        String[] chambres = {
                getString(R.string.res_chambre_normale),
                getString(R.string.res_chambre_standard),
                getString(R.string.res_chambre_vue_mer),
                getString(R.string.res_chambre_suite)
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, chambres);
        spinnerChambre.setAdapter(adapter);
        spinnerChambre.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 1) { // Deluxe et Suite incluent la clim
                    chkClim.setChecked(true);
                    chkClim.setEnabled(false);
                } else {
                    chkClim.setEnabled(true);
                }
                if (startDateMillis > 0 && endDateMillis > 0) updateDatesDisplay();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // 1) CHOIX DES DATES (MaterialDatePicker Range)
        MaterialCardView layoutDateRange = findViewById(R.id.layoutDateRange);
        layoutDateRange.setOnClickListener(v -> {
            CalendarConstraints.Builder constraintsBuilder = new CalendarConstraints.Builder();
            constraintsBuilder.setValidator(DateValidatorPointForward.now());
            Calendar oneYearLater = Calendar.getInstance();
            oneYearLater.add(Calendar.YEAR, 1);
            constraintsBuilder.setEnd(oneYearLater.getTimeInMillis());

            MaterialDatePicker.Builder<androidx.core.util.Pair<Long, Long>> builder =
                    MaterialDatePicker.Builder.dateRangePicker();
            builder.setTitleText(getString(R.string.res_choose_dates));
            builder.setCalendarConstraints(constraintsBuilder.build());
            builder.setTheme(R.style.CustomCalendarTheme);

            MaterialDatePicker<androidx.core.util.Pair<Long, Long>> picker = builder.build();
            picker.addOnPositiveButtonClickListener(selection -> {
                if (selection != null && selection.first != null && selection.second != null) {
                    startDateMillis = selection.first;
                    endDateMillis = selection.second;
                    updateDatesDisplay();
                }
            });
            picker.show(getSupportFragmentManager(), "DATE_PICKER");
        });

        // 2) HEURE D'ARRIVÉE (MaterialTimePicker)
        MaterialCardView layoutCheckInTime = findViewById(R.id.layoutCheckInTime);
        layoutCheckInTime.setOnClickListener(v -> {
            MaterialTimePicker timePicker = new MaterialTimePicker.Builder()
                    .setTimeFormat(TimeFormat.CLOCK_24H)
                    .setHour(14)
                    .setMinute(0)
                    .setInputMode(MaterialTimePicker.INPUT_MODE_CLOCK)
                    .setTitleText(getString(R.string.res_choose_time))
                    .build();

            timePicker.addOnPositiveButtonClickListener(dialog -> {
                int hour = timePicker.getHour();
                int minute = timePicker.getMinute();
                if (hour >= 12 && hour <= 23) {
                    checkInTimeStr = String.format(Locale.getDefault(), "%02d:%02d", hour, minute);
                    txtHeureVal.setText(checkInTimeStr);
                } else {
                    Toast.makeText(this, "L'arrivée est possible entre 12h et 23h", Toast.LENGTH_SHORT).show();
                }
            });
            timePicker.show(getSupportFragmentManager(), "TIME_PICKER");
        });

        // Steppers Personnes avec vérification de capacité maximale
        findViewById(R.id.btnMinusAdult).setOnClickListener(v -> {
            if (adultCount > 1) {
                adultCount--;
                txtAdultCount.setText(String.valueOf(adultCount));
                if (startDateMillis > 0 && endDateMillis > 0) updateDatesDisplay();
            }
        });
        findViewById(R.id.btnPlusAdult).setOnClickListener(v -> {
            int maxCap = getMaxCapacite();
            if ((adultCount + childUnder6Count + child612Count) < maxCap) {
                adultCount++;
                txtAdultCount.setText(String.valueOf(adultCount));
                if (startDateMillis > 0 && endDateMillis > 0) updateDatesDisplay();
            } else {
                Toast.makeText(this, "Capacité maximale de cette chambre : " + maxCap + " personnes", Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.btnMinusChild6).setOnClickListener(v -> {
            if (childUnder6Count > 0) {
                childUnder6Count--;
                txtChild6Count.setText(String.valueOf(childUnder6Count));
                if (startDateMillis > 0 && endDateMillis > 0) updateDatesDisplay();
            }
        });
        findViewById(R.id.btnPlusChild6).setOnClickListener(v -> {
            int maxCap = getMaxCapacite();
            if ((adultCount + childUnder6Count + child612Count) < maxCap) {
                childUnder6Count++;
                txtChild6Count.setText(String.valueOf(childUnder6Count));
                if (startDateMillis > 0 && endDateMillis > 0) updateDatesDisplay();
            } else {
                Toast.makeText(this, "Capacité maximale de cette chambre : " + maxCap + " personnes", Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.btnMinusChild12).setOnClickListener(v -> {
            if (child612Count > 0) {
                child612Count--;
                txtChild12Count.setText(String.valueOf(child612Count));
                if (startDateMillis > 0 && endDateMillis > 0) updateDatesDisplay();
            }
        });
        findViewById(R.id.btnPlusChild12).setOnClickListener(v -> {
            int maxCap = getMaxCapacite();
            if ((adultCount + childUnder6Count + child612Count) < maxCap) {
                child612Count++;
                txtChild12Count.setText(String.valueOf(child612Count));
                if (startDateMillis > 0 && endDateMillis > 0) updateDatesDisplay();
            } else {
                Toast.makeText(this, "Capacité maximale de cette chambre : " + maxCap + " personnes", Toast.LENGTH_SHORT).show();
            }
        });

        // Confirmation button
        btnConfirmerRes.setOnClickListener(v -> {
            EditText editNom = findViewById(R.id.editNomRes);
            EditText editEmail = findViewById(R.id.editEmailRes);
            EditText editTel = findViewById(R.id.editTelRes);
            TextView errNomRes = findViewById(R.id.errNomRes);
            TextView errEmailRes = findViewById(R.id.errEmailRes);
            TextView errTelRes = findViewById(R.id.errTelRes);

            String nom = editNom.getText().toString().trim();
            String email = editEmail.getText().toString().trim();
            String tel = editTel.getText().toString().trim();

            boolean valid = true;
            if (nom.isEmpty()) { errNomRes.setText(R.string.log_err_requis); valid = false; } else { errNomRes.setText(""); }
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) { errEmailRes.setText(R.string.err_email); valid = false; } else { errEmailRes.setText(""); }
            if (!tel.matches("[0-9]{8}")) { errTelRes.setText(R.string.err_tel); valid = false; } else { errTelRes.setText(""); }

            if (startDateMillis == 0 || endDateMillis == 0) {
                Toast.makeText(this, "Veuillez choisir vos dates de séjour", Toast.LENGTH_SHORT).show();
                valid = false;
            }

            if (valid) {
                String modePaiement = "Paiement à l'hôtel";
                int selectedId = radioGroupPaiement.getCheckedRadioButtonId();
                if (selectedId == R.id.radioD17) {
                    modePaiement = "D17 (La Poste)";
                } else if (selectedId == R.id.radioFlouci) {
                    modePaiement = "Flouci";
                } else if (selectedId == R.id.radioCard) {
                    modePaiement = "Carte bancaire";
                }

                if (!modePaiement.equals("Paiement à l'hôtel")) {
                    String finalModePaiement = modePaiement;
                    new AlertDialog.Builder(this)
                            .setTitle(R.string.demo_payment_title)
                            .setMessage(getString(R.string.demo_payment_desc) + "\n\nMode sélectionné : " + finalModePaiement)
                            .setPositiveButton(R.string.demo_confirm, (dialog, which) -> {
                                executerReservation(nom, email, spinnerChambre.getSelectedItem().toString(), finalModePaiement, "Confirmée");
                            })
                            .setNegativeButton(R.string.res_annuler, null)
                            .show();
                } else {
                    executerReservation(nom, email, spinnerChambre.getSelectedItem().toString(), modePaiement, "En attente");
                }
            }
        });
    }

    private int getMaxCapacite() {
        int pos = spinnerChambre != null ? spinnerChambre.getSelectedItemPosition() : 0;
        if (pos == 1) return Tarifs.CAPACITE_STANDARD;
        if (pos == 2) return Tarifs.CAPACITE_DELUXE;
        if (pos == 3) return Tarifs.CAPACITE_SUITE;
        return Tarifs.CAPACITE_NORMALE;
    }

    private void executerReservation(String nom, String email, String chambre, String modePaiement, String statut) {
        SimpleDateFormat sdfDateTime = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        String dateReservation = sdfDateTime.format(new Date());

        SimpleDateFormat sdfDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        String arriveeStr = sdfDate.format(new Date(startDateMillis));
        String departStr = sdfDate.format(new Date(endDateMillis));

        long diffMillis = endDateMillis - startDateMillis;
        long nights = TimeUnit.DAYS.convert(diffMillis, TimeUnit.MILLISECONDS);
        if (nights < 1) nights = 1;

        // Collecter les options et le détail du prix pour SQLite et Google Sheets
        StringBuilder optionsBuilder = new StringBuilder("Wi-Fi (Inclus)");
        int pos = spinnerChambre.getSelectedItemPosition();
        if (pos <= 1 && chkClim.isChecked()) optionsBuilder.append(", Climatisation");
        else if (pos > 1) optionsBuilder.append(", Climatisation");
        if (chkPetitDej.isChecked()) optionsBuilder.append(", Petit-déjeuner");
        if (chkDemiPension.isChecked()) optionsBuilder.append(", Demi-pension");
        if (chkParking.isChecked()) optionsBuilder.append(", Parking");
        if (chkLitBebe.isChecked()) optionsBuilder.append(", Lit bébé");
        if (chkNavette.isChecked()) optionsBuilder.append(", Navette aéroport");
        String optionsStr = optionsBuilder.toString();

        String enfantsStr = childUnder6Count + " (<6 ans), " + child612Count + " (6-12 ans)";

        double basePricePerNight = Tarifs.PRIX_NORMALE;
        if (pos == 1) basePricePerNight = Tarifs.PRIX_STANDARD;
        else if (pos == 2) basePricePerNight = Tarifs.PRIX_DELUXE;
        else if (pos == 3) basePricePerNight = Tarifs.PRIX_SUITE;

        int extraAdults = Math.max(0, adultCount - 2);
        double adultSup = extraAdults * Tarifs.SUP_ADULTE;
        double childSup = child612Count * Tarifs.SUP_ENFANT_6_12;
        double totalPerNight = basePricePerNight + adultSup + childSup;

        double optionsPerNight = 0.0;
        if (pos <= 1 && chkClim.isChecked()) optionsPerNight += Tarifs.OPTION_CLIMATISATION_STANDARD;
        int totalPersonsForMeals = adultCount + child612Count;
        if (chkPetitDej.isChecked()) optionsPerNight += totalPersonsForMeals * Tarifs.OPTION_PETIT_DEJEUNER;
        if (chkDemiPension.isChecked()) optionsPerNight += totalPersonsForMeals * Tarifs.OPTION_DEMI_PENSION;
        if (chkParking.isChecked()) optionsPerNight += totalPersonsForMeals * Tarifs.OPTION_PARKING;

        double subtotal = (totalPerNight + optionsPerNight) * nights;
        if (chkNavette.isChecked()) subtotal += Tarifs.OPTION_NAVETTE;
        double discount = subtotal * Config.REDUCTION_DIRECTE;
        double finalTotal = subtotal - discount;

        // Générer le texte du détail du prix
        StringBuilder detailBuilder = new StringBuilder();
        detailBuilder.append(chambre).append(" : ").append(String.format(Locale.getDefault(), "%.0f TND × %d nuits = %.2f TND\n", basePricePerNight, nights, basePricePerNight * nights));
        if (extraAdults > 0) {
            detailBuilder.append("Adulte supplémentaire : ").append(String.format(Locale.getDefault(), "%.0f TND × %d × %d nuits = %.2f TND\n", Tarifs.SUP_ADULTE, extraAdults, nights, extraAdults * Tarifs.SUP_ADULTE * nights));
        }
        if (child612Count > 0) {
            detailBuilder.append("Enfant 6–12 ans : ").append(String.format(Locale.getDefault(), "%.0f TND × %d × %d nuits = %.2f TND\n", Tarifs.SUP_ENFANT_6_12, child612Count, nights, child612Count * Tarifs.SUP_ENFANT_6_12 * nights));
        }
        if (pos <= 1 && chkClim.isChecked()) {
            detailBuilder.append("Climatisation : ").append(String.format(Locale.getDefault(), "%.0f TND × %d nuits = %.2f TND\n", Tarifs.OPTION_CLIMATISATION_STANDARD, nights, Tarifs.OPTION_CLIMATISATION_STANDARD * nights));
        }
        if (chkPetitDej.isChecked()) {
            detailBuilder.append("Petit-déjeuner : ").append(String.format(Locale.getDefault(), "%.0f TND × %d pers. × %d nuits = %.2f TND\n", Tarifs.OPTION_PETIT_DEJEUNER, totalPersonsForMeals, nights, Tarifs.OPTION_PETIT_DEJEUNER * totalPersonsForMeals * nights));
        }
        if (chkDemiPension.isChecked()) {
            detailBuilder.append("Demi-pension : ").append(String.format(Locale.getDefault(), "%.0f TND × %d pers. × %d nuits = %.2f TND\n", Tarifs.OPTION_DEMI_PENSION, totalPersonsForMeals, nights, Tarifs.OPTION_DEMI_PENSION * totalPersonsForMeals * nights));
        }
        if (chkParking.isChecked()) {
            detailBuilder.append("Parking : ").append(String.format(Locale.getDefault(), "%.0f TND × %d nuits = %.2f TND\n", Tarifs.OPTION_PARKING, nights, Tarifs.OPTION_PARKING * nights));
        }
        if (chkLitBebe.isChecked()) {
            detailBuilder.append("Lit bébé : Gratuit\n");
        }
        if (chkNavette.isChecked()) {
            detailBuilder.append("Navette aéroport : ").append(String.format(Locale.getDefault(), "%.2f TND\n", Tarifs.OPTION_NAVETTE));
        }
        detailBuilder.append("Sous-total : ").append(String.format(Locale.getDefault(), "%.2f TND\n", subtotal));
        detailBuilder.append("Réduction réservation directe (-5 %) : -").append(String.format(Locale.getDefault(), "%.2f TND\n", discount));
        detailBuilder.append("TOTAL : ").append(String.format(Locale.getDefault(), "%.2f TND", finalTotal));
        String detailPrixStr = detailBuilder.toString();

        // 1. Enregistrement local SQLite
        try {
            String codeRes = "JZ-" + (10000 + (int)(Math.random() * 90000));
            int clientId = -1;
            try {
                UserDB userDB = new UserDB(this);
                userDB.open();
                User u = userDB.getUserWithEmail(email);
                if (u != null) clientId = u.getId();
                userDB.close();
            } catch (Exception ignored) {}

            MabaseSQLite dbHelper = new MabaseSQLite(this);
            android.database.sqlite.SQLiteDatabase db = dbHelper.getWritableDatabase();
            android.content.ContentValues values = new android.content.ContentValues();
            values.put(MabaseSQLite.COL_RES_CLIENT_ID, clientId);
            values.put(MabaseSQLite.COL_CODE, codeRes);
            values.put(MabaseSQLite.COL_CHAMBRE, chambre);
            values.put(MabaseSQLite.COL_ARRIVEE, arriveeStr);
            values.put(MabaseSQLite.COL_DEPART, departStr);
            values.put(MabaseSQLite.COL_MONTANT, finalTotal);
            values.put(MabaseSQLite.COL_STATUT, statut);
            values.put(MabaseSQLite.COL_HEURE_ARRIVEE, checkInTimeStr);
            values.put(MabaseSQLite.COL_DATE_RESERVATION, dateReservation);
            values.put(MabaseSQLite.COL_PAIEMENT, modePaiement);
            values.put(MabaseSQLite.COL_ADULTES, adultCount);
            values.put(MabaseSQLite.COL_ENFANTS, enfantsStr);
            values.put(MabaseSQLite.COL_OPTIONS, optionsStr);
            values.put(MabaseSQLite.COL_DETAIL_PRIX, detailPrixStr);
            db.insert(MabaseSQLite.TABLE_RESERVATIONS, null, values);
            db.close();
        } catch (Exception e) {
            Log.e(TAG, "Erreur insertion SQLite réservation", e);
        }

        // 2. Envoi vers Google Sheets (ApiJazira)
        ApiJazira.reservation(
                email,
                nom,
                chambre,
                arriveeStr,
                departStr,
                checkInTimeStr,
                (int) nights,
                finalTotal,
                adultCount,
                enfantsStr,
                optionsStr,
                detailPrixStr,
                modePaiement,
                (ok, message, json) -> Log.d(TAG, "Google Sheets Réservation : " + ok + " - " + message)
        );

        // 3. Notification de confirmation immédiate
        String notifText = "Plage Privée – du " + arriveeStr + " au " + departStr + ", arrivée à " + checkInTimeStr + ". Total : " + String.format(Locale.getDefault(), "%.2f", finalTotal) + " TND (" + modePaiement + ")";
        NotificationHelper.showConfirmationNotification(this, notifText);

        // 4. Planifier le rappel AlarmManager la veille à 10:00
        scheduleReminderAlarm(startDateMillis, checkInTimeStr);

        Toast.makeText(ReservationActivity.this, R.string.res_succes, Toast.LENGTH_LONG).show();
        Intent intent = new Intent(ReservationActivity.this, MesReservationsActivity.class);
        startActivity(intent);
        finish();
    }

    private void updateDatesDisplay() {
        SimpleDateFormat sdf = new SimpleDateFormat("EEE d MMM yyyy", Locale.getDefault());
        String startStr = sdf.format(new Date(startDateMillis));
        String endStr = sdf.format(new Date(endDateMillis));

        txtArriveeVal.setText(startStr);
        txtDepartVal.setText(endStr);

        long diffMillis = endDateMillis - startDateMillis;
        long nights = TimeUnit.DAYS.convert(diffMillis, TimeUnit.MILLISECONDS);
        if (nights < 1) nights = 1;

        txtNuits.setText(nights + " " + getString(R.string.res_nights));

        // Génération du détail du prix ligne par ligne
        int pos = spinnerChambre != null ? spinnerChambre.getSelectedItemPosition() : 0;
        String chambreNom = spinnerChambre != null && spinnerChambre.getSelectedItem() != null ? spinnerChambre.getSelectedItem().toString() : "Chambre Normale";
        double basePricePerNight = Tarifs.PRIX_NORMALE;
        if (pos == 1) basePricePerNight = Tarifs.PRIX_STANDARD;
        else if (pos == 2) basePricePerNight = Tarifs.PRIX_DELUXE;
        else if (pos == 3) basePricePerNight = Tarifs.PRIX_SUITE;

        double baseTotal = basePricePerNight * nights;

        LinearLayout container = findViewById(R.id.containerDetailPrix);
        if (container != null) {
            container.removeAllViews();

            String nuitsTxt = getString(R.string.lbl_nuits);
            String persTxt = getString(R.string.lbl_pers);

            // Ligne Chambre
            addDetailRow(container, chambreNom + " : " + String.format(Locale.getDefault(), "%.0f TND × %d %s", basePricePerNight, nights, nuitsTxt), String.format(Locale.getDefault(), "%.2f TND", baseTotal));

            double subtotal = baseTotal;

            // Adulte supplémentaire
            int extraAdults = Math.max(0, adultCount - 2);
            if (extraAdults > 0) {
                double adultSupTotal = extraAdults * Tarifs.SUP_ADULTE * nights;
                subtotal += adultSupTotal;
                addDetailRow(container, getString(R.string.lbl_extra_adult) + " : " + String.format(Locale.getDefault(), "%.0f TND × %d × %d %s", Tarifs.SUP_ADULTE, extraAdults, nights, nuitsTxt), String.format(Locale.getDefault(), "%.2f TND", adultSupTotal));
            }

            // Enfant 6-12 ans
            if (child612Count > 0) {
                double childSupTotal = child612Count * Tarifs.SUP_ENFANT_6_12 * nights;
                subtotal += childSupTotal;
                addDetailRow(container, getString(R.string.lbl_child_6_12) + " : " + String.format(Locale.getDefault(), "%.0f TND × %d × %d %s", Tarifs.SUP_ENFANT_6_12, child612Count, nights, nuitsTxt), String.format(Locale.getDefault(), "%.2f TND", childSupTotal));
            }

            // Climatisation
            if (pos <= 1 && chkClim.isChecked()) {
                double climTotal = Tarifs.OPTION_CLIMATISATION_STANDARD * nights;
                subtotal += climTotal;
                addDetailRow(container, getString(R.string.lbl_clim) + " : " + String.format(Locale.getDefault(), "%.0f TND × %d %s", Tarifs.OPTION_CLIMATISATION_STANDARD, nights, nuitsTxt), String.format(Locale.getDefault(), "%.2f TND", climTotal));
            }

            int totalPersonsForMeals = adultCount + child612Count;
            if (chkPetitDej.isChecked()) {
                double dejTotal = Tarifs.OPTION_PETIT_DEJEUNER * totalPersonsForMeals * nights;
                subtotal += dejTotal;
                addDetailRow(container, getString(R.string.lbl_petit_dej) + " : " + String.format(Locale.getDefault(), "%.0f TND × %d %s × %d %s", Tarifs.OPTION_PETIT_DEJEUNER, totalPersonsForMeals, persTxt, nights, nuitsTxt), String.format(Locale.getDefault(), "%.2f TND", dejTotal));
            }
            if (chkDemiPension.isChecked()) {
                double dpTotal = Tarifs.OPTION_DEMI_PENSION * totalPersonsForMeals * nights;
                subtotal += dpTotal;
                addDetailRow(container, getString(R.string.lbl_demi_pension) + " : " + String.format(Locale.getDefault(), "%.0f TND × %d %s × %d %s", Tarifs.OPTION_DEMI_PENSION, totalPersonsForMeals, persTxt, nights, nuitsTxt), String.format(Locale.getDefault(), "%.2f TND", dpTotal));
            }
            if (chkParking.isChecked()) {
                double parkTotal = Tarifs.OPTION_PARKING * nights;
                subtotal += parkTotal;
                addDetailRow(container, getString(R.string.lbl_parking) + " : " + String.format(Locale.getDefault(), "%.0f TND × %d %s", Tarifs.OPTION_PARKING, nights, nuitsTxt), String.format(Locale.getDefault(), "%.2f TND", parkTotal));
            }
            if (chkLitBebe.isChecked()) {
                addDetailRow(container, getString(R.string.lbl_lit_bebe_gratuit), "0.00 TND");
            }
            if (chkNavette.isChecked()) {
                subtotal += Tarifs.OPTION_NAVETTE;
                addDetailRow(container, getString(R.string.lbl_navette_aeroport), String.format(Locale.getDefault(), "%.2f TND", Tarifs.OPTION_NAVETTE));
            }

            // Sous-total
            addDetailRow(container, getString(R.string.subtotal), String.format(Locale.getDefault(), "%.2f TND", subtotal));

            // Réduction -5%
            double discount = subtotal * Config.REDUCTION_DIRECTE;
            double finalTotal = subtotal - discount;
            addDetailRow(container, getString(R.string.discount_direct), "-" + String.format(Locale.getDefault(), "%.2f TND", discount));

            TextView txtTotalGrand = findViewById(R.id.txtTotalGrand);
            String finalTotalStr = String.format(Locale.getDefault(), "%.2f TND", finalTotal);
            if (txtTotalGrand != null) {
                txtTotalGrand.setText(finalTotalStr);
            }

            btnConfirmerRes.setText(getString(R.string.res_bouton) + " (" + finalTotalStr + ")");
        }

        btnConfirmerRes.setEnabled(true);
        btnConfirmerRes.setAlpha(1.0f);
    }

    private void addDetailRow(LinearLayout container, String label, String value) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, 4, 0, 4);

        TextView tvLabel = new TextView(this);
        tvLabel.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        tvLabel.setText(label);
        tvLabel.setTextColor(getResources().getColor(R.color.texte));
        tvLabel.setTextSize(13f);

        TextView tvValue = new TextView(this);
        tvValue.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        tvValue.setText(value);
        tvValue.setTextColor(getResources().getColor(R.color.titre));
        tvValue.setTextSize(13f);
        tvValue.setTypeface(null, android.graphics.Typeface.BOLD);

        row.addView(tvLabel);
        row.addView(tvValue);
        container.addView(row);
    }

    private void scheduleReminderAlarm(long arrivalDateMillis, String timeStr) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(arrivalDateMillis);
        cal.add(Calendar.DAY_OF_YEAR, -1);
        cal.set(Calendar.HOUR_OF_DAY, 10);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);

        long reminderTimeMillis = cal.getTimeInMillis();
        if (reminderTimeMillis > System.currentTimeMillis()) {
            Intent intent = new Intent(this, ReminderReceiver.class);
            intent.putExtra("reminder_message", "Rappel : votre séjour à Plage Privée commence demain 🌴 Arrivée prévue à " + timeStr);
            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    this, (int) arrivalDateMillis, intent, PendingIntent.FLAG_IMMUTABLE
            );

            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            if (alarmManager != null) {
                alarmManager.set(AlarmManager.RTC_WAKEUP, reminderTimeMillis, pendingIntent);
            }
        }
    }
}
