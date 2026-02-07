package com.parking.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Gestionnaire de connexion à la base de données MySQL
 * Pattern Singleton pour garantir une seule instance
 * 
 * @author Parking Management System
 * @version 1.0.0
 */
public class DatabaseConnection {
    
    private static final Logger logger = LoggerFactory.getLogger(DatabaseConnection.class);
    private static DatabaseConnection instance;
    private final Properties properties;
    private Connection connection;
    
    // Paramètres de connexion
    private String url;
    private String username;
    private String password;
    private String driver;
    
    /**
     * Constructeur privé (Singleton)
     */
    private DatabaseConnection() {
        properties = new Properties();
        loadProperties();
        loadDriver();
    }
    
    /**
     * Obtenir l'instance unique de DatabaseConnection
     * 
     * @return instance unique
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }
    
    /**
     * Charge les propriétés depuis database.properties
     */
    private void loadProperties() {
        try (InputStream input = getClass().getClassLoader()
                .getResourceAsStream("database.properties")) {
            
            if (input == null) {
                logger.error("Impossible de trouver database.properties");
                throw new RuntimeException("Fichier database.properties introuvable");
            }
            
            properties.load(input);
            
            url = properties.getProperty("db.url");
            username = properties.getProperty("db.username");
            password = properties.getProperty("db.password");
            driver = properties.getProperty("db.driver");
            
            logger.info("Propriétés de base de données chargées avec succès");
            
        } catch (IOException e) {
            logger.error("Erreur lors du chargement des propriétés: {}", e.getMessage());
            throw new RuntimeException("Erreur de chargement de la configuration", e);
        }
    }
    
    /**
     * Charge le driver MySQL
     */
    private void loadDriver() {
        try {
            Class.forName(driver);
            logger.info("Driver MySQL chargé avec succès: {}", driver);
        } catch (ClassNotFoundException e) {
            logger.error("Driver MySQL introuvable: {}", e.getMessage());
            throw new RuntimeException("Driver MySQL non trouvé", e);
        }
    }
    
    /**
     * Obtenir une connexion à la base de données
     * 
     * @return connexion active
     * @throws SQLException si erreur de connexion
     */
    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                connection = DriverManager.getConnection(url, username, password);
                logger.info("Connexion à la base de données établie avec succès");
                
                // Configuration de la connexion
                connection.setAutoCommit(true);
                connection.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
                
            } catch (SQLException e) {
                logger.error("Erreur lors de la connexion à la base de données: {}", e.getMessage());
                throw new SQLException("Impossible de se connecter à la base de données", e);
            }
        }
        return connection;
    }
    
    /**
     * Obtenir une nouvelle connexion (pour les opérations parallèles)
     * 
     * @return nouvelle connexion
     * @throws SQLException si erreur de connexion
     */
    public Connection getNewConnection() throws SQLException {
        try {
            Connection newConnection = DriverManager.getConnection(url, username, password);
            newConnection.setAutoCommit(true);
            newConnection.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            logger.debug("Nouvelle connexion créée");
            return newConnection;
        } catch (SQLException e) {
            logger.error("Erreur lors de la création d'une nouvelle connexion: {}", e.getMessage());
            throw new SQLException("Impossible de créer une nouvelle connexion", e);
        }
    }
    
    /**
     * Fermer la connexion principale
     */
    public void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                    logger.info("Connexion à la base de données fermée");
                }
            } catch (SQLException e) {
                logger.error("Erreur lors de la fermeture de la connexion: {}", e.getMessage());
            }
        }
    }
    
    /**
     * Fermer une connexion spécifique
     * 
     * @param conn connexion à fermer
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                    logger.debug("Connexion fermée");
                }
            } catch (SQLException e) {
                logger.error("Erreur lors de la fermeture de la connexion: {}", e.getMessage());
            }
        }
    }
    
    /**
     * Tester la connexion à la base de données
     * 
     * @return true si la connexion fonctionne
     */
    public boolean testConnection() {
        try (Connection testConn = getNewConnection()) {
            boolean isValid = testConn.isValid(5);
            if (isValid) {
                logger.info("Test de connexion réussi");
            } else {
                logger.warn("Test de connexion échoué");
            }
            return isValid;
        } catch (SQLException e) {
            logger.error("Erreur lors du test de connexion: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Obtenir une propriété de configuration
     * 
     * @param key clé de la propriété
     * @return valeur de la propriété
     */
    public String getProperty(String key) {
        return properties.getProperty(key);
    }
    
    /**
     * Obtenir une propriété avec valeur par défaut
     * 
     * @param key clé de la propriété
     * @param defaultValue valeur par défaut
     * @return valeur de la propriété ou valeur par défaut
     */
    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }
    
    /**
     * Obtenir l'URL de la base de données
     * 
     * @return URL
     */
    public String getUrl() {
        return url;
    }
    
    /**
     * Obtenir le nom d'utilisateur
     * 
     * @return username
     */
    public String getUsername() {
        return username;
    }
    
    /**
     * Vérifier si la connexion est active
     * 
     * @return true si active
     */
    public boolean isConnected() {
        try {
            return connection != null && !connection.isClosed() && connection.isValid(2);
        } catch (SQLException e) {
            return false;
        }
    }
    
    /**
     * Réinitialiser la connexion
     */
    public void resetConnection() {
        closeConnection();
        try {
            connection = getConnection();
            logger.info("Connexion réinitialisée avec succès");
        } catch (SQLException e) {
            logger.error("Erreur lors de la réinitialisation de la connexion: {}", e.getMessage());
        }
    }
    
    /**
     * Obtenir des informations sur la base de données
     * 
     * @return informations formatées
     */
    public String getDatabaseInfo() {
        try (Connection conn = getNewConnection()) {
            return String.format(
                "Base de données: %s\n" +
                "Utilisateur: %s\n" +
                "Driver: %s\n" +
                "Version: %s",
                conn.getCatalog(),
                username,
                conn.getMetaData().getDriverName(),
                conn.getMetaData().getDriverVersion()
            );
        } catch (SQLException e) {
            logger.error("Erreur lors de la récupération des informations: {}", e.getMessage());
            return "Informations non disponibles";
        }
    }
}