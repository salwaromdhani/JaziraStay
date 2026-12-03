package com.example.jazirastay;

public class Tarifs {

    // --- PRIX DE BASE PAR NUIT (pour 2 adultes) ---
    public static final double PRIX_NORMALE = 300.0;
    public static final double PRIX_STANDARD = 380.0;
    public static final double PRIX_DELUXE = 580.0;
    public static final double PRIX_SUITE = 950.0;

    // --- CAPACITÉ MAXIMALE ---
    public static final int CAPACITE_NORMALE = 2;
    public static final int CAPACITE_STANDARD = 3;
    public static final int CAPACITE_DELUXE = 4;
    public static final int CAPACITE_SUITE = 6;

    // --- PERSONNES SUPPLÉMENTAIRES (par nuit) ---
    public static final double SUP_ADULTE = 90.0;
    public static final double SUP_ENFANT_6_12 = 45.0;
    public static final double SUP_ENFANT_MOINS_6 = 0.0; // Gratuit

    // --- OPTIONS (par nuit / par personne / forfait) ---
    public static final double OPTION_CLIMATISATION_STANDARD = 20.0; // Gratuit en Deluxe et Suite
    public static final double OPTION_PETIT_DEJEUNER = 25.0; // par personne de plus de 6 ans / nuit
    public static final double OPTION_DEMI_PENSION = 55.0; // par personne de plus de 6 ans / nuit (remplace petit-déj)
    public static final double OPTION_PARKING = 10.0; // par nuit
    public static final double OPTION_LIT_BEBE = 0.0; // Gratuit
    public static final double OPTION_NAVETTE = 60.0; // Forfait unique aller simple
}
