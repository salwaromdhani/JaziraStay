package com.example.jazirastay;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

public class UserDB {

    private SQLiteDatabase bdd;
    private MabaseSQLite maBaseSQLite;
    private static final String TAG = "JaziraStay";

    public UserDB(Context context) {
        maBaseSQLite = new MabaseSQLite(context);
    }

    public void open() {
        bdd = maBaseSQLite.getWritableDatabase();
    }

    public void close() {
        bdd.close();
    }

    // ---------- INSERTION d'un client ----------
    public long insertUser(User user) {
        ContentValues values = new ContentValues();
        values.put(MabaseSQLite.COL_NOM, user.getLastname());
        values.put(MabaseSQLite.COL_PRENOM, user.getFirstname());
        values.put(MabaseSQLite.COL_EMAIL, user.getEmail());
        values.put(MabaseSQLite.COL_TELEPHONE, user.getTelephone());
        values.put(MabaseSQLite.COL_PASSWORD, user.getPwd());
        values.put(MabaseSQLite.COL_ROLE, "client");

        long res = bdd.insert(MabaseSQLite.TABLE_CLIENTS, null, values);
        if (res != -1) {
            Log.d(TAG, "Client inséré avec succès : " + user.getEmail() + " (ID: " + res + ")");
        } else {
            Log.d(TAG, "Erreur insertion client (email existant ?) : " + user.getEmail());
        }
        return res;
    }

    // ---------- VÉRIFICATION de la connexion ----------
    public int getUserWithlog(User user) {
        Cursor z = bdd.rawQuery("SELECT * FROM " + MabaseSQLite.TABLE_CLIENTS
                        + " WHERE " + MabaseSQLite.COL_EMAIL + " = ? AND " + MabaseSQLite.COL_PASSWORD + " = ?",
                new String[]{user.getEmail(), user.getPwd()});
        int nb = z.getCount();
        z.close();
        return nb;
    }

    // ---------- RÉCUPÉRATION d'un client par email ----------
    public User getUserWithEmail(String email) {
        Cursor c = bdd.rawQuery("SELECT * FROM " + MabaseSQLite.TABLE_CLIENTS
                + " WHERE " + MabaseSQLite.COL_EMAIL + " = ?", new String[]{email});
        return cursorToUser(c);
    }

    // ---------- RÉCUPÉRATION de TOUS les clients (pour l'Admin) ----------
    public List<User> getAllClients() {
        List<User> clients = new ArrayList<>();
        Cursor c = bdd.rawQuery("SELECT * FROM " + MabaseSQLite.TABLE_CLIENTS + " WHERE " + MabaseSQLite.COL_ROLE + " = 'client'", null);
        if (c.moveToFirst()) {
            do {
                User u = new User(
                        c.getInt(0), // id
                        c.getString(3), // email
                        c.getString(5), // pwd
                        c.getString(4), // telephone
                        c.getString(2), // firstname
                        c.getString(1)  // lastname
                );
                clients.add(u);
            } while (c.moveToNext());
        }
        c.close();
        Log.d(TAG, "Nombre de clients lus depuis la BDD : " + clients.size());
        return clients;
    }

    // Conversion curseur en objet User
    private User cursorToUser(Cursor c) {
        if (c.getCount() == 0) {
            c.close();
            return null;
        }
        c.moveToFirst();
        User user = new User(
                c.getInt(0),
                c.getString(3),
                c.getString(5),
                c.getString(4),
                c.getString(2),
                c.getString(1));
        c.close();
        return user;
    }

    // ---------- MISE À JOUR d'un client ----------
    public int updateUser(String oldEmail, User user) {
        ContentValues values = new ContentValues();
        values.put(MabaseSQLite.COL_NOM, user.getLastname());
        values.put(MabaseSQLite.COL_PRENOM, user.getFirstname());
        values.put(MabaseSQLite.COL_EMAIL, user.getEmail());
        values.put(MabaseSQLite.COL_TELEPHONE, user.getTelephone());
        if (user.getPwd() != null && !user.getPwd().isEmpty()) {
            values.put(MabaseSQLite.COL_PASSWORD, user.getPwd());
        }
        int res = bdd.update(MabaseSQLite.TABLE_CLIENTS, values,
                MabaseSQLite.COL_EMAIL + " = ?", new String[]{oldEmail});
        Log.d(TAG, "UserDB.updateUser pour " + oldEmail + " -> résultat: " + res);
        return res;
    }

    // ---------- SUPPRESSION d'un client ----------
    public int deleteUser(String email) {
        int res = bdd.delete(MabaseSQLite.TABLE_CLIENTS,
                MabaseSQLite.COL_EMAIL + " = ?", new String[]{email});
        Log.d(TAG, "UserDB.deleteUser pour " + email + " -> résultat: " + res);
        return res;
    }
}
