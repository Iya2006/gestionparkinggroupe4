package com.parking.service;

import com.parking.config.AppConfig;
import com.parking.dao.impl.UserDAOImpl;
import com.parking.model.User;
import com.parking.util.SessionManager;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Service de gestion des utilisateurs (CRUD + rôle/statut)
 * Réservé à l'administrateur uniquement - Point 5.2 du cahier des charges
 */
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    private final UserDAOImpl userDAO = new UserDAOImpl();
    private final ActivityLogService logService = new ActivityLogService();

    /**
     * Récupère tous les utilisateurs (pour affichage dans TableView)
     * 
     * @return Liste des utilisateurs
     */
    public List<User> getAllUsers() {
        logger.debug("Chargement de la liste des utilisateurs");
        return userDAO.findAll();
    }

    /**
     * Crée un nouvel utilisateur
     * 
     * @param identifiant   Identifiant unique
     * @param plainPassword Mot de passe en clair
     * @param nom           Nom
     * @param prenom        Prénom
     * @param email         Email
     * @param telephone     Téléphone
     * @param idRole        1=ADMINISTRATEUR, 2=CAISSIER, 3=GESTIONNAIRE
     * @param statut        ACTIF, INACTIF ou SUSPENDU
     * @return true si création réussie
     */
    public boolean createUser(String identifiant, String plainPassword, String nom, String prenom,
            String email, String telephone, int idRole, String statut) {

        // Validation des champs obligatoires
        if (identifiant == null || identifiant.trim().isEmpty()) {
            logger.warn("Tentative de création d'utilisateur sans identifiant");
            return false;
        }
        if (plainPassword == null || plainPassword.isEmpty()) {
            logger.warn("Tentative de création d'utilisateur sans mot de passe");
            return false;
        }

        String trimmedIdentifiant = identifiant.trim();

        // Vérification unicité de l'identifiant
        if (userDAO.findByIdentifiant(trimmedIdentifiant).isPresent()) {
            logger.warn("Identifiant déjà utilisé : {}", trimmedIdentifiant);
            return false;
        }

        // Hashage du mot de passe avec BCrypt
        String hashedPassword = BCrypt.hashpw(plainPassword, BCrypt.gensalt(AppConfig.getBcryptRounds()));

        // Construction de l'utilisateur
        User newUser = User.builder()
                .identifiant(trimmedIdentifiant)
                .motDePasse(hashedPassword)
                .nom(nom != null ? nom.trim() : "")
                .prenom(prenom != null ? prenom.trim() : "")
                .email(email != null ? email.trim() : null)
                .telephone(telephone != null ? telephone.trim() : null)
                .nomRole(getRoleNameFromId(idRole))
                .statut(statut != null && !statut.isEmpty() ? statut : "ACTIF") // Ligne demandée
                .build();

        // Persistance réelle via userDAO.save(newUser);
        userDAO.save(newUser);
        // Simulation pour l'instant
        logger.info("Utilisateur créé avec succès : {}", trimmedIdentifiant);
        logService.log("USER_CREATE", "GESTION_UTILISATEURS",
                String.format("Création de l'utilisateur '%s' (rôle: %s, statut: %s) par %s",
                        trimmedIdentifiant, getRoleNameFromId(idRole), newUser.getStatut(),
                        SessionManager.getCurrentUserInfo()));

        return true;
    }

    public void createUserWithPhoto(String identifiant, String plainPassword, String nom, String prenom,
            String email, String telephone, int idRole, String statut, String photoPath) {

        // Hashage
        String hashedPassword = BCrypt.hashpw(plainPassword, BCrypt.gensalt(AppConfig.getBcryptRounds()));

        User newUser = User.builder()
                .identifiant(identifiant)
                .motDePasse(hashedPassword)
                .nom(nom)
                .prenom(prenom)
                .email(email)
                .telephone(telephone)
                .nomRole(getRoleNameFromId(idRole))
                .statut(statut)
                .photoPath(photoPath)
                .createdBy(SessionManager.getCurrentUser() != null ? SessionManager.getCurrentUser().getIdUtilisateur()
                        : null)
                .build();

        userDAO.save(newUser);
        logService.log("USER_CREATE", "GESTION_UTILISATEURS", "Création utilisateur avec photo: " + identifiant);
    }

    public void updateUserWithPhoto(User user) {
        userDAO.update(user);
        logService.log("USER_UPDATE", "GESTION_UTILISATEURS",
                "Mise à jour utilisateur avec photo: " + user.getIdentifiant());
    }

    /**
     * Modifie un utilisateur existant
     */
    public boolean updateUser(int idUtilisateur, String nom, String prenom, String email,
            String telephone, int idRole, String statut) {
        User user = User.builder()
                .idUtilisateur(idUtilisateur)
                .nom(nom)
                .prenom(prenom)
                .email(email)
                .telephone(telephone)
                .nomRole(getRoleNameFromId(idRole))
                .statut(statut)
                .build();
        userDAO.update(user);
        logService.log("USER_UPDATE", "GESTION_UTILISATEURS",
                String.format("Modification de l'utilisateur ID %d (%s %s) par %s",
                        idUtilisateur, nom, prenom, SessionManager.getCurrentUserInfo()));
        return true;
    }

    /**
     * Change le mot de passe d'un utilisateur
     */
    public boolean changeUserPassword(int idUtilisateur, String newPlainPassword) {
        if (newPlainPassword == null || newPlainPassword.isEmpty()) {
            return false;
        }
        String hashed = BCrypt.hashpw(newPlainPassword, BCrypt.gensalt(AppConfig.getBcryptRounds()));
        if (userDAO.changePassword(idUtilisateur, hashed)) {
            logger.info("Mot de passe mis à jour pour utilisateur ID {}", idUtilisateur);
        } else {
            logger.error("Échec maj mot de passe utilisateur ID {}", idUtilisateur);
            return false;
        }
        logService.log("USER_PASSWORD_CHANGE", "GESTION_UTILISATEURS",
                "Changement de mot de passe pour l'utilisateur ID " + idUtilisateur);
        return true;
    }

    /**
     * Supprime un utilisateur (interdit de supprimer son propre compte)
     */
    public boolean deleteUser(int idUtilisateur) {
        if (SessionManager.getCurrentUser() != null &&
                idUtilisateur == SessionManager.getCurrentUser().getIdUtilisateur()) {
            logger.warn("Tentative de suppression du compte courant par l'administrateur");
            return false;
        }
        User targetUser = userDAO.findById(idUtilisateur).orElse(null);
        String targetName = targetUser != null ? targetUser.getIdentifiant() : "Inconnu";

        userDAO.deleteById(idUtilisateur);
        logService.log("USER_DELETE", "GESTION_UTILISATEURS",
                "Suppression de l'utilisateur '" + targetName + "' (ID " + idUtilisateur + ") par "
                        + SessionManager.getCurrentUserInfo());
        return true;
    }

    /**
     * Convertit l'ID du rôle en nom lisible
     */
    private String getRoleNameFromId(int idRole) {
        return switch (idRole) {
            case 1 -> "ADMINISTRATEUR";
            case 2 -> "CAISSIER";
            case 3 -> "GESTIONNAIRE";
            default -> "INCONNU";
        };
    }

    /**
     * Vérifie si l'utilisateur courant est administrateur
     */
    public boolean isCurrentUserAdmin() {
        return SessionManager.isAdmin();
    }

    public com.parking.dto.UserStatistics getUserStatistics() {
        List<User> allUsers = userDAO.findAll();
        int total = allUsers.size();
        int active = (int) allUsers.stream().filter(u -> "ACTIF".equals(u.getStatut())).count();
        int inactive = (int) allUsers.stream().filter(u -> "INACTIF".equals(u.getStatut())).count();
        int suspended = (int) allUsers.stream().filter(u -> "SUSPENDU".equals(u.getStatut())).count();
        java.time.LocalDateTime startOfMonth = java.time.LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0)
                .withSecond(0);
        int createdThisMonth = (int) allUsers.stream()
                .filter(u -> u.getDateCreation() != null && u.getDateCreation().isAfter(startOfMonth)).count();
        java.util.Map<String, Integer> byRole = new java.util.HashMap<>();
        for (User u : allUsers) {
            byRole.put(u.getNomRoleAffiche(), byRole.getOrDefault(u.getNomRoleAffiche(), 0) + 1);
        }
        java.util.Map<String, java.time.LocalDateTime> recentLogins = new java.util.HashMap<>();
        allUsers.stream().filter(u -> u.getDerniereConnexion() != null)
                .sorted((a, b) -> b.getDerniereConnexion().compareTo(a.getDerniereConnexion())).limit(10)
                .forEach(u -> recentLogins.put(u.getIdentifiant(), u.getDerniereConnexion()));
        return com.parking.dto.UserStatistics.builder().totalUsers(total).activeUsers(active).inactiveUsers(inactive)
                .suspendedUsers(suspended).usersCreatedThisMonth(createdThisMonth).usersByRole(byRole)
                .recentLogins(recentLogins).build();
    }

    public boolean toggleUserStatus(int idUtilisateur) {
        User user = userDAO.findById(idUtilisateur).orElse(null);
        if (user == null)
            return false;

        // Si ACTIF -> on SUSPEND
        // Si SUSPENDU ou INACTIF -> on ACTIVE
        String newStatus = "ACTIF".equals(user.getStatut()) ? "SUSPENDU" : "ACTIF";

        user.setStatut(newStatus);
        userDAO.update(user);
        logService.log("USER_STATUS_TOGGLE", "GESTION_UTILISATEURS",
                String.format("Changement de statut de '%s' vers %s", user.getIdentifiant(), newStatus));
        return true;
    }

    public String resetUserPassword(int idUtilisateur) {
        User user = userDAO.findById(idUtilisateur).orElse(null);
        if (user == null)
            return null;
        String tempPassword = generateTemporaryPassword();
        String hashed = BCrypt.hashpw(tempPassword, BCrypt.gensalt(AppConfig.getBcryptRounds()));
        if (userDAO.changePassword(idUtilisateur, hashed)) {
            logService.log("USER_PASSWORD_RESET", "GESTION_UTILISATEURS",
                    "Réinitialisation du mot de passe pour '" + user.getIdentifiant() + "'");
            return tempPassword;
        }
        return null;
    }

    public List<User> getUsersByRole(String roleName) {
        return userDAO.findAll().stream().filter(u -> roleName.equals(u.getNomRole())).toList();
    }

    public List<User> getRecentlyActiveUsers(int limit) {
        return userDAO.findAll().stream().filter(u -> u.getDerniereConnexion() != null)
                .sorted((a, b) -> b.getDerniereConnexion().compareTo(a.getDerniereConnexion())).limit(limit).toList();
    }

    private String generateTemporaryPassword() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%";
        StringBuilder password = new StringBuilder();
        java.util.Random random = new java.util.Random();
        for (int i = 0; i < 12; i++) {
            password.append(chars.charAt(random.nextInt(chars.length())));
        }
        return password.toString();
    }
}