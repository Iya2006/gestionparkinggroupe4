package com.parking.util;

import com.parking.model.User;

/**
 * Gestionnaire de session utilisateur
 * Singleton thread-safe pour stocker l'utilisateur connecté
 * 
 * @author Groupe 4
 * @version 1.0.0
 */
public class SessionManager {

    private static User currentUser;

    private SessionManager() {
        // Empêche l'instanciation
    }

    /** Définit l'utilisateur courant */
    public static synchronized void setCurrentUser(User user) {
        currentUser = user;
    }

    /** Récupère l'utilisateur courant */
    public static synchronized User getCurrentUser() {
        return currentUser;
    }

    /** Vérifie si un utilisateur est connecté */
    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    /** Déconnexion */
    public static synchronized void clear() {
        currentUser = null;
    }

    // ===================== MÉTHODES DE VÉRIFICATION DES DROITS =====================

    /** Vérifie si l'utilisateur connecté est administrateur */
    public static boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }

    /** Vérifie si l'utilisateur connecté est caissier */
    public static boolean isCaissier() {
        return currentUser != null && currentUser.isCaissier();
    }

    /** Vérifie si l'utilisateur connecté est gestionnaire */
    public static boolean isGestionnaire() {
        return currentUser != null && currentUser.isGestionnaire();
    }

    /** Vérifie si l'utilisateur peut gérer les entrées/sorties (admin ou caissier) */
    public static boolean canManageParking() {
        return currentUser != null && currentUser.canManageParking();
    }

    /** Vérifie si l'utilisateur peut consulter les rapports (admin ou gestionnaire) */
    public static boolean canViewReports() {
        return currentUser != null && currentUser.canViewReports();
    }

    /** Retourne le nom du rôle affiché (ex: "Administrateur") */
    public static String getCurrentUserRoleDisplay() {
        return currentUser != null ? currentUser.getNomRoleAffiche() : "";
    }

    /** Retourne l'utilisateur connecté sous forme de chaîne (pour logs ou affichage) */
    public static String getCurrentUserInfo() {
        if (currentUser == null) return "Aucun utilisateur connecté";
        return String.format("%s %s (%s)", 
            currentUser.getPrenom(), 
            currentUser.getNom(), 
            currentUser.getNomRoleAffiche());
    }
}