package com.parking.dao.impl;

import com.parking.dao.interfaces.ActivityLogDAO;
import com.parking.model.ActivityLog;
import com.parking.util.DatabaseConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ActivityLogDAOImpl implements ActivityLogDAO {

    private static final Logger logger = LoggerFactory.getLogger(ActivityLogDAOImpl.class);

    private static final String INSERT_LOG = "INSERT INTO journal_activites (id_utilisateur, action, module, description, ip_address) "
            +
            "VALUES (?, ?, ?, ?, ?)";

    @Override
    public void logAction(Integer userId, String action, String module, String description, String ipAddress) {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(INSERT_LOG)) {

            ps.setObject(1, userId); // Peut être null
            ps.setString(2, action);
            ps.setString(3, module);
            ps.setString(4, description);
            ps.setString(5, ipAddress != null ? ipAddress : "localhost");

            ps.executeUpdate();
            logger.debug("Action journalisée : {} - {} par user {}", action, module, userId);

        } catch (SQLException e) {
            logger.error("Erreur lors de la journalisation de l'action : {}", action, e);
        }
    }

    // Méthodes GenericDAO non utilisées pour l'instant
    @Override
    public Optional<ActivityLog> findById(Long id) {
        return Optional.empty();
    }

    @Override
    public List<ActivityLog> findAll() {
        List<ActivityLog> logs = new java.util.ArrayList<>();
        String sql = "SELECT j.*, u.identifiant as user_identifiant FROM journal_activites j " +
                "LEFT JOIN utilisateurs u ON j.id_utilisateur = u.id_utilisateur " +
                "ORDER BY j.date_action DESC LIMIT 500";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ActivityLog log = new ActivityLog();
                log.setIdLog(rs.getLong("id_journal"));
                log.setIdUtilisateur(rs.getObject("id_utilisateur") != null ? rs.getInt("id_utilisateur") : null);
                log.setAction(rs.getString("action"));
                log.setModule(rs.getString("module"));
                log.setDescription(rs.getString("description"));
                log.setIpAddress(rs.getString("ip_address"));
                log.setDateAction(rs.getTimestamp("date_action").toLocalDateTime());

                if (rs.getObject("user_identifiant") != null) {
                    log.setUserIdentifiant(rs.getString("user_identifiant"));
                }

                logs.add(log);
            }
        } catch (SQLException e) {
            logger.error("Erreur lors de la récupération de l'historique", e);
            throw new RuntimeException("Erreur lors de la récupération de l'historique: " + e.getMessage(), e);
        }
        return logs;
    }

    @Override
    public void save(ActivityLog entity) {
    }

    @Override
    public void update(ActivityLog entity) {
    }

    @Override
    public void delete(ActivityLog entity) {
    }

    @Override
    public void deleteById(Long id) {
    }
}