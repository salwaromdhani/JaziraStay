package com.example.jazirastay;

import android.os.Bundle;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

// Activité de navigation cartographique en plein écran avec osmdroid
public class CarteActivity extends AppCompatActivity {

    private MapView mapViewFull;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Configuration osmdroid
        Configuration.getInstance().load(getApplicationContext(), getSharedPreferences("osmdroid", MODE_PRIVATE));
        Configuration.getInstance().setUserAgentValue(getPackageName());

        setContentView(R.layout.activity_carte);

        // Bouton de retour
        ImageButton btnRetour = findViewById(R.id.btnRetourCarte);
        if (btnRetour != null) {
            btnRetour.setOnClickListener(v -> finish());
        }

        // Configuration de la carte MapView en plein écran
        mapViewFull = findViewById(R.id.mapViewFull);
        if (mapViewFull != null) {
            mapViewFull.setTileSource(org.osmdroid.tileprovider.tilesource.TileSourceFactory.MAPNIK);
            mapViewFull.setMultiTouchControls(true);

            IMapController mapController = mapViewFull.getController();
            mapController.setZoom(16.0);
            GeoPoint hotelPoint = new GeoPoint(Config.HOTEL_LAT, Config.HOTEL_LNG);
            mapController.setCenter(hotelPoint);

            Marker marker = new Marker(mapViewFull);
            marker.setPosition(hotelPoint);
            marker.setTitle(Config.HOTEL_NOM);
            marker.setSnippet(Config.HOTEL_ADRESSE);
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            mapViewFull.getOverlays().add(marker);
            mapViewFull.invalidate();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mapViewFull != null) {
            mapViewFull.onResume();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mapViewFull != null) {
            mapViewFull.onPause();
        }
    }
}
