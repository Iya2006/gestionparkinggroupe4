package com.parking.util;

import java.sql.Connection;
import java.sql.Statement;

/**
 * Outil temporaire pour réinitialiser les tarifs et types de véhicules
 * afin de repartir sur une base saine et professionnelle.
 */
public class ResetTariffsTool {

    public static void main(String[] args) {
        System.out.println("🚀 Démarrage de la réinitialisation des tarifs...");

        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement()) {

            // 1. Vider la table tarifs (anciens forfaits mal fichus)
            System.out.println("🧹 Nettoyage des anciens tarifs...");
            stmt.executeUpdate("DELETE FROM tarifs");

            // 2. Insérer/Vérifier les types de véhicules (Voiture, Moto, Camion, Van, Bus)
            System.out.println("🚐 Vérification des types de véhicules...");
            // On utilise INSERT IGNORE pour ne pas planter si les IDs existent déjà
            stmt.executeUpdate("INSERT IGNORE INTO types_vehicules (id_type, nom_type) VALUES (1, 'Voiture')");
            stmt.executeUpdate("INSERT IGNORE INTO types_vehicules (id_type, nom_type) VALUES (2, 'Moto')");
            stmt.executeUpdate("INSERT IGNORE INTO types_vehicules (id_type, nom_type) VALUES (3, 'Camion')");
            stmt.executeUpdate("INSERT IGNORE INTO types_vehicules (id_type, nom_type) VALUES (4, 'Van')");
            stmt.executeUpdate("INSERT IGNORE INTO types_vehicules (id_type, nom_type) VALUES (5, 'Bus')");

            // 3. Insérer les Nouveaux Tarifs PROPRES (Mode Horaire Uniquement)
            System.out.println("💰 Insertion des nouveaux tarifs horaires...");

            // Voiture : 5 000 / h
            stmt.executeUpdate(
                    "INSERT INTO tarifs (nom_tarif, id_type_vehicule, type_tarif, montant, duree_minutes, date_debut, actif) "
                            +
                            "VALUES ('Tarif Horaire Voiture', 1, 'HORAIRE', 5000.00, 60, CURRENT_DATE, 1)");

            // Moto : 2 000 / h
            stmt.executeUpdate(
                    "INSERT INTO tarifs (nom_tarif, id_type_vehicule, type_tarif, montant, duree_minutes, date_debut, actif) "
                            +
                            "VALUES ('Tarif Horaire Moto', 2, 'HORAIRE', 2000.00, 60, CURRENT_DATE, 1)");

            // Camion : 30 000 / h
            stmt.executeUpdate(
                    "INSERT INTO tarifs (nom_tarif, id_type_vehicule, type_tarif, montant, duree_minutes, date_debut, actif) "
                            +
                            "VALUES ('Tarif Horaire Camion', 3, 'HORAIRE', 30000.00, 60, CURRENT_DATE, 1)");

            // Van : 15 000 / h
            stmt.executeUpdate(
                    "INSERT INTO tarifs (nom_tarif, id_type_vehicule, type_tarif, montant, duree_minutes, date_debut, actif) "
                            +
                            "VALUES ('Tarif Horaire Van', 4, 'HORAIRE', 15000.00, 60, CURRENT_DATE, 1)");

            // Bus : 30 000 / h
            stmt.executeUpdate(
                    "INSERT INTO tarifs (nom_tarif, id_type_vehicule, type_tarif, montant, duree_minutes, date_debut, actif) "
                            +
                            "VALUES ('Tarif Horaire Bus', 5, 'HORAIRE', 30000.00, 60, CURRENT_DATE, 1)");

            System.out.println("✅ Réinitialisation terminée avec succès !");
            System.out.println("   - Les tarifs sont maintenant tous en mode HORAIRE.");
            System.out.println("   - Les montants sont alignés sur la demande (5000, 2000, 30000, 15000, 30000).");

        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la réinitialisation : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
