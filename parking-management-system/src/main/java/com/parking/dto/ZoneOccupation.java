package com.parking.dto;

import lombok.*;

/**
 * DTO pour l'occupation d'une zone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ZoneOccupation {
    private String zoneName;
    private int totalSpots;
    private int occupiedSpots;
    private int freeSpots;

    /**
     * Calcule le taux d'occupation en pourcentage
     */
    public double getOccupationRate() {
        return totalSpots == 0 ? 0 : (double) occupiedSpots / totalSpots * 100;
    }
}
