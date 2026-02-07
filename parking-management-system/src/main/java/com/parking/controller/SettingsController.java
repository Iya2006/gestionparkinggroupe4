package com.parking.controller;

import com.parking.util.AlertUtil;
import com.parking.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import java.io.File;

public class SettingsController {

    @FXML
    private TextField appNameField;
    @FXML
    private ImageView logoPreview;

    @FXML
    private ComboBox<String> themeCombo;
    @FXML
    private ComboBox<String> langCombo;

    @FXML
    public void initialize() {
        if (!SessionManager.isAdmin()) {
            AlertUtil.showError("Accès refusé : zone administrateur.");
            return;
        }
        loadSettings();
    }

    private void loadSettings() {
        com.parking.util.SettingsManager settings = com.parking.util.SettingsManager.getInstance();

        // Bind fields to settings
        if (appNameField != null) {
            appNameField.setText(settings.getAppName());
        }

        if (themeCombo != null) {
            themeCombo.setItems(FXCollections.observableArrayList("Clair (Défaut)", "Sombre", "Contraste Élevé"));
            themeCombo.setValue(settings.getTheme());
        }

        if (langCombo != null) {
            langCombo.setItems(FXCollections.observableArrayList("Français", "English", "Español"));
            langCombo.setValue(settings.getLanguage());
        }

        // Preview Logo
        if (logoPreview != null && !settings.getAppLogoPath().isEmpty()) {
            try {
                Image image = new Image(new File(settings.getAppLogoPath()).toURI().toString());
                logoPreview.setImage(image);
            } catch (Exception e) {
                // Ignore if file not found
            }
        }
    }

    @FXML
    private void handleChangeLogo() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choisir un logo");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg"));
        File file = fileChooser.showOpenDialog(appNameField.getScene().getWindow());
        if (file != null) {
            try {
                // Copy logic optional here, for now just use path
                String path = file.getAbsolutePath();

                Image image = new Image(file.toURI().toString());
                logoPreview.setImage(image);

                // Update SettingsManager immediately or on save?
                // User requirement: "when I change... directly modifications apply"
                // So we update manager immediately for Logo
                com.parking.util.SettingsManager.getInstance().setAppLogoPath(path);

                AlertUtil.showSuccess("Logo mis à jour !");
            } catch (Exception e) {
                AlertUtil.showError("Impossible de charger l'image.");
            }
        }
    }

    @FXML
    private void handleSaveGeneral() {
        String newName = appNameField.getText();
        com.parking.util.SettingsManager.getInstance().setAppName(newName);
        AlertUtil.showSuccess("Paramètres généraux enregistrés !");
    }

    @FXML
    private void handleSaveDisplay() {
        String theme = themeCombo.getValue();
        String lang = langCombo.getValue();

        com.parking.util.SettingsManager.getInstance().setTheme(theme);
        com.parking.util.SettingsManager.getInstance().setLanguage(lang);

        AlertUtil.showSuccess("Préférences d'affichage mises à jour !");
    }
}
