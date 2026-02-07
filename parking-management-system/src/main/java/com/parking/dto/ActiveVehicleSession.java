package com.parking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * DTO pour afficher les véhicules actuellement garés
 * avec calcul en temps réel du montant dû
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActiveVehicleSession {
    private Integer idStationnement;
    private String immatriculation;
    private String typeVehicule;
    private String numeroPlace;
    private String nomZone;
    private LocalDateTime heureEntree;
    private Integer dureeMinutes; // Durée écoulée depuis l'entrée
    private Double montantActuel; // Montant dû en temps réel
    private Double tarifHoraire; // Tarif par heure pour ce type

    /**
     * Calcule la durée écoulée depuis l'entrée jusqu'à maintenant
     */
    public long getDureeEcouleeMinutes() {
        if (heureEntree == null)
            return 0;
        return ChronoUnit.MINUTES.between(heureEntree, LocalDateTime.now());
    }

    /**
     * Formate la durée pour affichage (ex: "2h 15min")
     */
    public String getDureeFormatee() {
        long totalMinutes = getDureeEcouleeMinutes();
        long hours = totalMinutes / 60;
        long minutes = totalMinutes % 60;

        if (hours > 0) {
            return String.format("%dh %02dmin", hours, minutes);
        } else {
            return String.format("%d min", minutes);
        }
    }

    /**
     * Formate le montant actuel (ex: "2,500 GNF")
     */
    public String getMontantFormate() {
        if (montantActuel == null)
            return "0 GNF";
        return String.format("%,.0f GNF", montantActuel);
    }
}
