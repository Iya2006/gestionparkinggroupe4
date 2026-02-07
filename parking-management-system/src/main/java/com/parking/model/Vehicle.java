package com.parking.model;

import lombok.*;

import java.time.LocalDateTime;

/**
 * Représente un véhicule enregistré dans le système
 * Correspond à la table vehicules
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vehicle {
    private Integer idVehicule;
    private String immatriculation;     // UNIQUE
    private Integer idType;
    private VehicleType type;           // Chargé optionnellement
    private String marque;
    private String modele;
    private String couleur;
    private String proprietaireNom;
    private String proprietaireTelephone;
    private LocalDateTime dateEnregistrement;

    /**
     * Retourne le type de véhicule affiché
     */
    public String getTypeAffiche() {
        return type != null ? type.getNomTypeAffiche() : "Inconnu";
    }

    /**
     * Retourne une représentation complète pour affichage
     */
    public String getInfoComplete() {
        return String.format("%s (%s %s %s)", immatriculation, marque, modele, couleur);
    }
}