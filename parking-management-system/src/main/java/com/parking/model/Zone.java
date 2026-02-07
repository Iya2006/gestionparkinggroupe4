package com.parking.model;

import lombok.*;

/**
 * Représente une zone de parking (Zone A, B, C)
 * Correspond à la table zones_parking
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Zone {
    private Integer idZone;
    private String nomZone;           // "Zone A"
    private String description;
    private Integer capaciteTotale;
    private String statut;            // ACTIVE, INACTIVE, MAINTENANCE
    private Integer placesLibres;     // Calculé (pas dans BD, on le calcule)
    private Integer placesOccupees;   // Calculé

    /**
     * Calcul le taux d'occupation en %
     */
    public double getTauxOccupation() {
        if (capaciteTotale == null || capaciteTotale == 0) return 0;
        return (double) placesOccupees / capaciteTotale * 100;
    }

    /**
     * Nom affiché
     */
    public String getNomAffiche() {
        return nomZone + " (" + placesLibres + "/" + capaciteTotale + " libres)";
    }
}