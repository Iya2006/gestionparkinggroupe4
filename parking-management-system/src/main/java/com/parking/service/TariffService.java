package com.parking.service;

import com.parking.dao.impl.TariffDAOImpl;
import com.parking.model.Tariff;
import com.parking.dto.TariffStatistics;
import com.parking.dto.TariffHistory;
import com.parking.util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.*;

/**
 * Service enrichi pour la gestion des tarifs avec statistiques et historique
 */
public class TariffService {
    private final TariffDAOImpl tariffDAO = new TariffDAOImpl();

    public List<Tariff> getAllTariffs() {
        return tariffDAO.findAll();
    }

    public List<Tariff> getActiveTariffs() {
        return tariffDAO.findAll().stream()
                .filter(Tariff::isActif)
                .toList();
    }

    public List<Tariff> getTariffsByVehicleType(int idTypeVehicule) {
        return tariffDAO.findActiveByVehicleType(idTypeVehicule);
    }

    public void saveTariff(Tariff tariff) {
        if (tariff.getIdTarif() == null) {
            tariffDAO.save(tariff);
            logActivity("CREATION", "Création du tarif: " + tariff.getNomTarif());
        } else {
            tariffDAO.update(tariff);
            logActivity("MODIFICATION", "Modification du tarif: " + tariff.getNomTarif());
        }
    }

    public void deleteTariff(int id) {
        Optional<Tariff> tariff = tariffDAO.findById(id);
        tariff.ifPresent(t -> logActivity("SUPPRESSION", "Suppression du tarif: " + t.getNomTarif()));
        tariffDAO.deleteById(id);
    }

    public void toggleTariffStatus(int id) {
        Optional<Tariff> tariffOpt = tariffDAO.findById(id);
        if (tariffOpt.isPresent()) {
            Tariff tariff = tariffOpt.get();
            tariff.setActif(!tariff.isActif());
            tariffDAO.update(tariff);
            String action = tariff.isActif() ? "ACTIVATION" : "DESACTIVATION";
            logActivity(action, action + " du tarif: " + tariff.getNomTarif());
        }
    }

    public Tariff duplicateTariff(int id) {
        Optional<Tariff> originalOpt = tariffDAO.findById(id);
        if (originalOpt.isPresent()) {
            Tariff original = originalOpt.get();
            Tariff duplicate = Tariff.builder()
                    .nomTarif(original.getNomTarif() + " (Copie)")
                    .idTypeVehicule(original.getIdTypeVehicule())
                    .typeTarif(original.getTypeTarif())
                    .montant(original.getMontant())
                    .dureeMinutes(original.getDureeMinutes())
                    .dateDebut(LocalDate.now())
                    .dateFin(original.getDateFin())
                    .actif(false) // Inactif par défaut
                    .build();
            tariffDAO.save(duplicate);
            logActivity("CREATION", "Duplication du tarif: " + original.getNomTarif());
            return duplicate;
        }
        return null;
    }

    public boolean validateTariff(Tariff tariff) {
        if (tariff.getNomTarif() == null || tariff.getNomTarif().trim().isEmpty()) {
            return false;
        }
        if (tariff.getMontant() == null || tariff.getMontant().compareTo(BigDecimal.ZERO) < 0) {
            return false;
        }
        if (tariff.getDateDebut() == null) {
            return false;
        }
        if (tariff.getDateFin() != null && tariff.getDateFin().isBefore(tariff.getDateDebut())) {
            return false;
        }
        return true;
    }

    public TariffStatistics getTariffStatistics() {
        List<Tariff> allTariffs = tariffDAO.findAll();

        int total = allTariffs.size();
        int active = (int) allTariffs.stream().filter(Tariff::isActif).count();
        int inactive = total - active;

        double avgHourly = allTariffs.stream()
                .filter(t -> "HORAIRE".equals(t.getTypeTarif()))
                .mapToDouble(t -> t.getMontant().doubleValue())
                .average()
                .orElse(0.0);

        Map<String, Integer> byType = new HashMap<>();
        Map<String, Double> revenueByType = new HashMap<>();
        Map<String, Integer> usageCount = new HashMap<>();

        for (Tariff t : allTariffs) {
            String typeName = t.getTypeVehicule() != null ? t.getTypeVehicule().getNomType() : "Inconnu";
            byType.put(typeName, byType.getOrDefault(typeName, 0) + 1);

            // Calcul des revenus estimés (basé sur l'utilisation)
            int usage = getUsageCount(t.getIdTarif());
            usageCount.put(t.getNomTarif(), usage);
            double revenue = t.getMontant().doubleValue() * usage;
            revenueByType.put(typeName, revenueByType.getOrDefault(typeName, 0.0) + revenue);
        }

        double totalEstimatedRevenue = revenueByType.values().stream()
                .mapToDouble(Double::doubleValue)
                .sum();

        return TariffStatistics.builder()
                .totalTariffs(total)
                .activeTariffs(active)
                .inactiveTariffs(inactive)
                .averageHourlyRate(avgHourly)
                .totalEstimatedDailyRevenue(totalEstimatedRevenue)
                .tariffsByType(byType)
                .revenueByType(revenueByType)
                .usageCountByTariff(usageCount)
                .build();
    }

    public List<TariffHistory> getTariffHistory(int limit) {
        List<TariffHistory> history = new ArrayList<>();
        String query = "SELECT ja.date_action, ja.description, ja.action, u.nom, u.prenom " +
                "FROM journal_activites ja " +
                "LEFT JOIN utilisateurs u ON ja.id_utilisateur = u.id_utilisateur " +
                "WHERE ja.module = 'TARIFS' " +
                "ORDER BY ja.date_action DESC LIMIT ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TariffHistory h = TariffHistory.builder()
                            .dateModification(rs.getTimestamp("date_action").toLocalDateTime())
                            .details(rs.getString("description"))
                            .action(rs.getString("action"))
                            .userName(rs.getString("nom") + " " + rs.getString("prenom"))
                            .module("TARIFS")
                            .build();

                    // Extraire le nom du tarif de la description
                    String desc = h.getDetails();
                    if (desc != null && desc.contains(":")) {
                        h.setTariffName(desc.substring(desc.indexOf(":") + 1).trim());
                    }

                    history.add(h);
                }
            }
        } catch (Exception e) {
            System.err.println("Erreur chargement historique: " + e.getMessage());
        }

        return history;
    }

    private int getUsageCount(int idTarif) {
        String query = "SELECT COUNT(*) as count FROM paiements WHERE id_tarif_applique = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, idTarif);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("count");
                }
            }
        } catch (Exception e) {
            System.err.println("Erreur comptage utilisation: " + e.getMessage());
        }
        return 0;
    }

    private void logActivity(String action, String description) {
        String query = "INSERT INTO journal_activites (id_utilisateur, action, module, description) " +
                "VALUES (?, ?, 'TARIFS', ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, getCurrentUserId());
            ps.setString(2, action);
            ps.setString(3, description);
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println("Erreur journalisation: " + e.getMessage());
        }
    }

    private int getCurrentUserId() {
        // Récupérer l'utilisateur connecté depuis la session
        try {
            return com.parking.util.SessionManager.getCurrentUser().getIdUtilisateur();
        } catch (Exception e) {
            return 1; // Admin par défaut si erreur
        }
    }
}
