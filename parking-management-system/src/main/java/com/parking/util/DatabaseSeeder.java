package com.parking.util;

import com.parking.config.AppConfig;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;

/**
 * Seeder pour initialiser les utilisateurs par défaut dans la table 'utilisateurs'
 * Adapté exactement à ta structure de table (identifiant, mot_de_passe, id_role, etc.)
 */
public class DatabaseSeeder {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseSeeder.class);

    public static void main(String[] args) {
        logger.info("=== Démarrage du seeding des utilisateurs ===");

        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();

            // Vidage de la table utilisateurs
            System.out.println("Suppression des utilisateurs existants...");
            stmt.executeUpdate("DELETE FROM utilisateurs WHERE 1=1");

            int rounds = AppConfig.getBcryptRounds(); // 10 par défaut

            // Création des 3 utilisateurs standards
            createUser(conn, "admin", "Admin123!", "Admin", "Système", "admin@parking.com", "000000000", 1, rounds);
            createUser(conn, "caissier", "Caissier123!", "Caissier", "Principal", "caissier@parking.com", "111111111", 2, rounds);
            createUser(conn, "gestionnaire", "Gestion123!", "Gestionnaire", "Stats", "gestion@parking.com", "222222222", 3, rounds);

            System.out.println("===============================================");
            System.out.println("SUCCÈS : Utilisateurs créés avec succès !");
            System.out.println("");
            System.out.println("Connexion possible avec :");
            System.out.println("→ admin        / Admin123!        (Administrateur)");
            System.out.println("→ caissier     / Caissier123!     (Caissier)");
            System.out.println("→ gestionnaire / Gestion123!      (Gestionnaire)");
            System.out.println("");
            System.out.println("Tu peux maintenant lancer l'application et te connecter.");
            System.out.println("===============================================");

        } catch (Exception e) {
            logger.error("Erreur lors du seeding des utilisateurs", e);
            e.printStackTrace();
        }
    }

    private static void createUser(Connection conn, String identifiant, String plainPassword,
                                   String nom, String prenom, String email, String telephone,
                                   int idRole, int rounds) throws Exception {

        String hashedPassword = BCrypt.hashpw(plainPassword, BCrypt.gensalt(rounds));

        String sql = "INSERT INTO utilisateurs " +
                     "(identifiant, mot_de_passe, nom, prenom, email, telephone, id_role, statut) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, 'ACTIF')";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, identifiant);
            ps.setString(2, hashedPassword);
            ps.setString(3, nom);
            ps.setString(4, prenom);
            ps.setString(5, email);
            ps.setString(6, telephone);
            ps.setInt(7, idRole);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("✓ Créé : " + identifiant + " (mot de passe : " + plainPassword + ")");
            }
        }
    }
}