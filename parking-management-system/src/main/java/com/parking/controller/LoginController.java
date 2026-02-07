package com.parking.controller;

import com.parking.model.User;
import com.parking.service.AuthService;
import com.parking.util.AlertUtil;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Contrôleur de l'écran de connexion
 */
public class LoginController {

    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);

    @FXML
    private TextField identifiantField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Button loginButton;
    @FXML
    private HBox loadingBox;

    @FXML
    public void initialize() {
        // Initialisation standard
    }

    private final AuthService authService = new AuthService();

    /**
     * Action du bouton de connexion
     */
    @FXML
    private void handleLogin() {
        String identifiant = identifiantField.getText().trim();
        String password = passwordField.getText();

        // Validation basique
        if (identifiant.isEmpty() || password.isEmpty()) {
            shakeField(identifiant.isEmpty() ? identifiantField : passwordField);
            AlertUtil.showError("Veuillez remplir tous les champs.");
            return;
        }

        // Désactiver le bouton et montrer le loading
        setLoadingState(true);

        // Traitement asynchrone pour une meilleure UX
        Platform.runLater(() -> {
            User user = authService.login(identifiant, password);

            Platform.runLater(() -> {
                setLoadingState(false);

                if (user != null) {
                    logger.info("Connexion réussie - Redirection vers le dashboard dynamique pour rôle : {}",
                            user.getNomRoleAffiche());
                    loadMainDashboard();
                } else {
                    shakeField(passwordField);
                    AlertUtil.showError("Identifiant ou mot de passe incorrect.");
                    passwordField.clear();
                }
            });
        });
    }

    /**
     * Charge le dashboard principal commun (base_dashboard.fxml)
     * Le menu s'adapte automatiquement au rôle grâce à BaseDashboardController
     */
    private void loadMainDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/base_dashboard.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) loginButton.getScene().getWindow();
            Scene scene = new Scene(root);

            // Chargement du CSS principal du dashboard
            String css = getClass().getResource("/css/dashboard.css").toExternalForm();
            scene.getStylesheets().add(css);

            stage.setScene(scene);
            stage.setTitle("Parking Management System");

            // S'assurer que la fenêtre est redimensionnable pour le dashboard
            stage.setResizable(true);
            stage.setMaximized(true);
            stage.centerOnScreen();
            stage.show();

            logger.info("Dashboard principal chargé avec succès");

        } catch (Exception e) { // <-- TRÈS IMPORTANT
            e.printStackTrace(); // <-- OBLIGATOIRE
            logger.error("Erreur critique lors du chargement du dashboard principal", e);

            AlertUtil.showError(
                    "ERREUR RÉELLE :\n" + e.getClass().getName() + "\n" + e.getMessage());
        }

    }

    /**
     * Active/désactive l'état de chargement
     */
    private void setLoadingState(boolean loading) {
        loginButton.setDisable(loading);
        loadingBox.setVisible(loading);
        loginButton.setText(loading ? "Connexion..." : "Se connecter");
    }

    /**
     * Effet de secousse sur un champ en erreur
     */
    private void shakeField(Control field) {
        Timeline timeline = new Timeline(
                new KeyFrame(Duration.millis(0), e -> field.setTranslateX(0)),
                new KeyFrame(Duration.millis(100), e -> field.setTranslateX(10)),
                new KeyFrame(Duration.millis(200), e -> field.setTranslateX(-10)),
                new KeyFrame(Duration.millis(300), e -> field.setTranslateX(10)),
                new KeyFrame(Duration.millis(400), e -> field.setTranslateX(-10)),
                new KeyFrame(Duration.millis(500), e -> field.setTranslateX(0)));
        timeline.play();
    }
}