package com.parking.model;

import lombok.*;

import java.time.LocalDateTime;

/**
 * Représente une entrée dans le journal d'activités
 * Correspond à la table 'journal_activites'
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActivityLog {
    private Long idLog; // Correspond à la colonne id_journal (BIGINT)
    private Integer idUtilisateur; // Peut être null pour actions anonymes
    private String userIdentifiant; // Pour affichage (transient)
    private String action; // ex: "LOGIN_SUCCESS", "VEHICLE_ENTRY"
    private String module; // ex: "AUTH", "PARKING", "PAYMENT"
    private String description; // Détails optionnels
    private String ipAddress;
    private LocalDateTime dateAction;

    public ActivityLog(Integer idUtilisateur, String action, String module, String description, String ipAddress) {
        this.idUtilisateur = idUtilisateur;
        this.action = action;
        this.module = module;
        this.description = description;
        this.ipAddress = ipAddress;
        this.dateAction = LocalDateTime.now();
    }
}