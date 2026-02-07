package com.parking.dao.impl;

import com.parking.dao.interfaces.ParkingSessionDAO;
import com.parking.model.ParkingSession;
import com.parking.model.ParkingSpot;
import com.parking.model.Vehicle;
import com.parking.util.DatabaseConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.Optional;

public class ParkingSessionDAOImpl implements ParkingSessionDAO {

    private static final Logger logger = LoggerFactory.getLogger(ParkingSessionDAOImpl.class);

    private static final String START_SESSION = "INSERT INTO stationnements (id_vehicule, id_place, heure_entree, id_agent_entree, statut) "
            +
            "VALUES (?, ?, CURRENT_TIMESTAMP, ?, 'EN_COURS')";

    private static final String FIND_ACTIVE_BY_PLATE = "SELECT s.*, v.*, tv.nom_type as vehicle_type_name, p.numero_place, z.nom_zone "
            +
            "FROM stationnements s " +
            "JOIN vehicules v ON s.id_vehicule = v.id_vehicule " +
            "JOIN types_vehicules tv ON v.id_type = tv.id_type " +
            "JOIN places_parking p ON s.id_place = p.id_place " +
            "LEFT JOIN zones_parking z ON p.id_zone = z.id_zone " +
            "WHERE REPLACE(REPLACE(UPPER(v.immatriculation), '-', ''), ' ', '') = ? AND s.statut = 'EN_COURS'";

