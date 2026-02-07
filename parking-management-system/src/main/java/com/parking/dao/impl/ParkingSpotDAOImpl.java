package com.parking.dao.impl;

import com.parking.dao.interfaces.ParkingSpotDAO;
import com.parking.model.ParkingSpot;
import com.parking.util.DatabaseConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ParkingSpotDAOImpl implements ParkingSpotDAO {

    private static final Logger logger = LoggerFactory.getLogger(ParkingSpotDAOImpl.class);

    private static final String FIND_FIRST_FREE = "SELECT p.*, z.nom_zone FROM places_parking p " +
            "LEFT JOIN zones_parking z ON p.id_zone = z.id_zone " +
            "WHERE p.statut = 'LIBRE' AND z.statut = 'ACTIVE' " +
            "ORDER BY p.id_zone, p.numero_place LIMIT 1";

    private static final String FIND_FREE = "SELECT p.*, z.nom_zone FROM places_parking p " +
            "JOIN zones_parking z ON p.id_zone = z.id_zone " +
            "WHERE p.statut = 'LIBRE' " +
            "ORDER BY z.nom_zone, p.numero_place";

    private static final String FIND_BY_ZONE = "SELECT p.*, z.nom_zone FROM places_parking p " +
            "JOIN zones_parking z ON p.id_zone = z.id_zone " +
            "WHERE p.id_zone = ? " +
            "ORDER BY p.numero_place";

    private static final String FIND_BY_ID = "SELECT p.*, z.nom_zone FROM places_parking p " +
            "JOIN zones_parking z ON p.id_zone = z.id_zone " +
            "WHERE p.id_place = ?";

    private static final String UPDATE = "UPDATE places_parking SET numero_place=?, id_zone=?, type_place=?, statut=? WHERE id_place=?";

    @Override
    public Optional<ParkingSpot> findFirstFreeSpot() {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(FIND_FIRST_FREE);
                ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return Optional.of(mapResultSetToSpot(rs));
            }
        } catch (Exception e) {
            logger.error("Erreur recherche première place libre", e);
        }
        return Optional.empty();
    }

    @Override
    public List<ParkingSpot> findFreeSpots() {
        List<ParkingSpot> spots = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(FIND_FREE);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                spots.add(mapResultSetToSpot(rs));
            }
        } catch (Exception e) {
            logger.error("Erreur findFreeSpots", e);
        }
        return spots;
    }

    @Override
    public List<ParkingSpot> findByZone(int idZone) {
        List<ParkingSpot> spots = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(FIND_BY_ZONE)) {
            ps.setInt(1, idZone);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    spots.add(mapResultSetToSpot(rs));
                }
            }
        } catch (Exception e) {
            logger.error("Erreur findByZone", e);
        }
        return spots;
    }

    private static final String FIND_ALL = "SELECT p.*, z.nom_zone FROM places_parking p " +
            "JOIN zones_parking z ON p.id_zone = z.id_zone " +
            "ORDER BY z.nom_zone, p.numero_place";

    @Override
    public List<ParkingSpot> findAll() {
        List<ParkingSpot> spots = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(FIND_ALL);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                spots.add(mapResultSetToSpot(rs));
            }
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération de toutes les places", e);
        }
        return spots;
    }

    private ParkingSpot mapResultSetToSpot(ResultSet rs) throws Exception {
        return ParkingSpot.builder()
                .idPlace(rs.getInt("id_place"))
                .numeroPlace(rs.getString("numero_place"))
                .idZone(rs.getInt("id_zone"))
                .nomZone(rs.getString("nom_zone"))
                .typePlace(rs.getString("type_place"))
                .statut(rs.getString("statut"))
                .build();
    }

    // Méthodes GenericDAO
    @Override
    public Optional<ParkingSpot> findById(Integer id) {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(FIND_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToSpot(rs));
                }
            }
        } catch (Exception e) {
            logger.error("Erreur findById", e);
        }
        return Optional.empty();
    }

    @Override
    public void save(ParkingSpot entity) {
        String sql = "INSERT INTO places_parking (numero_place, id_zone, type_place, statut) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, entity.getNumeroPlace());
            ps.setInt(2, entity.getIdZone());
            ps.setString(3, entity.getTypePlace());
            ps.setString(4, entity.getStatut() != null ? entity.getStatut() : "LIBRE");

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        entity.setIdPlace(rs.getInt(1));
                    }
                }
            }
        } catch (Exception e) {
            logger.error("Erreur save spot", e);
        }
    }

    @Override
    public void update(ParkingSpot entity) {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, entity.getNumeroPlace());
            ps.setInt(2, entity.getIdZone());
            ps.setString(3, entity.getTypePlace());
            ps.setString(4, entity.getStatut());
            ps.setInt(5, entity.getIdPlace());
            ps.executeUpdate();
        } catch (Exception e) {
            logger.error("Erreur update place", e);
        }
    }

    @Override
    public void delete(ParkingSpot entity) {
    }

    @Override
    public void deleteById(Integer id) {
    }
}