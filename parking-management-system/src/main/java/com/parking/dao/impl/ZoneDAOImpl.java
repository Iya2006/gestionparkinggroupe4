package com.parking.dao.impl;

import com.parking.dao.interfaces.ZoneDAO;
import com.parking.model.Zone;
import com.parking.util.DatabaseConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ZoneDAOImpl implements ZoneDAO {

    private static final Logger logger = LoggerFactory.getLogger(ZoneDAOImpl.class);

    private static final String FIND_ALL_WITH_STATS = "SELECT z.*, " +
            "COALESCE(SUM(CASE WHEN p.statut = 'LIBRE' THEN 1 ELSE 0 END), 0) AS places_libres, " +
            "COALESCE(SUM(CASE WHEN p.statut = 'OCCUPEE' THEN 1 ELSE 0 END), 0) AS places_occupees " +
            "FROM zones_parking z " +
            "LEFT JOIN places_parking p ON z.id_zone = p.id_zone " +
            "WHERE z.statut = 'ACTIVE' " +
            "GROUP BY z.id_zone";

    @Override
    public List<Zone> findAllWithStats() {
        List<Zone> zones = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(FIND_ALL_WITH_STATS);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Zone zone = Zone.builder()
                        .idZone(rs.getInt("id_zone"))
                        .nomZone(rs.getString("nom_zone"))
                        .description(rs.getString("description"))
                        .capaciteTotale(rs.getInt("capacite_totale"))
                        .statut(rs.getString("statut"))
                        .placesLibres(rs.getInt("places_libres"))
                        .placesOccupees(rs.getInt("places_occupees"))
                        .build();
                zones.add(zone);
            }
        } catch (Exception e) {
            logger.error("Erreur chargement zones avec stats", e);
        }
        return zones;
    }

    // Méthodes GenericDAO
    @Override
    public Optional<Zone> findById(Integer id) {
        return Optional.empty();
    }

    @Override
    public List<Zone> findAll() {
        return findAllWithStats();
    }

    @Override
    public void save(Zone entity) {
        String sql = "INSERT INTO zones_parking (nom_zone, description, capacite_totale, statut) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, entity.getNomZone());
            ps.setString(2, entity.getDescription());
            ps.setInt(3, entity.getCapaciteTotale());
            ps.setString(4, entity.getStatut() != null ? entity.getStatut() : "ACTIVE");

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        entity.setIdZone(rs.getInt(1));
                    }
                }
            }
        } catch (Exception e) {
            logger.error("Erreur save zone", e);
        }
    }

    @Override
    public void update(Zone entity) {
    }

    @Override
    public void delete(Zone entity) {
    }

    @Override
    public void deleteById(Integer id) {
    }
}