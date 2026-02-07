package com.parking.dto;

/**
 * DTO pour la comparaison hebdomadaire
 * Compare la semaine actuelle avec la semaine précédente
 */
public class WeeklyComparison {
    private double currentWeekRevenue;
    private double previousWeekRevenue;
    private int currentWeekVehicles;
    private int previousWeekVehicles;
    private double revenueChangePercent;
    private int vehiclesChange;
    private TrendDirection revenueTrend;
    private TrendDirection vehiclesTrend;

    public enum TrendDirection {
        UP, DOWN, STABLE
    }

    // Builder pattern
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final WeeklyComparison comparison = new WeeklyComparison();

        public Builder currentWeekRevenue(double revenue) {
            comparison.currentWeekRevenue = revenue;
            return this;
        }

        public Builder previousWeekRevenue(double revenue) {
            comparison.previousWeekRevenue = revenue;
            return this;
        }

        public Builder currentWeekVehicles(int vehicles) {
            comparison.currentWeekVehicles = vehicles;
            return this;
        }

        public Builder previousWeekVehicles(int vehicles) {
            comparison.previousWeekVehicles = vehicles;
            return this;
        }

        public WeeklyComparison build() {
            // Calculer les changements
            if (comparison.previousWeekRevenue > 0) {
                comparison.revenueChangePercent = ((comparison.currentWeekRevenue - comparison.previousWeekRevenue) /
                        comparison.previousWeekRevenue) * 100;
            } else {
                comparison.revenueChangePercent = 0;
            }

            comparison.vehiclesChange = comparison.currentWeekVehicles - comparison.previousWeekVehicles;

            // Déterminer les tendances
            comparison.revenueTrend = calculateTrend(comparison.revenueChangePercent);
            comparison.vehiclesTrend = calculateTrend(comparison.vehiclesChange);

            return comparison;
        }

        private TrendDirection calculateTrend(double value) {
            if (value > 5)
                return TrendDirection.UP;
            if (value < -5)
                return TrendDirection.DOWN;
            return TrendDirection.STABLE;
        }
    }

    // Getters
    public double getCurrentWeekRevenue() {
        return currentWeekRevenue;
    }

    public double getPreviousWeekRevenue() {
        return previousWeekRevenue;
    }

    public int getCurrentWeekVehicles() {
        return currentWeekVehicles;
    }

    public int getPreviousWeekVehicles() {
        return previousWeekVehicles;
    }

    public double getRevenueChangePercent() {
        return revenueChangePercent;
    }

    public int getVehiclesChange() {
        return vehiclesChange;
    }

    public TrendDirection getRevenueTrend() {
        return revenueTrend;
    }

    public TrendDirection getVehiclesTrend() {
        return vehiclesTrend;
    }

    /**
     * Retourne le symbole de tendance pour les revenus
     */
    public String getRevenueTrendSymbol() {
        switch (revenueTrend) {
            case UP:
                return "↑";
            case DOWN:
                return "↓";
            default:
                return "→";
        }
    }

    /**
     * Retourne le symbole de tendance pour les véhicules
     */
    public String getVehiclesTrendSymbol() {
        switch (vehiclesTrend) {
            case UP:
                return "↑";
            case DOWN:
                return "↓";
            default:
                return "→";
        }
    }
}
