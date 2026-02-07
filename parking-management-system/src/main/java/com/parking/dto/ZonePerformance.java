package com.parking.dto;

/**
 * DTO pour la performance des zones
 * Utilisé pour analyser et comparer les zones de parking
 */
public class ZonePerformance {
    private int zoneId;
    private String zoneName;
    private int totalCapacity;
    private int occupiedSpots;
    private int freeSpots;
    private double occupationRate;
    private double dailyRevenue;
    private int dailyVehicles;
    private double performanceScore;
    private int rank; // Classement par performance

    // Builder pattern
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final ZonePerformance performance = new ZonePerformance();

        public Builder zoneId(int zoneId) {
            performance.zoneId = zoneId;
            return this;
        }

        public Builder zoneName(String zoneName) {
            performance.zoneName = zoneName;
            return this;
        }

        public Builder totalCapacity(int totalCapacity) {
            performance.totalCapacity = totalCapacity;
            return this;
        }

        public Builder occupiedSpots(int occupiedSpots) {
            performance.occupiedSpots = occupiedSpots;
            return this;
        }

        public Builder freeSpots(int freeSpots) {
            performance.freeSpots = freeSpots;
            return this;
        }

        public Builder occupationRate(double occupationRate) {
            performance.occupationRate = occupationRate;
            return this;
        }

        public Builder dailyRevenue(double dailyRevenue) {
            performance.dailyRevenue = dailyRevenue;
            return this;
        }

        public Builder dailyVehicles(int dailyVehicles) {
            performance.dailyVehicles = dailyVehicles;
            return this;
        }

        public Builder performanceScore(double performanceScore) {
            performance.performanceScore = performanceScore;
            return this;
        }

        public Builder rank(int rank) {
            performance.rank = rank;
            return this;
        }

        public ZonePerformance build() {
            return performance;
        }
    }

    // Getters
    public int getZoneId() {
        return zoneId;
    }

    public String getZoneName() {
        return zoneName;
    }

    public int getTotalCapacity() {
        return totalCapacity;
    }

    public int getOccupiedSpots() {
        return occupiedSpots;
    }

    public int getFreeSpots() {
        return freeSpots;
    }

    public double getOccupationRate() {
        return occupationRate;
    }

    public double getDailyRevenue() {
        return dailyRevenue;
    }

    public int getDailyVehicles() {
        return dailyVehicles;
    }

    public double getPerformanceScore() {
        return performanceScore;
    }

    public int getRank() {
        return rank;
    }

    /**
     * Retourne le niveau de performance (HIGH, MEDIUM, LOW)
     */
    public PerformanceLevel getPerformanceLevel() {
        if (performanceScore >= 1000)
            return PerformanceLevel.HIGH;
        if (performanceScore >= 500)
            return PerformanceLevel.MEDIUM;
        return PerformanceLevel.LOW;
    }

    /**
     * Retourne la couleur associée au niveau de performance
     */
    public String getPerformanceColor() {
        switch (getPerformanceLevel()) {
            case HIGH:
                return "#10b981"; // Vert
            case MEDIUM:
                return "#f59e0b"; // Orange
            default:
                return "#ef4444"; // Rouge
        }
    }

    /**
     * Retourne le badge de performance
     */
    public String getPerformanceBadge() {
        switch (getPerformanceLevel()) {
            case HIGH:
                return "🏆 Excellente";
            case MEDIUM:
                return "⭐ Bonne";
            default:
                return "📊 À améliorer";
        }
    }

    public enum PerformanceLevel {
        HIGH, MEDIUM, LOW
    }
}
