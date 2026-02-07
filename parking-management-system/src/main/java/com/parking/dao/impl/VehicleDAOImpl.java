package com.parking.dao.impl;

import com.parking.dao.interfaces.VehicleDAO;
import com.parking.model.Vehicle;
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

public class VehicleDAOImpl implements VehicleDAO {

    private static final Logger logger = LoggerFactory.getLogger(VehicleDAOImpl.class);

    private static final String FIND_BY_IMMAT = "SELECT v.*, tv.nom_type FROM vehicules v " +
            "LEFT JOIN types_vehicules tv ON v.id_type = tv.id_type " +
            "WHERE v.immatriculation = ?";

    private static final String SEARCH_BY_IMMAT = "SELECT v.*, tv.nom_type FROM vehicules v " +
            "LEFT JOIN types_vehicules tv ON v.id_type = tv.id_type " +
            "WHERE v.immatriculation LIKE ?";

    @Override
    public Optional<Vehicle> findByImmatriculation(String immatriculation) {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(FIND_BY_IMMAT)) {

            ps.setString(1, immatriculation);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToVehicle(rs));
                }
            }
        } catch (Exception e) {
            logger.error("Erreur recherche véhicule par immatriculation : {}", immatriculation, e);
        }
        return Optional.empty();
    }

    @Override
    public List<Vehicle> searchByImmatriculation(String search) {
        List<Vehicle> vehicles = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(SEARCH_BY_IMMAT)) {

            ps.setString(1, "%" + search + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    vehicles.add(mapResultSetToVehicle(rs));
                }
            }
        } catch (Exception e) {
            logger.error("Erreur recherche véhicules par terme : {}", search, e);
        }
        return vehicles;
    }

    private Vehicle mapResultSetToVehicle(ResultSet rs) throws Exception {
        VehicleType type = VehicleType.builder()
                .idType(rs.getInt("id_type"))
                .nomType(rs.getString("nom_type"))
                .build();

        return Vehicle.builder()
                .idVehicule(rs.getInt("id_vehicule"))
                .immatriculation(rs.getString("immatriculation"))
                .idType(rs.getInt("id_type"))
                .type(type)
                .marque(rs.getString("marque"))
                .modele(rs.getString("modele"))
                .couleur(rs.getString("couleur"))
                .proprietaireNom(rs.getString("proprietaire_nom"))
                .proprietaireTelephone(rs.getString("proprietaire_telephone"))
                .dateEnregistrement(rs.getTimestamp("date_enregistrement").toLocalDateTime())
                .build();
    }

    // Méthodes GenericDAO (à implémenter plus tard pour save, update, delete)
    @Override
    public Optional<Vehicle> findById(Integer id) {
        return Optional.empty();
    }

    @Override
    public List<Vehicle> findAll() {
        return List.of();
    }

    private static final String INSERT_VEHICLE = "INSERT INTO vehicules (immatriculation, id_type, marque, modele, couleur, proprietaire_nom, proprietaire_telephone, date_enregistrement) "
            +
            "VALUES (?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";

    @Override
    public void save(Vehicle entity) {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(INSERT_VEHICLE,
                        java.sql.Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, entity.getImmatriculation());
            ps.setInt(2, entity.getIdType());
            ps.setString(3, entity.getMarque());
            ps.setString(4, entity.getModele());
            ps.setString(5, entity.getCouleur());
            ps.setString(6, entity.getProprietaireNom());
            ps.setString(7, entity.getProprietaireTelephone());

            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        entity.setIdVehicule(rs.getInt(1));
                    }
                }
            }
        } catch (Exception e) {
            logger.error("Erreur lors de la sauvegarde du véhicule : {}", entity.getImmatriculation(), e);
            throw new RuntimeException("Erreur base de données : " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Vehicle entity) {
        // Optionnel pour l'instant
    }

    @Override
    public void delete(Vehicle entity) {
    }

    @Override
    public void deleteById(Integer id) {
    }
}