package com.parking.dao.impl;

import com.parking.dao.interfaces.GenericDAO;
import com.parking.model.PricingTier;
import com.parking.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO pour la gestion des paliers tarifaires
 */
public class PricingTierDAOImpl implements GenericDAO<PricingTier, Integer> {

    @Override
    public void save(PricingTier tier) {
        String sql = "INSERT INTO pricing_tiers (id_vehicle_type, tier_name, duration_from_minutes, " +
                "duration_to_minutes, rate_amount, rate_type, daily_maximum, grace_period_minutes, " +
                "priority, active) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, tier.getIdVehicleType());
            ps.setString(2, tier.getTierName());
            ps.setInt(3, tier.getDurationFromMinutes());
            ps.setObject(4, tier.getDurationToMinutes());
            ps.setBigDecimal(5, tier.getRateAmount());
            ps.setString(6, tier.getRateType());
            ps.setBigDecimal(7, tier.getDailyMaximum());
            ps.setObject(8, tier.getGracePeriodMinutes());
            ps.setInt(9, tier.getPriority());
            ps.setBoolean(10, tier.getActive());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    tier.setIdTier(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la sauvegarde du palier tarifaire: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void update(PricingTier tier) {
        String sql = "UPDATE pricing_tiers SET id_vehicle_type = ?, tier_name = ?, " +
                "duration_from_minutes = ?, duration_to_minutes = ?, rate_amount = ?, " +
                "rate_type = ?, daily_maximum = ?, grace_period_minutes = ?, " +
                "priority = ?, active = ?, updated_at = CURRENT_TIMESTAMP " +
                "WHERE id_tier = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, tier.getIdVehicleType());
            ps.setString(2, tier.getTierName());
            ps.setInt(3, tier.getDurationFromMinutes());
            ps.setObject(4, tier.getDurationToMinutes());
            ps.setBigDecimal(5, tier.getRateAmount());
            ps.setString(6, tier.getRateType());
            ps.setBigDecimal(7, tier.getDailyMaximum());
            ps.setObject(8, tier.getGracePeriodMinutes());
            ps.setInt(9, tier.getPriority());
            ps.setBoolean(10, tier.getActive());
            ps.setInt(11, tier.getIdTier());

            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erreur lors de la mise à jour du palier tarifaire: " + e.getMessage());
        }
    }

    @Override
    public void delete(PricingTier tier) {
        if (tier != null && tier.getIdTier() != null) {
            deleteById(tier.getIdTier());
        }
    }

    @Override
    public void deleteById(Integer id) {
        String sql = "DELETE FROM pricing_tiers WHERE id_tier = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erreur lors de la suppression du palier tarifaire: " + e.getMessage());
        }
    }

    @Override
    public Optional<PricingTier> findById(Integer id) {
        String sql = "SELECT * FROM pricing_tiers WHERE id_tier = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToTier(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la recherche du palier tarifaire: " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public List<PricingTier> findAll() {
        List<PricingTier> tiers = new ArrayList<>();
        String sql = "SELECT * FROM pricing_tiers ORDER BY id_vehicle_type, priority, duration_from_minutes";

        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                tiers.add(mapResultSetToTier(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des paliers tarifaires: " + e.getMessage());
        }

        return tiers;
    }

    /**
     * Trouve tous les paliers actifs pour un type de véhicule
     */
    public List<PricingTier> findActiveByVehicleType(int vehicleTypeId) {
        List<PricingTier> tiers = new ArrayList<>();
        String sql = "SELECT * FROM pricing_tiers WHERE id_vehicle_type = ? AND active = 1 " +
                "ORDER BY priority, duration_from_minutes";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, vehicleTypeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tiers.add(mapResultSetToTier(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des paliers actifs: " + e.getMessage());
        }

        return tiers;
    }

    private PricingTier mapResultSetToTier(ResultSet rs) throws SQLException {
        PricingTier tier = new PricingTier();
        tier.setIdTier(rs.getInt("id_tier"));
        tier.setIdVehicleType(rs.getInt("id_vehicle_type"));
        tier.setTierName(rs.getString("tier_name"));
        tier.setDurationFromMinutes(rs.getInt("duration_from_minutes"));

        Integer durationTo = rs.getObject("duration_to_minutes", Integer.class);
        tier.setDurationToMinutes(durationTo);

        tier.setRateAmount(rs.getBigDecimal("rate_amount"));
        tier.setRateType(rs.getString("rate_type"));
        tier.setDailyMaximum(rs.getBigDecimal("daily_maximum"));

        Integer gracePeriod = rs.getObject("grace_period_minutes", Integer.class);
        tier.setGracePeriodMinutes(gracePeriod);

        tier.setPriority(rs.getInt("priority"));
        tier.setActive(rs.getBoolean("active"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            tier.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            tier.setUpdatedAt(updatedAt.toLocalDateTime());
        }

        return tier;
    }
}
