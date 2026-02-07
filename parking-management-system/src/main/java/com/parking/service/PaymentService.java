package com.parking.service;

import com.parking.dao.impl.PaymentDAOImpl;
import com.parking.dao.impl.TariffDAOImpl;
import com.parking.model.ParkingSession;
import com.parking.model.Payment;
import com.parking.util.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.parking.model.Tariff;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Service pour la facturation et génération de ticket
 * Point 5.6 du cahier des charges
 */
public class PaymentService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);
    private final TariffDAOImpl tariffDAO = new TariffDAOImpl();
    private final PaymentDAOImpl paymentDAO = new PaymentDAOImpl();
    private final ActivityLogService logService = new ActivityLogService();

    /**
     * Calcule le montant dû pour une session terminée
     */
    public BigDecimal calculateAmountDue(ParkingSession session) {
        if (session.getDureeMinutes() == null || session.getDureeMinutes() <= 0) {
            return BigDecimal.ZERO;
        }

        int idType = session.getVehicule() != null ? session.getVehicule().getIdType() : 1; // défaut voiture
        int duree = session.getDureeMinutes();

        // Trouver le meilleur tarif
        var tariffOpt = tariffDAO.findBestTariff(idType, duree);
        if (tariffOpt.isEmpty()) {
            logger.warn("Aucun tarif trouvé pour type véhicule {} et durée {}", idType, duree);
            return BigDecimal.ZERO;
        }

        Tariff tariff = tariffOpt.get();

        if ("HORAIRE".equals(tariff.getTypeTarif())) {
            double hours = Math.ceil(duree / 60.0);
            return tariff.getMontant().multiply(BigDecimal.valueOf(hours)).setScale(2, RoundingMode.HALF_UP);
        } else {
            // Forfait
            return tariff.getMontant();
        }
    }

    /**
     * Enregistre le paiement et retourne le paiement
     */
    public Payment processPayment(ParkingSession session, BigDecimal montantPaye, String modePaiement) {
        BigDecimal montantDu = calculateAmountDue(session);
        BigDecimal rendu = montantPaye.subtract(montantDu).max(BigDecimal.ZERO);

        // Générer une référence de transaction unique
        String reference = generateTransactionReference();

        Payment payment = Payment.builder()
                .idStationnement(session.getIdStationnement())
                .montantDu(montantDu)
                .montantPaye(montantPaye)
                .montantRendu(rendu)
                .modePaiement(modePaiement)
                .referenceTransaction(reference)
                .idCaissier(SessionManager.getCurrentUser().getIdUtilisateur())
                .statut("COMPLETE")
                .build();

        boolean success = paymentDAO.recordPayment(payment);
        if (success) {
            logService.log("PAYMENT_COMPLETED", "FACTURATION",
                    "Paiement session " + session.getIdStationnement() + " - Montant: " + montantDu + " "
                            + modePaiement);
            // Notifier l'interface graphique (Mise à jour Recettes)
            com.parking.util.EventBus.publish(com.parking.util.EventBus.EventType.STATS_UPDATED);
        }
        return payment;
    }

    /**
     * Génère une référence de transaction unique
     * Format: PAY-YYYYMMDD-XXXXX
     */
    private String generateTransactionReference() {
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        String datePart = now.format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"));
        String timePart = now.format(java.time.format.DateTimeFormatter.ofPattern("HHmmss"));
        int random = (int) (Math.random() * 10000);
        return String.format("PAY-%s-%s-%04d", datePart, timePart, random);
    }

    /**
     * Génère un reçu de paiement PDF professionnel
     */
    public String generatePaymentReceipt(Payment payment, ParkingSession session) {
        try {
            return com.parking.util.TicketGenerator.generateExitReceipt(session, payment);
        } catch (Exception e) {
            logger.error("Erreur génération reçu PDF", e);
            return null;
        }
    }
}