package com.parking.dao.impl;

import com.parking.dao.interfaces.VehicleTypeDAO;
import com.parking.model.VehicleType;
import com.parking.util.DatabaseConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class VehicleTypeDAOImpl implements VehicleTypeDAO {

    private static final Logger logger = LoggerFactory.getLogger(VehicleTypeDAOImpl.class);

    private static final String FIND_ALL = "SELECT * FROM types_vehicules ORDER BY nom_type";

    @Override
    public List<VehicleType> findAll() {
        List<VehicleType> types = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                VehicleType type = VehicleType.builder()
                    .idType(rs.getInt("id_type"))
                    .nomType(rs.getString("nom_type"))
                    .description(rs.getString("description"))
                    .dateCreation(rs.getTimestamp("date_creation") != null ? 
                        rs.getTimestamp("date_creation").toLocalDateTime() : null)
                    .build();
                types.add(type);
            }
        } catch (Exception e) {
            logger.error("Erreur lors du chargement des types de véhicules", e);
        }
        return types;
    }

    // Méthodes GenericDAO non utilisées pour l'instant
    @Override 
    public Optional<VehicleType> findById(Integer id) { 
        return Optional.empty(); 
    }

    @Override 
    public void save(VehicleType entity) {}

    @Override 
    public void update(VehicleType entity) {}

    @Override 
    public void delete(VehicleType entity) {}

    @Override 
    public void deleteById(Integer id) {}
}