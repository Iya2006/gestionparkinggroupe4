package com.parking.util;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import java.io.*;
import java.util.Properties;

/**
 * Gestionnaire de configuration global (Singleton)
 * Gère la persistance des préférences utilisateur via un fichier properties
 */
public class SettingsManager {

    private static final SettingsManager INSTANCE = new SettingsManager();
    private static final String CONFIG_FILE = "app_settings.properties";

    private final Properties properties = new Properties();

    // Observable properties for real-time UI updates
    private final StringProperty appName = new SimpleStringProperty("Parking Management System");
    private final StringProperty appLogoPath = new SimpleStringProperty("");
    private final StringProperty theme = new SimpleStringProperty("Clair (Défaut)");
    private final StringProperty language = new SimpleStringProperty("Français");

    private SettingsManager() {
        loadSettings();
    }

    public static SettingsManager getInstance() {
        return INSTANCE;
    }

    private void loadSettings() {
        File file = new File(CONFIG_FILE);
        if (file.exists()) {
            try (FileInputStream in = new FileInputStream(file)) {
                properties.load(in);
                appName.set(properties.getProperty("app.name", "Parking Management System"));
                appLogoPath.set(properties.getProperty("app.logo.path", ""));
                theme.set(properties.getProperty("app.theme", "Clair (Défaut)"));
                language.set(properties.getProperty("app.language", "Français"));
            } catch (IOException e) {
                System.err.println("Erreur chargement config: " + e.getMessage());
            }
        }
    }

    public void saveSettings() {
        properties.setProperty("app.name", appName.get());
        properties.setProperty("app.logo.path", appLogoPath.get());
        properties.setProperty("app.theme", theme.get());
        properties.setProperty("app.language", language.get());

        try (FileOutputStream out = new FileOutputStream(CONFIG_FILE)) {
            properties.store(out, "Parking Management System Configuration");
        } catch (IOException e) {
            System.err.println("Erreur sauvegarde config: " + e.getMessage());
        }
    }

    // ================= GETTERS / SETTERS =================

    public String getAppName() {
        return appName.get();
    }

    public void setAppName(String name) {
        this.appName.set(name);
        saveSettings();
    }

    public StringProperty appNameProperty() {
        return appName;
    }

    public String getAppLogoPath() {
        return appLogoPath.get();
    }

    public void setAppLogoPath(String path) {
        this.appLogoPath.set(path);
        saveSettings();
    }

    public StringProperty appLogoPathProperty() {
        return appLogoPath;
    }

    public String getTheme() {
        return theme.get();
    }

    public void setTheme(String themeName) {
        this.theme.set(themeName);
        saveSettings();
    }

    public StringProperty themeProperty() {
        return theme;
    }

    public String getLanguage() {
        return language.get();
    }

    public void setLanguage(String lang) {
        this.language.set(lang);
        saveSettings();
    }

    public StringProperty languageProperty() {
        return language;
    }
}
