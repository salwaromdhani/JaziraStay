package com.example.jazirastay;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

// Base de données SQLite locale mise à jour en version 6 (ajout code, numero_chambre, adultes, enfants, options, detail_prix)
public class MabaseSQLite extends SQLiteOpenHelper {

    private static final int DATABASE_VERSION = 6;
    private static final String DATABASE_NAME = "JaziraStay.db";

    public static final String TABLE_CLIENTS = "clients";
    public static final String COL_ID = "id";
    public static final String COL_NOM = "lastname";
    public static final String COL_PRENOM = "firstname";
    public static final String COL_EMAIL = "email";
    public static final String COL_TELEPHONE = "telephone";
    public static final String COL_PASSWORD = "pwd";
    public static final String COL_ROLE = "role";
    public static final String COL_DATE = "date_inscription";

    public static final String TABLE_RESERVATIONS = "reservations";
    public static final String COL_RES_ID = "res_id";
    public static final String COL_RES_CLIENT_ID = "client_id";
    public static final String COL_CHAMBRE = "chambre";
    public static final String COL_CODE = "code";
    public static final String COL_NUMERO_CHAMBRE = "numero_chambre";
    public static final String COL_ARRIVEE = "date_arrivee";
    public static final String COL_DEPART = "date_depart";
    public static final String COL_MONTANT = "montant";
    public static final String COL_STATUT = "statut";
    public static final String COL_HEURE_ARRIVEE = "heure_arrivee";
    public static final String COL_DATE_RESERVATION = "date_reservation";
    public static final String COL_PAIEMENT = "paiement";
    public static final String COL_ADULTES = "adultes";
    public static final String COL_ENFANTS = "enfants";
    public static final String COL_OPTIONS = "options";
    public static final String COL_DETAIL_PRIX = "detail_prix";

    private static final String CREATE_TABLE_CLIENTS = "CREATE TABLE " + TABLE_CLIENTS + " ("
            + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COL_NOM + " TEXT NOT NULL, "
            + COL_PRENOM + " TEXT NOT NULL, "
            + COL_EMAIL + " TEXT NOT NULL UNIQUE, "
            + COL_TELEPHONE + " TEXT NOT NULL, "
            + COL_PASSWORD + " TEXT NOT NULL, "
            + COL_ROLE + " TEXT DEFAULT 'client', "
            + COL_DATE + " DATETIME DEFAULT CURRENT_TIMESTAMP);";

    private static final String CREATE_TABLE_RESERVATIONS = "CREATE TABLE " + TABLE_RESERVATIONS + " ("
            + COL_RES_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COL_RES_CLIENT_ID + " INTEGER, "
            + COL_CHAMBRE + " TEXT, "
            + COL_CODE + " TEXT, "
            + COL_NUMERO_CHAMBRE + " TEXT, "
            + COL_ARRIVEE + " TEXT, "
            + COL_DEPART + " TEXT, "
            + COL_MONTANT + " REAL, "
            + COL_STATUT + " TEXT DEFAULT 'Confirmée', "
            + COL_HEURE_ARRIVEE + " TEXT, "
            + COL_DATE_RESERVATION + " TEXT, "
            + COL_PAIEMENT + " TEXT, "
            + COL_ADULTES + " INTEGER, "
            + COL_ENFANTS + " TEXT, "
            + COL_OPTIONS + " TEXT, "
            + COL_DETAIL_PRIX + " TEXT, "
            + "FOREIGN KEY(" + COL_RES_CLIENT_ID + ") REFERENCES " + TABLE_CLIENTS + "(" + COL_ID + "));";

    public MabaseSQLite(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_CLIENTS);
        db.execSQL(CREATE_TABLE_RESERVATIONS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 6) {
            try {
                db.execSQL("ALTER TABLE " + TABLE_RESERVATIONS + " ADD COLUMN " + COL_CODE + " TEXT;");
                db.execSQL("ALTER TABLE " + TABLE_RESERVATIONS + " ADD COLUMN " + COL_NUMERO_CHAMBRE + " TEXT;");
                db.execSQL("ALTER TABLE " + TABLE_RESERVATIONS + " ADD COLUMN " + COL_ADULTES + " INTEGER;");
                db.execSQL("ALTER TABLE " + TABLE_RESERVATIONS + " ADD COLUMN " + COL_ENFANTS + " TEXT;");
                db.execSQL("ALTER TABLE " + TABLE_RESERVATIONS + " ADD COLUMN " + COL_OPTIONS + " TEXT;");
                db.execSQL("ALTER TABLE " + TABLE_RESERVATIONS + " ADD COLUMN " + COL_DETAIL_PRIX + " TEXT;");
            } catch (Exception e) {
                db.execSQL("DROP TABLE IF EXISTS " + TABLE_RESERVATIONS);
                db.execSQL("DROP TABLE IF EXISTS " + TABLE_CLIENTS);
                onCreate(db);
            }
        } else {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_RESERVATIONS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_CLIENTS);
            onCreate(db);
        }
    }
}
