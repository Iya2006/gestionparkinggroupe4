package com.parking.model;

import lombok.*;

import java.time.LocalDateTime;

/**
 * Représente une session de stationnement (entrée/sortie)
 * Correspond à la table stationnements
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParkingSession {
    private Integer idStationnement;
    private Integer idVehicule;
    private Vehicle vehicule;           // Chargé optionnellement
    private Integer idPlace;
    private ParkingSpot place;          // Chargée optionnellement
    private LocalDateTime heureEntree;
    private LocalDateTime heureSortie;
    private Integer dureeMinutes;       // Calculé
    private Integer idAgentEntree;
    private Integer idAgentSortie;
    private String statut;              // EN_COURS, TERMINE, ANNULE
    private String observations;

    /**
     * Session en cours ?
     */
    public boolean isEnCours() {
        return "EN_COURS".equals(statut);
    }

    /**
     * Durée en heures (pour affichage)
     */
    public double getDureeHeures() {
        if (dureeMinutes == null) return 0;
        return dureeMinutes / 60.0;
    }
}