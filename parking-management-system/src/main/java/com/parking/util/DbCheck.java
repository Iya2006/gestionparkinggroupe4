package com.parking.util;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class DbCheck {
    public static void main(String[] args) {
        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement()) {

            // Check count
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM stationnements");
            if (rs.next()) {
                System.out.println("Total rows in stationnements: " + rs.getInt(1));
            }

            // Show last 5
            rs = stmt.executeQuery("SELECT * FROM stationnements ORDER BY heure_entree DESC LIMIT 5");
            // Note: column name is heure_entree usually, checking schema might be needed if
            // this fails.
            // Let's assume 'heure_entree' based on previous file reads.

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
