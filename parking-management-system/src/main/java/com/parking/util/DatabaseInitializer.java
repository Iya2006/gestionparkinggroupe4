package com.parking.util;

import com.parking.config.AppConfig;

import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Initialise la base de données avec les utilisateurs par défaut si la table
 * est vide
 * À appeler au démarrage de l'application (dans Main.java)
 */
public class DatabaseInitializer {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseInitializer.class);

    private static final String INSERT_USER = "INSERT INTO utilisateurs (identifiant, mot_de_passe, nom, prenom, email, telephone, id_role, statut) "
            +
            "VALUES (?, ?, ?, ?, ?, ?, ?, 'ACTIF')";

    /**
     * Vérifie s'il y a des utilisateurs et en crée si nécessaire
     */
    /**
     * Vérifie s'il y a des utilisateurs et en crée si nécessaire
     */
    public static void initializeDefaultUsers() {
        try (Connection conn = DatabaseConnection.getConnection()) {

            int bcryptRounds = AppConfig.getBcryptRounds();

            // Force reset for all default users
            createOrUpdateUser(conn, "admin", "Admin123!", "Administrateur", "Système",
                    "admin@parking.com", "000000000", 1, bcryptRounds);

            createOrUpdateUser(conn, "caissier", "Caissier123!", "Konaté", "Mamadou",
                    "caissier@parking.com", "111111111", 2, bcryptRounds);

            createOrUpdateUser(conn, "gestionnaire", "Gestion123!", "Diallo", "Fatoumata",
                    "gestion@parking.com", "222222222", 3, bcryptRounds);

        } catch (SQLException e) {
            logger.error("Erreur lors de l'initialisation des utilisateurs par défaut", e);
        }
    }

    private static void createOrUpdateUser(Connection conn, String identifiant, String password,
            String nom, String prenom, String email, String phone, int roleId, int rounds) throws SQLException {

        if (userExists(conn, identifiant)) {
            // Force update password and status
            String hashed = BCrypt.hashpw(password, BCrypt.gensalt(rounds));
            String sql = "UPDATE utilisateurs SET mot_de_passe = ?, id_role = ?, statut = 'ACTIF' WHERE identifiant = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, hashed);
                ps.setInt(2, roleId);
                ps.setString(3, identifiant);
                ps.executeUpdate();
                logger.info("Utilisateur '{}' mis à jour (mot de passe réinitialisé).", identifiant);
            }
        } else {
            createUser(conn, identifiant, password, nom, prenom, email, phone, roleId, rounds);
            logger.info("Utilisateur '{}' créé.", identifiant);
        }
    }

    private static boolean userExists(Connection conn, String identifiant) throws SQLException {
        String sql = "SELECT COUNT(*) FROM utilisateurs WHERE identifiant = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, identifiant);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    private static final String CREATE_ACTIVITY_LOG_TABLE = "CREATE TABLE IF NOT EXISTS journal_activites (" +
            "id_journal BIGINT AUTO_INCREMENT PRIMARY KEY, " +
            "id_utilisateur INT NULL, " +
            "action VARCHAR(100) NOT NULL, " +
            "module VARCHAR(50) NOT NULL, " +
            "description TEXT, " +
            "ip_address VARCHAR(45), " +
            "date_action TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
            "FOREIGN KEY (id_utilisateur) REFERENCES utilisateurs(id_utilisateur) ON DELETE SET NULL" +
            ")";

    /**
     * Initialise le schéma de la base de données
     */
    public static void initializeSchema() {
        System.out.println(">>> DÉBUT INITIALISATION SCHÉMA <<<");
        try (Connection conn = DatabaseConnection.getConnection();
                java.sql.Statement stmt = conn.createStatement()) {

            // 1. Migration automatique : Vérifier si la colonne id_log existe
            try (ResultSet rs = stmt.executeQuery("SHOW COLUMNS FROM journal_activites LIKE 'id_log'")) {
                if (rs.next()) {
                    System.out.println(">>> DETECTION: Ancienne colonne 'id_log' trouvée. Migration en cours...");
                    logger.info("Ancienne structure détectée (id_log). Migration vers id_journal...");
                    stmt.execute("ALTER TABLE journal_activites CHANGE COLUMN id_log id_journal BIGINT AUTO_INCREMENT");
                    System.out.println(">>> SUCCES: Colonne renommée en 'id_journal'.");
                    logger.info("Migration terminée avec succès !");
                } else {
                    System.out.println(">>> INFO: Pas de colonne 'id_log' trouvée (correct ou déjà migré).");
                }
            } catch (SQLException e) {
                System.out.println(">>> ERREUR lors de la vérification id_log: " + e.getMessage());
            }

            // 2. Création de la table uniquement si elle n'existe pas
            stmt.execute(CREATE_ACTIVITY_LOG_TABLE);
            System.out.println(">>> TABLE journal_activites vérifiée.");

            // 3. VERIFICATION FINALE
            boolean hasIdJournal = false;
            try (ResultSet rs = stmt.executeQuery("SHOW COLUMNS FROM journal_activites LIKE 'id_journal'")) {
                if (rs.next())
                    hasIdJournal = true;
            }

            if (!hasIdJournal) {
                System.err.println(">>> ERREUR FATALE: La colonne 'id_journal' est MANQUANTE après initialisation !");
                throw new RuntimeException(
                        "CRITICAL SCHEMA ERROR: id_journal column missing in journal_activites table.");
            } else {
                System.out.println(">>> VERIFICATION FINALE: Colonne 'id_journal' PRÉSENTE. Tout est OK.");
            }

        } catch (SQLException e) {
            logger.error("Erreur lors de l'initialisation du schéma", e);
            e.printStackTrace();
        }
    }

    private static void createUser(Connection conn, String identifiant, String plainPassword,
            String nom, String prenom, String email, String telephone,
            int idRole, int rounds) throws SQLException {
        String hashedPassword = BCrypt.hashpw(plainPassword, BCrypt.gensalt(rounds));

        try (PreparedStatement ps = conn.prepareStatement(INSERT_USER)) {
            ps.setString(1, identifiant);
            ps.setString(2, hashedPassword);
            ps.setString(3, nom);
            ps.setString(4, prenom);
            ps.setString(5, email);
            ps.setString(6, telephone);
            ps.setInt(7, idRole);
            ps.executeUpdate();
        }
    }
}