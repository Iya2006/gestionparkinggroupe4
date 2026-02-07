package com.parking.service;

import com.parking.dao.impl.UserDAOImpl;
import com.parking.model.User;
import com.parking.util.SessionManager;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);
    private final UserDAOImpl userDAO = new UserDAOImpl();
    private final ActivityLogService activityLogService = new ActivityLogService(); // Ajout du service de journalisation

    public AuthService() {
        // Constructeur vide – tout est initialisé ci-dessus
    }

    /**
     * Authentifie un utilisateur
     * @param identifiant Identifiant saisi
     * @param password Mot de passe saisi (en clair)
     * @return User si authentification réussie, null sinon
     */
    public User login(String identifiant, String password) {
        // Validation des champs
        if (identifiant == null || password == null || identifiant.trim().isEmpty() || password.isEmpty()) {
            logger.warn("Tentative de connexion avec champs vides ou null");
            activityLogService.log("LOGIN_FAILURE", "AUTHENTIFICATION", "Champs vides ou manquants");
            return null;
        }

        String trimmedIdentifiant = identifiant.trim();

        // Recherche de l'utilisateur
        Optional<User> userOpt = userDAO.findByIdentifiant(trimmedIdentifiant);

        if (userOpt.isEmpty()) {
            logger.warn("Tentative de connexion échouée - identifiant inconnu : {}", trimmedIdentifiant);
            activityLogService.log("LOGIN_FAILURE", "AUTHENTIFICATION", 
                "Identifiant inconnu : " + trimmedIdentifiant);
            return null;
        }

        User user = userOpt.get();

        // Vérification du mot de passe
        if (!BCrypt.checkpw(password, user.getMotDePasse())) {
            logger.warn("Tentative de connexion échouée - mot de passe incorrect pour : {}", trimmedIdentifiant);
            activityLogService.log("LOGIN_FAILURE", "AUTHENTIFICATION", 
                "Mot de passe incorrect pour l'identifiant : " + trimmedIdentifiant);
            return null;
        }

        // Authentification réussie
        userDAO.updateLastLogin(user.getIdUtilisateur());

        logger.info("Connexion réussie : {} ({})", user.getIdentifiant(), user.getNomRoleAffiche());
        activityLogService.log("LOGIN_SUCCESS", "AUTHENTIFICATION", 
            "Connexion réussie pour " + user.getIdentifiant() + " (" + user.getNomRoleAffiche() + ")");

        // Mise en session
        SessionManager.setCurrentUser(user);

        return user;
    }

    /**
     * Déconnexion de l'utilisateur courant
     */
    public void logout() {
        User user = SessionManager.getCurrentUser();
        if (user != null) {
            logger.info("Déconnexion de l'utilisateur : {}", user.getIdentifiant());
            activityLogService.log("LOGOUT", "AUTHENTIFICATION", 
                "Déconnexion de " + user.getIdentifiant() + " (" + user.getNomRoleAffiche() + ")");
            SessionManager.clear();
        }
    }
}