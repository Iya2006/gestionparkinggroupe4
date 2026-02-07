package com.parking.dto;

import lombok.*;
import java.time.LocalDate;

/**
 * Point de données pour les graphiques de revenus
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RevenueDataPoint {
    private LocalDate date;
    private double revenue;
    private int vehicleCount;

    /**
     * Retourne le label formaté pour l'affichage dans les graphiques
     */
    public String getFormattedDate() {
        return date.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM"));
    }

    /**
     * Retourne le label formaté pour les mois
     */
    public String getFormattedMonth() {
        return date.format(java.time.format.DateTimeFormatter.ofPattern("MMM yyyy"));
    }
}
