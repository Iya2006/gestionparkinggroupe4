package com.parking.model;

import lombok.*;

/**
 * Représente un type de véhicule (VOITURE, MOTO, CAMION, etc.)
 * Correspond à la table types_vehicules
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleType {
    private Integer idType;
    private String nomType;        // VOITURE, MOTO, CAMION, VAN, BUS
    private String description;
    private java.time.LocalDateTime dateCreation;

    /**
     * Retourne le nom du type formaté pour affichage
     */
    public String getNomTypeAffiche() {
        if (nomType == null) return "";
        return nomType.charAt(0) + nomType.substring(1).toLowerCase();
    }
}