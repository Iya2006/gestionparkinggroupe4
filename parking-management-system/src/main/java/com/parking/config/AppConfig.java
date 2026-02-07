package com.parking.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Gestionnaire de configuration de l'application
 * Charge et fournit l'accès aux propriétés de configuration
 * Pattern Singleton
 * 
 * @author Groupe 4
 * @version 1.0.0
 */
public class AppConfig {
    
    private static final Logger logger = LoggerFactory.getLogger(AppConfig.class);
    private static final Properties properties = new Properties();
    private static boolean loaded = false;
    
    // Empêcher l'instanciation
    private AppConfig() {}
    
    static {
        loadProperties();
    }
    
    /**
     * Charge le fichier de configuration
     */
    private static void loadProperties() {
        if (loaded) {
            return;
        }
        
        try (InputStream input = AppConfig.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            
            if (input == null) {
                logger.error("Fichier config.properties introuvable");
                throw new RuntimeException("Impossible de charger la configuration");
            }
            
            properties.load(input);
            loaded = true;
            logger.info("Configuration chargée avec succès");
            
        } catch (IOException e) {
            logger.error("Erreur lors du chargement de la configuration", e);
            throw new RuntimeException("Erreur lors du chargement de la configuration", e);
        }
    }
    
    /**
     * Récupère une propriété sous forme de String
     * 
     * @param key Clé de la propriété
     * @return Valeur de la propriété ou null si non trouvée
     */
    public static String getProperty(String key) {
        return properties.getProperty(key);
    }
    
    /**
     * Récupère une propriété avec une valeur par défaut
     * 
     * @param key Clé de la propriété
     * @param defaultValue Valeur par défaut
     * @return Valeur de la propriété ou la valeur par défaut
     */
    public static String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }
    
    /**
     * Récupère une propriété sous forme d'entier
     * 
     * @param key Clé de la propriété
     * @return Valeur entière ou 0 si erreur
     */
    public static int getIntProperty(String key) {
        try {
            String value = properties.getProperty(key);
            return value != null ? Integer.parseInt(value) : 0;
        } catch (NumberFormatException e) {
            logger.warn("Erreur de conversion en entier pour la clé: {}", key);
            return 0;
        }
    }
    
    /**
     * Récupère une propriété sous forme d'entier avec valeur par défaut
     * 
     * @param key Clé de la propriété
     * @param defaultValue Valeur par défaut
     * @return Valeur entière ou la valeur par défaut
     */
    public static int getIntProperty(String key, int defaultValue) {
        try {
            String value = properties.getProperty(key);
            return value != null ? Integer.parseInt(value) : defaultValue;
        } catch (NumberFormatException e) {
            logger.warn("Erreur de conversion en entier pour la clé: {}", key);
            return defaultValue;
        }
    }
    
    /**
     * Récupère une propriété sous forme de boolean
     * 
     * @param key Clé de la propriété
     * @return Valeur boolean ou false si erreur
     */
    public static boolean getBooleanProperty(String key) {
        String value = properties.getProperty(key);
        return value != null && Boolean.parseBoolean(value);
    }
    
    /**
     * Récupère une propriété sous forme de boolean avec valeur par défaut
     * 
     * @param key Clé de la propriété
     * @param defaultValue Valeur par défaut
     * @return Valeur boolean ou la valeur par défaut
     */
    public static boolean getBooleanProperty(String key, boolean defaultValue) {
        String value = properties.getProperty(key);
        return value != null ? Boolean.parseBoolean(value) : defaultValue;
    }
    
    // ===== Méthodes utilitaires pour accès rapide aux configs communes =====
    
    public static String getDatabaseUrl() {
        return getProperty("db.url");
    }
    
    public static String getDatabaseUsername() {
        return getProperty("db.username");
    }
    
    public static String getDatabasePassword() {
        return getProperty("db.password");
    }
    
    public static String getDatabaseDriver() {
        return getProperty("db.driver");
    }
    
    public static int getConnectionPoolMinSize() {
        return getIntProperty("db.pool.minSize", 5);
    }
    
    public static int getConnectionPoolMaxSize() {
        return getIntProperty("db.pool.maxSize", 20);
    }
    
    public static String getAppName() {
        return getProperty("app.name", "Parking Management System");
    }
    
    public static String getAppVersion() {
        return getProperty("app.version", "1.0.0");
    }
    
    public static String getCurrency() {
        return getProperty("app.currency", "GNF");
    }
    
    public static int getGracePeriodMinutes() {
        return getIntProperty("app.grace.period.minutes", 15);
    }
    
    public static int getAutoRefreshSeconds() {
        return getIntProperty("app.auto.refresh.seconds", 30);
    }
    
    public static int getBcryptRounds() {
        return getIntProperty("security.bcrypt.rounds", 10);
    }
    
    public static int getSessionTimeoutMinutes() {
        return getIntProperty("security.session.timeout.minutes", 480);
    }
    
    /**
     * Affiche toutes les propriétés chargées (pour debug)
     */
    public static void printAllProperties() {
        logger.info("=== Configuration Application ===");
        properties.forEach((key, value) -> {
            // Masquer les mots de passe
            if (key.toString().toLowerCase().contains("password")) {
                logger.info("{} = ********", key);
            } else {
                logger.info("{} = {}", key, value);
            }
        });
        logger.info("================================");
    }
}