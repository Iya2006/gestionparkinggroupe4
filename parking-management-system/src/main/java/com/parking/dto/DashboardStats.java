package com.parking.dto;

import lombok.*;
import java.util.Map;
import java.util.HashMap;

/**
 * DTO pour les statistiques du dashboard (v_dashboard_stats)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardStats {
    private long placesLibres;
    private long placesOccupees;
    private long vehiculesActuels;
    private double recettesJour;
    private long entreesJour;

    // Nouvelles statistiques avancées
    private double averageDuration; // Durée moyenne en minutes
    private int peakHour; // Heure de pointe (0-23)
    @Builder.Default
    private Map<String, Integer> vehiclesByType = new HashMap<>(); // Distribution par type

    public double getTauxOccupation() {
        long total = placesLibres + placesOccupees;
        return total == 0 ? 0 : (double) placesOccupees / total * 100;
    }
}