    @Override
    public boolean startSession(ParkingSession session) {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(START_SESSION, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, session.getIdVehicule());
            ps.setInt(2, session.getIdPlace());
            ps.setInt(3, session.getIdAgentEntree());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        session.setIdStationnement(rs.getInt(1));
                    }
                }
                // Trigger BD mettra à jour le statut de la place en OCCUPEE
                return true;
            }
        } catch (SQLException e) {
            logger.error("Erreur lors du démarrage de session pour véhicule ID {}", session.getIdVehicule(), e);
        }
        return false;
    }

    @Override
    public boolean endSession(int idStationnement, int idAgentSortie) {
        Connection conn = null;
        PreparedStatement psSelect = null;
        PreparedStatement psUpdateSession = null;
        PreparedStatement psUpdateSpot = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Transaction

            logger.info("Tentative clôture session ID: {}", idStationnement);

            // 1. Récupérer la place concernée
            String selectSql = "SELECT id_place FROM stationnements WHERE id_stationnement = ?";
            psSelect = conn.prepareStatement(selectSql);
            psSelect.setInt(1, idStationnement);
            ResultSet rs = psSelect.executeQuery();

            int idPlace = 0;
            if (rs.next()) {
                idPlace = rs.getInt("id_place");
                logger.info("Place associée trouvée: ID {}", idPlace);
            } else {
                logger.warn("Aucune place trouvée pour session ID {}", idStationnement);
            }

            // 2. Mettre à jour la session
            String updateSessionSql = "UPDATE stationnements SET heure_sortie = CURRENT_TIMESTAMP, " +
                    "id_agent_sortie = ?, statut = 'TERMINE' WHERE id_stationnement = ?";
            psUpdateSession = conn.prepareStatement(updateSessionSql);
            psUpdateSession.setInt(1, idAgentSortie);
            psUpdateSession.setInt(2, idStationnement);
            int rowsUpdated = psUpdateSession.executeUpdate();

            if (rowsUpdated == 0) {
                logger.error("Aucune ligne mise à jour pour session ID {}", idStationnement);
                conn.rollback();
                return false;
            }
            logger.info("Session mise à jour avec succès (lignes: {})", rowsUpdated);

            // 3. Libérer la place
            if (idPlace > 0) {
                String updateSpotSql = "UPDATE places_parking SET statut = 'LIBRE' WHERE id_place = ?";
                psUpdateSpot = conn.prepareStatement(updateSpotSql);
                psUpdateSpot.setInt(1, idPlace);
                psUpdateSpot.executeUpdate();
                logger.info("Place libérée avec succès");
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            logger.error("Erreur clôture session {}", idStationnement, e);
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    logger.error("Erreur rollback", ex);
                }
            }
        } finally {
            // Fermeture resources manuelle
            try {
                if (psUpdateSpot != null)
                    psUpdateSpot.close();
                if (psUpdateSession != null)
                    psUpdateSession.close();
                if (psSelect != null)
                    psSelect.close();
                if (conn != null)
                    conn.close();
            } catch (SQLException e) {
                logger.error("Erreur fermeture ressources", e);
            }
        }
        return false;
    }

    @Override
    public Optional<ParkingSession> findActiveByPlate(String immatriculation) {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(FIND_ACTIVE_BY_PLATE)) {

            // Nettoyer l'entrée utilisateur : Majuscules, sans espaces, sans tirets
            String cleanedPlate = immatriculation.toUpperCase()
                    .replace("-", "")
                    .replace(" ", "")
                    .trim();

            logger.debug("Recherche véhicule: Original='{}' -> Nettoyé='{}'", immatriculation, cleanedPlate);

            ps.setString(1, cleanedPlate);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ParkingSession session = mapResultSetToSession(rs);
                    return Optional.of(session);
                }
            }
        } catch (Exception e) {
            logger.error("Erreur recherche session active par plaque : {}", immatriculation, e);
        }
        return Optional.empty();
    }

    public java.util.List<ParkingSession> findAllActiveSessions() {
        java.util.List<ParkingSession> sessions = new java.util.ArrayList<>();
        String sql = "SELECT s.*, v.*, tv.nom_type as vehicle_type_name, p.numero_place, z.nom_zone " +
                "FROM stationnements s " +
                "JOIN vehicules v ON s.id_vehicule = v.id_vehicule " +
                "JOIN types_vehicules tv ON v.id_type = tv.id_type " +
                "JOIN places_parking p ON s.id_place = p.id_place " +
                "LEFT JOIN zones_parking z ON p.id_zone = z.id_zone " +
                "WHERE s.statut = 'EN_COURS' " +
                "ORDER BY s.heure_entree DESC";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                sessions.add(mapResultSetToSession(rs));
            }
        } catch (SQLException e) {
            logger.error("Erreur chargement sessions actives", e);
        }
        return sessions;
    }

    private ParkingSession mapResultSetToSession(ResultSet rs) throws SQLException {
        Vehicle vehicule = Vehicle.builder()
                .idVehicule(rs.getInt("id_vehicule"))
                .immatriculation(rs.getString("immatriculation"))
                .idType(rs.getInt("id_type"))
                .marque(rs.getString("marque"))
                .modele(rs.getString("modele"))
                .couleur(rs.getString("couleur"))
                .proprietaireNom(rs.getString("proprietaire_nom"))
                .proprietaireTelephone(rs.getString("proprietaire_telephone"))
                .type(com.parking.model.VehicleType.builder()
                        .idType(rs.getInt("id_type"))
                        .nomType(rs.getString("vehicle_type_name"))
                        .build())
                .build();

        ParkingSpot place = ParkingSpot.builder()
                .idPlace(rs.getInt("id_place"))
                .numeroPlace(rs.getString("numero_place"))
                .idZone(rs.getObject("id_zone") != null ? rs.getInt("id_zone") : null)
                .nomZone(rs.getString("nom_zone"))
                .build();

        return ParkingSession.builder()
                .idStationnement(rs.getInt("id_stationnement"))
                .idVehicule(rs.getInt("id_vehicule"))
                .vehicule(vehicule)
                .idPlace(rs.getInt("id_place"))
                .place(place)
                .heureEntree(rs.getTimestamp("heure_entree").toLocalDateTime())
                .heureSortie(rs.getTimestamp("heure_sortie") != null ? rs.getTimestamp("heure_sortie").toLocalDateTime()
                        : null)
                .dureeMinutes(rs.getObject("duree_minutes") != null ? rs.getInt("duree_minutes") : null)
                .idAgentEntree(rs.getInt("id_agent_entree"))
                .idAgentSortie(rs.getObject("id_agent_sortie") != null ? rs.getInt("id_agent_sortie") : null)
                .statut(rs.getString("statut"))
                .build();
    }

    // Méthodes GenericDAO
    @Override
    public Optional<ParkingSession> findById(Integer id) {
        logger.info("🔍 Recherche session par ID pour confirmation: {}", id);

        // Requête explicite pour éviter les conflits de colonnes et les problèmes de
        // mapping
        String sql = "SELECT s.id_stationnement, s.heure_entree, s.heure_sortie, s.duree_minutes, s.statut, s.id_agent_entree, s.id_agent_sortie, "
                +
                "s.id_vehicule, s.id_place, " +
                "v.immatriculation, v.marque, v.modele, v.couleur, v.proprietaire_nom, v.proprietaire_telephone, v.id_type, "
                +
                "tv.nom_type as vehicle_type_name, " +
                "p.numero_place, p.id_zone, " +
                "z.nom_zone " +
                "FROM stationnements s " +
                "LEFT JOIN vehicules v ON s.id_vehicule = v.id_vehicule " +
                "LEFT JOIN types_vehicules tv ON v.id_type = tv.id_type " +
                "LEFT JOIN places_parking p ON s.id_place = p.id_place " +
                "LEFT JOIN zones_parking z ON p.id_zone = z.id_zone " +
                "WHERE s.id_stationnement = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    logger.info("✅ Session trouvée (ID: {})", id);
                    return Optional.of(mapResultSetToSession(rs));
                } else {
                    logger.warn("⚠️ Aucune session trouvée avec l'ID: {}", id);
                }
            }
        } catch (SQLException e) {
            logger.error("❌ Erreur SQL lors de la récupération de la session ID: {} - {}", id, e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            logger.error("❌ Erreur inattendue (Mapping?) ID: {} - {}", id, e.getMessage());
            e.printStackTrace();
        }

        return Optional.empty();
    }

    @Override
    public java.util.List<ParkingSession> findAll() {
        return java.util.List.of();
    }

    @Override
    public void save(ParkingSession entity) {
    }

    @Override
    public void update(ParkingSession entity) {
    }

    @Override
    public void delete(ParkingSession entity) {
    }

    @Override
    public void deleteById(Integer id) {
    }

    @Override
    public Optional<ParkingSession> findActiveByVehicle(int idVehicule) {
        return Optional.empty();
    }

    private static final String FIND_FINISHED_BY_DATE = "SELECT s.*, v.*, tv.nom_type as vehicle_type_name, p.numero_place, z.nom_zone "
            + "FROM stationnements s "
            + "JOIN vehicules v ON s.id_vehicule = v.id_vehicule "
            + "JOIN types_vehicules tv ON v.id_type = tv.id_type "
            + "JOIN places_parking p ON s.id_place = p.id_place "
            + "LEFT JOIN zones_parking z ON p.id_zone = z.id_zone "
            + "WHERE DATE(heure_sortie) = ? AND s.statut = 'TERMINE'";

    public java.util.List<ParkingSession> findFinishedSessionsByDate(java.time.LocalDate date) {
        java.util.List<ParkingSession> sessions = new java.util.ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(FIND_FINISHED_BY_DATE)) {

            ps.setDate(1, java.sql.Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    sessions.add(mapResultSetToSession(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Erreur recherche sessions terminées pour date {}", date, e);
        }
        return sessions;
    }

    private static final String FIND_SESSIONS_BY_RANGE = "SELECT s.*, v.*, tv.nom_type as vehicle_type_name, p.numero_place, p.id_zone, z.nom_zone "
            + "FROM stationnements s "
            + "JOIN vehicules v ON s.id_vehicule = v.id_vehicule "
            + "JOIN types_vehicules tv ON v.id_type = tv.id_type "
            + "JOIN places_parking p ON s.id_place = p.id_place "
            + "LEFT JOIN zones_parking z ON p.id_zone = z.id_zone "
            + "WHERE (s.heure_entree BETWEEN ? AND ?) "
            + "OR (s.heure_sortie IS NOT NULL AND s.heure_sortie BETWEEN ? AND ?) "
            + "ORDER BY s.heure_entree DESC";

    public java.util.List<ParkingSession> findSessionsByDateRange(java.time.LocalDate startDate,
            java.time.LocalDate endDate) {
        java.util.List<ParkingSession> sessions = new java.util.ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(FIND_SESSIONS_BY_RANGE)) {

            // Convertir LocalDate en Timestamp début et fin de journée
            java.time.LocalDateTime startOfDay = startDate.atStartOfDay();
            java.time.LocalDateTime endOfDay = endDate.atTime(java.time.LocalTime.MAX);
            java.sql.Timestamp startTs = java.sql.Timestamp.valueOf(startOfDay);
            java.sql.Timestamp endTs = java.sql.Timestamp.valueOf(endOfDay);

            ps.setTimestamp(1, startTs);
            ps.setTimestamp(2, endTs);
            ps.setTimestamp(3, startTs);
            ps.setTimestamp(4, endTs);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    sessions.add(mapResultSetToSession(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Erreur recherche sessions par période {} - {}", startDate, endDate, e);
        }
        return sessions;
    }
}