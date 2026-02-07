package com.parking.util;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class UserVerifier {
    public static void main(String[] args) {
        try (PrintWriter writer = new PrintWriter(new FileWriter("users.dump"))) {
            writer.println("=== USER VERIFICATION ===");
            try (Connection conn = DatabaseConnection.getConnection();
                    Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery("SELECT * FROM utilisateurs")) {

                while (rs.next()) {
                    writer.printf("ID: %d | Identifiant: '%s' | Statut: '%s' | Role: %d | Password: %s%n",
                            rs.getInt("id_utilisateur"),
                            rs.getString("identifiant"),
                            rs.getString("statut"),
                            rs.getInt("id_role"),
                            rs.getString("mot_de_passe").substring(0,
                                    Math.min(20, rs.getString("mot_de_passe").length())) + "...");
                }

            } catch (Exception e) {
                e.printStackTrace(writer);
            }
            writer.println("=========================");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
