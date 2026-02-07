package com.parking.dao.impl;

import com.parking.dao.interfaces.UserDAO;
import com.parking.model.User;
import com.parking.util.DatabaseConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.Optional;

public class UserDAOImpl implements UserDAO {

    private static final Logger logger = LoggerFactory.getLogger(UserDAOImpl.class);

    private static final String FIND_ALL = "SELECT u.*, r.nom_role FROM utilisateurs u LEFT JOIN roles r ON u.id_role = r.id_role";

    private static final String FIND_BY_IDENTIFIANT = "SELECT u.*, r.nom_role FROM utilisateurs u LEFT JOIN roles r ON u.id_role = r.id_role WHERE u.identifiant = ? AND u.statut = 'ACTIF'";

    private static final String FIND_BY_ID = "SELECT u.*, r.nom_role FROM utilisateurs u LEFT JOIN roles r ON u.id_role = r.id_role WHERE u.id_utilisateur = ?";

    private static final String UPDATE_LAST_LOGIN = "UPDATE utilisateurs SET derniere_connexion = CURRENT_TIMESTAMP WHERE id_utilisateur = ?";

    private static final String DELETE_USER = "DELETE FROM utilisateurs WHERE id_utilisateur = ?";

    private static final String UPDATE_PASSWORD = "UPDATE utilisateurs SET mot_de_passe = ? WHERE id_utilisateur = ?";

    private static final String INSERT_USER = "INSERT INTO utilisateurs (identifiant, mot_de_passe, nom, prenom, email, telephone, id_role, statut, created_by, photo_path) "
            +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String UPDATE_USER = "UPDATE utilisateurs SET nom = ?, prenom = ?, email = ?, telephone = ?, id_role = ?, statut = ?, photo_path = ? "
            +
            "WHERE id_utilisateur = ?";

    @Override
    public Optional<User> findById(Integer id) {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(FIND_BY_ID)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToUser(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Erreur recherche utilisateur par ID : {}", id, e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<User> findByIdentifiant(String identifiant) {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(FIND_BY_IDENTIFIANT)) {

            ps.setString(1, identifiant);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = mapResultSetToUser(rs);
                    logger.debug("Utilisateur trouvé : {}", identifiant);
                    return Optional.of(user);
                }
            }
        } catch (SQLException e) {
            logger.error("Erreur recherche utilisateur par identifiant : {}", identifiant, e);
        }
        return Optional.empty();
    }

    @Override
    public boolean updateLastLogin(int userId) {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(UPDATE_LAST_LOGIN)) {

            ps.setInt(1, userId);
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            logger.error("Erreur mise à jour dernière connexion (userId={})", userId, e);
            return false;
        }
    }

    @Override
    public boolean changePassword(int userId, String newHashedPassword) {
        logger.debug("Tentative changement mot de passe pour ID {}", userId);
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(UPDATE_PASSWORD)) {

            // Check AutoCommit
            if (!conn.getAutoCommit()) {
                logger.warn("Attention: AutoCommit est FALSE pour la connexion !");
            }

            ps.setString(1, newHashedPassword);
            ps.setInt(2, userId);

            int rows = ps.executeUpdate();
            logger.debug("Changement mot de passe : {} lignes modifiées", rows);
            return rows > 0;
        } catch (SQLException e) {
            logger.error("Erreur changement mot de passe (id={})", userId, e);
            return false;
        }
    }

    @Override
    public java.util.List<User> findAll() {
        java.util.List<User> users = new java.util.ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(FIND_ALL);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        } catch (SQLException e) {
            logger.error("Erreur lors de la récupération de tous les utilisateurs", e);
        }
        return users;
    }

    @Override
    public void save(User entity) {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(INSERT_USER, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, entity.getIdentifiant());
            ps.setString(2, entity.getMotDePasse());
            ps.setString(3, entity.getNom());
            ps.setString(4, entity.getPrenom());
            ps.setString(5, entity.getEmail());
            ps.setString(6, entity.getTelephone());
            ps.setInt(7, getRoleIdFromName(entity.getNomRole()));
            ps.setString(8, entity.getStatut());
            ps.setObject(9, entity.getCreatedBy());
            ps.setString(10, entity.getPhotoPath());

            ps.executeUpdate();
            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    entity.setIdUtilisateur(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            logger.error("Erreur lors de la sauvegarde de l'utilisateur", e);
        }
    }

    @Override
    public void update(User entity) {
        logger.debug("Tentative mise à jour utilisateur ID {}", entity.getIdUtilisateur());
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(UPDATE_USER)) {

            if (!conn.getAutoCommit()) {
                logger.warn("Attention: AutoCommit est FALSE pour la connexion !");
            }

            ps.setString(1, entity.getNom());
            ps.setString(2, entity.getPrenom());
            ps.setString(3, entity.getEmail());
            ps.setString(4, entity.getTelephone());
            ps.setInt(5, getRoleIdFromName(entity.getNomRole()));
            ps.setString(6, entity.getStatut());
            ps.setString(7, entity.getPhotoPath());
            ps.setInt(8, entity.getIdUtilisateur());

            int rows = ps.executeUpdate();
            logger.debug("Mise à jour utilisateur : {} lignes modifiées", rows);

            if (rows == 0) {
                logger.warn("Aucune ligne mise à jour pour l'utilisateur ID {}", entity.getIdUtilisateur());
            }
        } catch (SQLException e) {
            logger.error("Erreur lors de la mise à jour de l'utilisateur", e);
        }
    }

    @Override
    public void delete(User entity) {
        deleteById(entity.getIdUtilisateur());
    }

    @Override
    public void deleteById(Integer id) {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(DELETE_USER)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("Erreur lors de la suppression de l'utilisateur ID: {}", id, e);
        }
    }

    private int getRoleIdFromName(String roleName) {
        return switch (roleName) {
            case "ADMINISTRATEUR" -> 1;
            case "CAISSIER" -> 2;
            case "GESTIONNAIRE" -> 3;
            default -> 2; // Default to Caissier
        };
    }

    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        return User.builder()
                .idUtilisateur(rs.getInt("id_utilisateur"))
                .identifiant(rs.getString("identifiant"))
                .motDePasse(rs.getString("mot_de_passe"))
                .nom(rs.getString("nom"))
                .prenom(rs.getString("prenom"))
                .email(rs.getString("email"))
                .telephone(rs.getString("telephone"))
                .nomRole(rs.getString("nom_role"))
                .statut(rs.getString("statut"))
                .photoPath(rs.getString("photo_path"))
                .dateCreation(
                        rs.getTimestamp("date_creation") != null
                                ? rs.getTimestamp("date_creation").toLocalDateTime()
                                : null)
                .derniereConnexion(
                        rs.getTimestamp("derniere_connexion") != null
                                ? rs.getTimestamp("derniere_connexion").toLocalDateTime()
                                : null)
                .createdBy(rs.getObject("created_by") != null ? rs.getInt("created_by") : null)
                .build();
    }
}