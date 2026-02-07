package com.parking.model;

import lombok.*;

import java.time.LocalDateTime;

/**
 * Entité représentant un utilisateur du système
 * Correspond à la table 'utilisateurs'
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "motDePasse") // Sécurité : ne jamais logger le mot de passe
public class User {
    private Integer idUtilisateur;
    private String identifiant;
    private String motDePasse; // Toujours hashé (BCrypt)
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private String nomRole; // Stocke le nom du rôle (ex: "ADMINISTRATEUR")
    private String statut; // ACTIF, INACTIF, SUSPENDU
    private String photoPath; // Chemin vers la photo de profil
    private LocalDateTime dateCreation;
    private LocalDateTime derniereConnexion;
    private Integer createdBy;

    // ===================== MÉTHODES UTILITAIRES BASÉES SUR TON ROLE.JAVA
    // =====================

    /**
     * Retourne un objet Role complet basé sur le nomRole stocké
     */
    public Role getRole() {
        if (nomRole == null)
            return null;
        try {
            Role.RoleType roleType = Role.RoleType.fromString(nomRole);
            return new Role(roleType);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Vérifie si l'utilisateur est administrateur
     */
    public boolean isAdmin() {
        return getRole() != null && getRole().isAdmin();
    }

    /**
     * Vérifie si l'utilisateur est caissier
     */
    public boolean isCaissier() {
        return getRole() != null && getRole().isCaissier();
    }

    /**
     * Vérifie si l'utilisateur est gestionnaire
     */
    public boolean isGestionnaire() {
        return getRole() != null && getRole().isGestionnaire();
    }

    /**
     * Vérifie si l'utilisateur peut gérer les entrées/sorties (admin ou caissier)
     */
    public boolean canManageParking() {
        return getRole() != null && getRole().canManageParking();
    }

    /**
     * Vérifie si l'utilisateur peut consulter les rapports (admin ou gestionnaire)
     */
    public boolean canViewReports() {
        return getRole() != null && getRole().canViewReports();
    }

    /**
     * Retourne le nom du rôle formaté pour affichage (ex: "Administrateur")
     */
    public String getNomRoleAffiche() {
        Role role = getRole();
        return role != null ? role.toDisplayString() : "Inconnu";
    }

    /**
     * Retourne la description du rôle
     */
    public String getDescriptionRole() {
        Role role = getRole();
        return role != null ? role.getDescription() : "";
    }
}