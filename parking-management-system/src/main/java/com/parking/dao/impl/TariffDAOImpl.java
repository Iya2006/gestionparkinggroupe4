package com.parking.dao.impl;

import com.parking.dao.interfaces.TariffDAO;
import com.parking.model.Tariff;
import com.parking.util.DatabaseConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TariffDAOImpl implements TariffDAO {

    private static final Logger logger = LoggerFactory.getLogger(TariffDAOImpl.class);

    private static final String FIND_ALL = "SELECT t.*, tv.nom_type FROM tarifs t JOIN types_vehicules tv ON t.id_type_vehicule = tv.id_type ORDER BY t.actif DESC, t.nom_tarif ASC";

    private static final String INSERT_TARIFF = "INSERT INTO tarifs (nom_tarif, id_type_vehicule, type_tarif, montant, duree_minutes, date_debut, date_fin, actif) "
            +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String UPDATE_TARIFF = "UPDATE tarifs SET nom_tarif = ?, id_type_vehicule = ?, type_tarif = ?, montant = ?, duree_minutes = ?, date_debut = ?, date_fin = ?, actif = ? "
            +
            "WHERE id_tarif = ?";

    private static final String FIND_ACTIVE_BY_TYPE = "SELECT * FROM tarifs WHERE id_type_vehicule = ? AND actif = TRUE AND (date_fin IS NULL OR date_fin >= CURDATE())";

    private static final String FIND_BEST_FOR_DURATION = "SELECT * FROM tarifs " +
            "WHERE id_type_vehicule = ? AND actif = TRUE " +
            "AND (date_fin IS NULL OR date_fin >= CURDATE()) " +
            "ORDER BY " +
            "CASE " +
            "  WHEN type_tarif = 'FORFAIT_JOUR' AND duree_minutes >= 1440 THEN 1 " +
            "  WHEN type_tarif = 'HORAIRE' THEN 2 " +
            "  ELSE 3 " +
            "END, montant ASC " +
            "LIMIT 1";

    @Override
    public List<Tariff> findActiveByVehicleType(int idTypeVehicule) {
        List<Tariff> tarifs = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(FIND_ACTIVE_BY_TYPE)) {

            ps.setInt(1, idTypeVehicule);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tarifs.add(mapResultSetToTariff(rs));
                }
            }
        } catch (Exception e) {
            logger.error("Erreur chargement tarifs pour type véhicule {}", idTypeVehicule, e);
        }
        return tarifs;
    }

    @Override
    public Optional<Tariff> findBestTariff(int idTypeVehicule, int dureeMinutes) {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(FIND_BEST_FOR_DURATION)) {

            ps.setInt(1, idTypeVehicule);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToTariff(rs));
                }
            }
        } catch (Exception e) {
            logger.error("Erreur recherche meilleur tarif", e);
        }
        return Optional.empty();
    }

    private Tariff mapResultSetToTariff(ResultSet rs) throws Exception {
        Tariff tariff = Tariff.builder()
                .idTarif(rs.getInt("id_tarif"))
                .nomTarif(rs.getString("nom_tarif"))
                .idTypeVehicule(rs.getInt("id_type_vehicule"))
                .typeTarif(rs.getString("type_tarif"))
                .montant(rs.getBigDecimal("montant"))
                .dureeMinutes(rs.getObject("duree_minutes") != null ? rs.getInt("duree_minutes") : null)
                .dateDebut(rs.getDate("date_debut").toLocalDate())
                .dateFin(rs.getObject("date_fin") != null ? rs.getDate("date_fin").toLocalDate() : null)
                .actif(rs.getBoolean("actif"))
                .build();

        // Essayer de charger le nom du type si la colonne existe dans le ResultSet
        try {
            String nomType = rs.getString("nom_type");
            if (nomType != null) {
                tariff.setTypeVehicule(com.parking.model.VehicleType.builder()
                        .idType(tariff.getIdTypeVehicule())
                        .nomType(nomType)
                        .build());
            }
        } catch (java.sql.SQLException e) {
            // La colonne nom_type n'est peut-être pas présente dans toutes les requêtes
        }

        return tariff;
    }

    // Méthodes GenericDAO
    @Override
    public List<Tariff> findAll() {
        List<Tariff> tarifs = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(FIND_ALL);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                tarifs.add(mapResultSetToTariff(rs));
            }
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération de tous les tarifs", e);
        }
        return tarifs;
    }

    @Override
    public void save(Tariff entity) {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(INSERT_TARIFF, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, entity.getNomTarif());
            ps.setInt(2, entity.getIdTypeVehicule());
            ps.setString(3, entity.getTypeTarif());
            ps.setBigDecimal(4, entity.getMontant());
            ps.setObject(5, entity.getDureeMinutes());
            ps.setDate(6, java.sql.Date.valueOf(entity.getDateDebut()));
            ps.setDate(7, entity.getDateFin() != null ? java.sql.Date.valueOf(entity.getDateFin()) : null);
            ps.setBoolean(8, entity.isActif());
            ps.executeUpdate();
            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    entity.setIdTarif(generatedKeys.getInt(1));
                }
            }
        } catch (Exception e) {
            logger.error("Erreur lors de la sauvegarde du tarif", e);
        }
    }

    @Override
    public void update(Tariff entity) {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(UPDATE_TARIFF)) {
            ps.setString(1, entity.getNomTarif());
            ps.setInt(2, entity.getIdTypeVehicule());
            ps.setString(3, entity.getTypeTarif());
            ps.setBigDecimal(4, entity.getMontant());
            ps.setObject(5, entity.getDureeMinutes());
            ps.setDate(6, java.sql.Date.valueOf(entity.getDateDebut()));
            ps.setDate(7, entity.getDateFin() != null ? java.sql.Date.valueOf(entity.getDateFin()) : null);
            ps.setBoolean(8, entity.isActif());
            ps.setInt(9, entity.getIdTarif());
            ps.executeUpdate();
        } catch (Exception e) {
            logger.error("Erreur lors de la mise à jour du tarif", e);
        }
    }

    @Override
    public Optional<Tariff> findById(Integer id) {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement("SELECT * FROM tarifs WHERE id_tarif = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToTariff(rs));
                }
            }
        } catch (Exception e) {
            logger.error("Erreur lors de la recherche du tarif par ID: {}", id, e);
        }
        return Optional.empty();
    }

    @Override
    public void delete(Tariff entity) {
        if (entity != null && entity.getIdTarif() != null) {
            deleteById(entity.getIdTarif());
        }
    }

    @Override
    public void deleteById(Integer id) {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement("DELETE FROM tarifs WHERE id_tarif = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception e) {
            logger.error("Erreur lors de la suppression du tarif ID: {}", id, e);
        }
    }
}