package com.example.jazirastay;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatButton;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONObject;

import java.util.List;

// Adaptateur RecyclerView pour afficher dynamiquement les réservations de l'utilisateur
public class ReservationAdapter extends RecyclerView.Adapter<ReservationAdapter.ReservationViewHolder> {

    private final List<JSONObject> reservations;
    private final OnReservationActionListener listener;

    public interface OnReservationActionListener {
        void onQrCodeClick(JSONObject reservation);
        void onAnnulerClick(JSONObject reservation);
        void onAvisClick(JSONObject reservation);
        void onModifierClick(JSONObject reservation);
    }

    public ReservationAdapter(List<JSONObject> reservations, OnReservationActionListener listener) {
        this.reservations = reservations;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ReservationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_reservation, parent, false);
        return new ReservationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReservationViewHolder holder, int position) {
        JSONObject r = reservations.get(position);
        if (r == null) return;

        String code = r.optString("code", r.optString("res_id", "JZ-12345"));
        String statut = r.optString("statut", "Confirmée");
        String chambre = r.optString("chambre", "Chambre Standard");
        String arrivee = r.optString("arrivee", r.optString("date_arrivee", ""));
        String depart = r.optString("depart", r.optString("date_depart", ""));
        double total = r.optDouble("total", r.optDouble("montant", 0.0));

        holder.txtResCode.setText("Réservation : " + code);
        holder.txtResStatus.setText(statut);
        holder.txtResChambre.setText(chambre);
        holder.txtResDates.setText(arrivee + " au " + depart);
        holder.txtResTotal.setText(String.format("Total : %.0f TND", total));

        // Coloration du statut
        if ("Confirmée".equalsIgnoreCase(statut)) {
            holder.txtResStatus.setTextColor(0xFF2A9D8F); // Vert
        } else if ("En attente".equalsIgnoreCase(statut)) {
            holder.txtResStatus.setTextColor(0xFFE9C46A); // Jaune / Or
        } else if ("Terminée".equalsIgnoreCase(statut)) {
            holder.txtResStatus.setTextColor(0xFF457B9D); // Bleu
        } else {
            holder.txtResStatus.setTextColor(0xFFE76F51); // Rouge / Gris
        }

        // Gestion des boutons selon le statut demandé :
        // Confirmée -> QR Code + Annuler (+ Modifier)
        // En attente -> Annuler (+ Modifier)
        // Terminée -> Laisser un avis vérifié
        // Annulée / Arrivé -> aucun bouton
        holder.btnResQr.setVisibility(View.GONE);
        holder.btnResAvis.setVisibility(View.GONE);
        holder.btnResModifier.setVisibility(View.GONE);
        holder.btnResAnnuler.setVisibility(View.GONE);

        if ("Confirmée".equalsIgnoreCase(statut)) {
            holder.btnResQr.setVisibility(View.VISIBLE);
            holder.btnResAnnuler.setVisibility(View.VISIBLE);
            holder.btnResModifier.setVisibility(View.VISIBLE);
        } else if ("En attente".equalsIgnoreCase(statut)) {
            holder.btnResAnnuler.setVisibility(View.VISIBLE);
            holder.btnResModifier.setVisibility(View.VISIBLE);
        } else if ("Terminée".equalsIgnoreCase(statut)) {
            holder.btnResAvis.setVisibility(View.VISIBLE);
        }

        holder.btnResQr.setOnClickListener(v -> {
            if (listener != null) listener.onQrCodeClick(r);
        });

        holder.btnResAnnuler.setOnClickListener(v -> {
            if (listener != null) listener.onAnnulerClick(r);
        });

        holder.btnResAvis.setOnClickListener(v -> {
            if (listener != null) listener.onAvisClick(r);
        });

        holder.btnResModifier.setOnClickListener(v -> {
            if (listener != null) listener.onModifierClick(r);
        });
    }

    @Override
    public int getItemCount() {
        return reservations.size();
    }

    static class ReservationViewHolder extends RecyclerView.ViewHolder {
        TextView txtResCode, txtResStatus, txtResChambre, txtResDates, txtResTotal;
        AppCompatButton btnResQr, btnResAvis, btnResModifier, btnResAnnuler;

        public ReservationViewHolder(@NonNull View itemView) {
            super(itemView);
            txtResCode = itemView.findViewById(R.id.txtResCode);
            txtResStatus = itemView.findViewById(R.id.txtResStatus);
            txtResChambre = itemView.findViewById(R.id.txtResChambre);
            txtResDates = itemView.findViewById(R.id.txtResDates);
            txtResTotal = itemView.findViewById(R.id.txtResTotal);
            btnResQr = itemView.findViewById(R.id.btnResQr);
            btnResAvis = itemView.findViewById(R.id.btnResAvis);
            btnResModifier = itemView.findViewById(R.id.btnResModifier);
            btnResAnnuler = itemView.findViewById(R.id.btnResAnnuler);
        }
    }
}
