package com.parking.model;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Représente un tarif
 * Correspond à la table tarifs
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tariff {
    private Integer idTarif;
    private String nomTarif;              // ex: "Voiture - Tarif horaire"
    private Integer idTypeVehicule;
    private VehicleType typeVehicule;     // Chargé optionnellement
    private String typeTarif;             // HORAIRE, FORFAIT_JOUR, etc.
    private BigDecimal montant;
    private Integer dureeMinutes;         // NULL pour horaire
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private boolean actif;
}