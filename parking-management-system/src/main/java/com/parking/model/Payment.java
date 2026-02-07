package com.parking.model;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Représente un paiement
 * Correspond à la table paiements
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {
    private Integer idPaiement;
    private Integer idStationnement;
    private ParkingSession session;       // Chargée optionnellement
    private BigDecimal montantDu;
    private BigDecimal montantPaye;
    private BigDecimal montantRendu;
    private String modePaiement;          // ESPECES, CARTE_BANCAIRE, etc.
    private Integer idTarifApplique;
    private Tariff tarif;                 // Chargé optionnellement
    private String referenceTransaction;
    private LocalDateTime datePaiement;
    private Integer idCaissier;
    private String statut;                // COMPLETE, PARTIEL, etc.
}