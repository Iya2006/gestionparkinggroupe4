package com.parking.dto;

import java.time.LocalDateTime;

/**
 * DTO pour les données de revenus par heure
 * Utilisé pour les graphiques de revenus horaires
 */
public class HourlyRevenueData {
    private int hour;
    private LocalDateTime dateTime;
    private double revenue;
    private int paymentCount;
    private double averageTicket;

    // Builder pattern
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final HourlyRevenueData data = new HourlyRevenueData();

        public Builder hour(int hour) {
            data.hour = hour;
            return this;
        }

        public Builder dateTime(LocalDateTime dateTime) {
            data.dateTime = dateTime;
            return this;
        }

        public Builder revenue(double revenue) {
            data.revenue = revenue;
            return this;
        }

        public Builder paymentCount(int paymentCount) {
            data.paymentCount = paymentCount;
            return this;
        }

        public Builder averageTicket(double averageTicket) {
            data.averageTicket = averageTicket;
            return this;
        }

        public HourlyRevenueData build() {
            return data;
        }
    }

    // Getters
    public int getHour() {
        return hour;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public double getRevenue() {
        return revenue;
    }

    public int getPaymentCount() {
        return paymentCount;
    }

    public double getAverageTicket() {
        return averageTicket;
    }

    /**
     * Retourne l'heure formatée pour affichage (ex: "14h")
     */
    public String getFormattedHour() {
        return hour + "h";
    }

    /**
     * Retourne l'heure formatée avec plage (ex: "14h-15h")
     */
    public String getHourRange() {
        return hour + "h-" + (hour + 1) + "h";
    }
}
