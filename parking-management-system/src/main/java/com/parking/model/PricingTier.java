package com.parking.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Modèle professionnel de palier tarifaire (Pricing Tier)
 * Basé sur les standards de l'industrie du parking
 * 
 * Exemple: 0-60min = 5000 GNF, 61-180min = 3000 GNF/h, 181min+ = 2000 GNF/h
 */
public class PricingTier {
    private Integer idTier;
    private Integer idVehicleType;
    private String tierName;

    // Durée en minutes
    private Integer durationFromMinutes; // Début du palier (ex: 0, 61, 181)
    private Integer durationToMinutes; // Fin du palier (ex: 60, 180, null pour illimité)

    // Prix
    private BigDecimal rateAmount; // Montant du tarif
    private String rateType; // "FLAT" (forfait) ou "HOURLY" (par heure)

    // Plafond journalier
    private BigDecimal dailyMaximum; // Prix maximum par jour (null si pas de plafond)

    // Période de grâce
    private Integer gracePeriodMinutes; // Minutes gratuites (ex: 15)

    // Métadonnées
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer priority; // Ordre d'application des règles

    // Relation
    private VehicleType vehicleType;

    // Constructeurs
    public PricingTier() {
        this.active = true;
        this.createdAt = LocalDateTime.now();
        this.priority = 0;
    }

    // Builder pattern
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final PricingTier tier = new PricingTier();

        public Builder idTier(Integer id) {
            tier.idTier = id;
            return this;
        }

        public Builder idVehicleType(Integer id) {
            tier.idVehicleType = id;
            return this;
        }

        public Builder tierName(String name) {
            tier.tierName = name;
            return this;
        }

        public Builder durationRange(Integer from, Integer to) {
            tier.durationFromMinutes = from;
            tier.durationToMinutes = to;
            return this;
        }

        public Builder rate(BigDecimal amount, String type) {
            tier.rateAmount = amount;
            tier.rateType = type;
            return this;
        }

        public Builder dailyMaximum(BigDecimal max) {
            tier.dailyMaximum = max;
            return this;
        }

        public Builder gracePeriod(Integer minutes) {
            tier.gracePeriodMinutes = minutes;
            return this;
        }

        public Builder priority(Integer priority) {
            tier.priority = priority;
            return this;
        }

        public Builder active(Boolean active) {
            tier.active = active;
            return this;
        }

        public PricingTier build() {
            return tier;
        }
    }

    // Getters et Setters
    public Integer getIdTier() {
        return idTier;
    }

    public void setIdTier(Integer idTier) {
        this.idTier = idTier;
    }

    public Integer getIdVehicleType() {
        return idVehicleType;
    }

    public void setIdVehicleType(Integer idVehicleType) {
        this.idVehicleType = idVehicleType;
    }

    public String getTierName() {
        return tierName;
    }

    public void setTierName(String tierName) {
        this.tierName = tierName;
    }

    public Integer getDurationFromMinutes() {
        return durationFromMinutes;
    }

    public void setDurationFromMinutes(Integer durationFromMinutes) {
        this.durationFromMinutes = durationFromMinutes;
    }

    public Integer getDurationToMinutes() {
        return durationToMinutes;
    }

    public void setDurationToMinutes(Integer durationToMinutes) {
        this.durationToMinutes = durationToMinutes;
    }

    public BigDecimal getRateAmount() {
        return rateAmount;
    }

    public void setRateAmount(BigDecimal rateAmount) {
        this.rateAmount = rateAmount;
    }

    public String getRateType() {
        return rateType;
    }

    public void setRateType(String rateType) {
        this.rateType = rateType;
    }

    public BigDecimal getDailyMaximum() {
        return dailyMaximum;
    }

    public void setDailyMaximum(BigDecimal dailyMaximum) {
        this.dailyMaximum = dailyMaximum;
    }

    public Integer getGracePeriodMinutes() {
        return gracePeriodMinutes;
    }

    public void setGracePeriodMinutes(Integer gracePeriodMinutes) {
        this.gracePeriodMinutes = gracePeriodMinutes;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(VehicleType vehicleType) {
        this.vehicleType = vehicleType;
    }

    @Override
    public String toString() {
        return String.format("PricingTier[%s: %d-%dmin = %s GNF (%s)]",
                tierName,
                durationFromMinutes,
                durationToMinutes != null ? durationToMinutes : 999999,
                rateAmount,
                rateType);
    }
}
