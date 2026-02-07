package com.parking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * DTO pour les statistiques globales des tarifs
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TariffStatistics {
    private int totalTariffs;
    private int activeTariffs;
    private int inactiveTariffs;
    private double averageHourlyRate;
    private double totalEstimatedDailyRevenue;
    private Map<String, Integer> tariffsByType;
    private Map<String, Double> revenueByType;
    private Map<String, Integer> usageCountByTariff;

    public double getActivePercentage() {
        if (totalTariffs == 0)
            return 0;
        return (activeTariffs * 100.0) / totalTariffs;
    }
}
