package com.parking.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entité représentant un rôle utilisateur
 * Correspond à la table 'roles' dans la base de données
 * 
 * @author Groupe 4
 * @version 1.0.0
 */
public class Role {
    
    // ==================== ÉNUMÉRATION ====================
    
    /**
     * Types de rôles disponibles dans le système
     */
    public enum RoleType {
        ADMINISTRATEUR("Accès complet au système"),
        CAISSIER("Gestion des entrées, sorties et paiements"),
        GESTIONNAIRE("Consultation des rapports et statistiques");
        
        private final String description;
        
        RoleType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
        
        /**
         * Convertit une chaîne en RoleType
         * @param value Nom du rôle
         * @return RoleType correspondant
         * @throws IllegalArgumentException si le rôle n'existe pas
         */
        public static RoleType fromString(String value) {
            if (value == null || value.trim().isEmpty()) {
                throw new IllegalArgumentException("Le nom du rôle ne peut pas être vide");
            }
            try {
                return RoleType.valueOf(value.toUpperCase().trim());
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Rôle invalide: " + value);
            }
        }
    }
    
    // ==================== ATTRIBUTS ====================
    
    private Integer idRole;
    private String nomRole;
    private String description;
    private LocalDateTime dateCreation;
    
    // ==================== CONSTRUCTEURS ====================
    
    /**
     * Constructeur par défaut
     */
    public Role() {
        this.dateCreation = LocalDateTime.now();
    }
    
    /**
     * Constructeur avec nom du rôle
     * @param nomRole Nom du rôle
     */
    public Role(String nomRole) {
        this();
        this.nomRole = nomRole;
    }
    
    /**
     * Constructeur avec RoleType
     * @param roleType Type de rôle (énumération)
     */
    public Role(RoleType roleType) {
        this();
        this.nomRole = roleType.name();
        this.description = roleType.getDescription();
    }
    
    /**
     * Constructeur complet
     * @param idRole Identifiant du rôle
     * @param nomRole Nom du rôle
     * @param description Description du rôle
     * @param dateCreation Date de création
     */
    public Role(Integer idRole, String nomRole, String description, LocalDateTime dateCreation) {
        this.idRole = idRole;
        this.nomRole = nomRole;
        this.description = description;
        this.dateCreation = dateCreation;
    }
    
    // ==================== GETTERS & SETTERS ====================
    
    public Integer getIdRole() {
        return idRole;
    }
    
    public void setIdRole(Integer idRole) {
        this.idRole = idRole;
    }
    
    public String getNomRole() {
        return nomRole;
    }
    
    public void setNomRole(String nomRole) {
        this.nomRole = nomRole;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public LocalDateTime getDateCreation() {
        return dateCreation;
    }
    
    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }
    
    // ==================== MÉTHODES UTILITAIRES ====================
    
    /**
     * Retourne le type de rôle sous forme d'énumération
     * @return RoleType correspondant
     */
    public RoleType getRoleType() {
        if (nomRole == null) {
            return null;
        }
        try {
            return RoleType.valueOf(nomRole.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
    
    /**
     * Vérifie si ce rôle est administrateur
     * @return true si administrateur
     */
    public boolean isAdmin() {
        return RoleType.ADMINISTRATEUR.name().equals(nomRole);
    }
    
    /**
     * Vérifie si ce rôle est caissier
     * @return true si caissier
     */
    public boolean isCaissier() {
        return RoleType.CAISSIER.name().equals(nomRole);
    }
    
    /**
     * Vérifie si ce rôle est gestionnaire
     * @return true si gestionnaire
     */
    public boolean isGestionnaire() {
        return RoleType.GESTIONNAIRE.name().equals(nomRole);
    }
    
    /**
     * Vérifie si ce rôle a accès aux fonctions d'administration
     * @return true si accès admin
     */
    public boolean hasAdminAccess() {
        return isAdmin();
    }
    
    /**
     * Vérifie si ce rôle peut gérer les entrées/sorties
     * @return true si peut gérer
     */
    public boolean canManageParking() {
        return isAdmin() || isCaissier();
    }
    
    /**
     * Vérifie si ce rôle peut voir les rapports
     * @return true si peut voir les rapports
     */
    public boolean canViewReports() {
        return isAdmin() || isGestionnaire();
    }
    
    // ==================== EQUALS, HASHCODE, TOSTRING ====================
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Role role = (Role) o;
        return Objects.equals(idRole, role.idRole) && 
               Objects.equals(nomRole, role.nomRole);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(idRole, nomRole);
    }
    
    @Override
    public String toString() {
        return "Role{" +
                "idRole=" + idRole +
                ", nomRole='" + nomRole + '\'' +
                ", description='" + description + '\'' +
                ", dateCreation=" + dateCreation +
                '}';
    }
    
    /**
     * Retourne une représentation simple pour affichage
     * @return Nom du rôle formaté
     */
    public String toDisplayString() {
        if (nomRole == null) return "";
        // Convertit "ADMINISTRATEUR" en "Administrateur"
        return nomRole.charAt(0) + nomRole.substring(1).toLowerCase();
    }
}