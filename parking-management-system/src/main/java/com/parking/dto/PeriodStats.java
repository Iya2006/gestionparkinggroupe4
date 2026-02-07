package com.parking.dto;

import lombok.*;

/**
 * DTO pour les statistiques d'une période avec comparaison
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PeriodStats {
    private double totalRevenue;
    private int totalVehicles;
    private double averageDuration; // en minutes
    private double occupationRate; // en pourcentage

    // Comparaison avec période précédente
    private double revenueChange; // % change vs previous period
    private int vehiclesChange; // nombre de véhicules de différence
    private TrendDirection revenueTrend; // UP, DOWN, STABLE
    private TrendDirection vehiclesTrend;

    // Statistiques additionnelles
    private int peakHour; // Heure de pointe (0-23)
    private String mostCommonVehicleType;

    public enum TrendDirection {
        UP, DOWN, STABLE
    }

    /**
     * Calcule la direction de la tendance basée sur le changement
     */
    public static TrendDirection calculateTrend(double changePercent) {
        if (changePercent > 5.0)
            return TrendDirection.UP;
        if (changePercent < -5.0)
            return TrendDirection.DOWN;
        return TrendDirection.STABLE;
    }

    /**
     * Retourne le symbole de tendance pour l'affichage
     */
    public String getTrendSymbol(TrendDirection trend) {
        switch (trend) {
            case UP:
                return "↑";
            case DOWN:
                return "↓";
            default:
                return "→";
        }
    }
}
