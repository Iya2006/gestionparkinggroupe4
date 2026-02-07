package com.parking.model;

import lombok.*;

/**
 * Représente une place de parking individuelle
 * Correspond à la table places_parking
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParkingSpot {
    private Integer idPlace;
    private String numeroPlace;       // ex: "A001"
    private Integer idZone;
    private String nomZone;           // Chargé optionnellement
    private String typePlace;         // STANDARD, HANDICAPE, MOTO, VIP
    private String statut;            // LIBRE, OCCUPEE, RESERVEE, HORS_SERVICE

    public boolean isLibre() {
        return "LIBRE".equals(statut);
    }

    public String getStatutAffiche() {
        return switch (statut) {
            case "LIBRE" -> "Libre";
            case "OCCUPEE" -> "Occupée";
            case "RESERVEE" -> "Réservée";
            case "HORS_SERVICE" -> "Hors service";
            default -> statut;
        };
    }
}