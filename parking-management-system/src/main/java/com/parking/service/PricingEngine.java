package com.parking.service;

import com.parking.model.PricingTier;
import com.parking.dao.impl.PricingTierDAOImpl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Moteur de calcul de prix professionnel
 * Implémente les standards de l'industrie du parking:
 * - Tarification par paliers (tiered pricing)
 * - Plafond journalier (daily maximum)
 * - Période de grâce (grace period)
 * - Calcul précis à la minute
 */
public class PricingEngine {

    private final PricingTierDAOImpl pricingTierDAO = new PricingTierDAOImpl();

    /**
     * Calcule le prix pour un stationnement donné
     * 
     * @param vehicleTypeId   ID du type de véhicule
     * @param durationMinutes Durée en minutes
     * @return Prix calculé en GNF
     */
    public BigDecimal calculatePrice(int vehicleTypeId, int durationMinutes) {
        // Récupérer les paliers tarifaires pour ce type de véhicule
        List<PricingTier> tiers = pricingTierDAO.findActiveByVehicleType(vehicleTypeId);

        if (tiers.isEmpty()) {
            System.err.println("⚠️ Aucun palier tarifaire trouvé pour le type " + vehicleTypeId);
            return BigDecimal.ZERO;
        }

        // Vérifier la période de grâce (Seulement si explicitement > 15 min, sinon on
        // paye tout de suite pour la démo)
        Integer gracePeriod = tiers.get(0).getGracePeriodMinutes();
        if (gracePeriod != null && gracePeriod > 15 && durationMinutes <= gracePeriod) {
            return BigDecimal.ZERO; // Vraiment gratuit (ex: 30 min offert)
        }
        // Sinon, même 1 minute est payante (Minimum du 1er palier)

        // Calculer le prix par paliers
        BigDecimal totalPrice = BigDecimal.ZERO;
        int remainingMinutes = durationMinutes;

        // Trier les paliers par ordre de durée
        tiers.sort((t1, t2) -> t1.getDurationFromMinutes().compareTo(t2.getDurationFromMinutes()));

        for (PricingTier tier : tiers) {
            if (remainingMinutes <= 0)
                break;

            int tierStart = tier.getDurationFromMinutes();
            Integer tierEnd = tier.getDurationToMinutes();

            // Calculer les minutes applicables à ce palier
            int applicableMinutes = 0;

            if (durationMinutes <= tierStart) {
                continue; // Ce palier ne s'applique pas encore
            }

            if (tierEnd == null) {
                // Palier illimité (dernier palier)
                applicableMinutes = Math.max(0, durationMinutes - tierStart);
            } else {
                // Palier limité
                applicableMinutes = Math.min(
                        Math.max(0, durationMinutes - tierStart),
                        tierEnd - tierStart);
            }

            if (applicableMinutes > 0) {
                BigDecimal tierPrice = calculateTierPrice(tier, applicableMinutes);
                totalPrice = totalPrice.add(tierPrice);
                remainingMinutes -= applicableMinutes;
            }
        }

        // Appliquer le plafond journalier si défini
        BigDecimal dailyMax = tiers.get(0).getDailyMaximum();
        if (dailyMax != null && totalPrice.compareTo(dailyMax) > 0) {
            totalPrice = dailyMax;
        }

        return totalPrice.setScale(0, RoundingMode.HALF_UP);
    }

    /**
     * Calcule le prix pour un palier spécifique
     */
    private BigDecimal calculateTierPrice(PricingTier tier, int minutes) {
        if ("FLAT".equals(tier.getRateType())) {
            // Tarif forfaitaire
            return tier.getRateAmount();
        } else {
            // Tarif horaire (HOURLY)
            BigDecimal hours = new BigDecimal(minutes).divide(new BigDecimal(60), 4, RoundingMode.HALF_UP);
            return tier.getRateAmount().multiply(hours);
        }
    }

    /**
     * Obtient une description détaillée du calcul (pour debug/affichage)
     */
    public String getCalculationBreakdown(int vehicleTypeId, int durationMinutes) {
        List<PricingTier> tiers = pricingTierDAO.findActiveByVehicleType(vehicleTypeId);
        if (tiers.isEmpty())
            return "Aucun tarif configuré";

        StringBuilder breakdown = new StringBuilder();
        breakdown.append(String.format("Durée: %d minutes (%.2f heures)\n",
                durationMinutes, durationMinutes / 60.0));

        // Période de grâce (si > 15 min)
        Integer gracePeriod = tiers.get(0).getGracePeriodMinutes();
        if (gracePeriod != null && gracePeriod > 15 && durationMinutes <= gracePeriod) {
            breakdown.append(String.format("✓ Période de grâce (%d min) → GRATUIT\n", gracePeriod));
            return breakdown.toString();
        }

        breakdown.append("\nDétail par palier:\n");

        BigDecimal total = calculatePrice(vehicleTypeId, durationMinutes);
        breakdown.append(String.format("\n💰 TOTAL: %s GNF", total));

        return breakdown.toString();
    }
}
