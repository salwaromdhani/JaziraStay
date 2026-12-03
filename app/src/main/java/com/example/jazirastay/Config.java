package com.example.jazirastay;

public class Config {
    // URL de l'API Google Apps Script (JaziraStay)
    public static final String URL_API =
            "https://script.google.com/macros/s/AKfycbxM64UetVNT49AhxsuTWw5JKhoAe2p9bIYPnkxMq9RlkESUDIDqIlJOA64xlDpjLBhm/exec";

    // Doit être identique à CLE dans Apps Script
    public static final String CLE = "jazira2026";

    // Réduction pour réservation directe (5%)
    public static final double REDUCTION_DIRECTE = 0.05;

    // Contact Hôtel (WhatsApp & Téléphone)
    public static final String WHATSAPP_NUMBER = "21622000000";
    public static final String TELEPHONE_HOTEL = "+21622000000";

    // Coordonnées et informations de l'hôtel (OpenStreetMap / Google Maps)
    public static final double HOTEL_LAT = 36.3729;
    public static final double HOTEL_LNG = 10.5367;
    public static final String HOTEL_NOM = "Jazira Stay – Hammamet";
    public static final String HOTEL_ADRESSE = "Hammamet, Tunisie";
}
