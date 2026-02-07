package com.parking;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.parking.util.DatabaseConnection;
import com.parking.util.DatabaseInitializer;
import com.parking.config.AppConfig;

/**
 * Classe principale de l'application Parking Management System
 * Point d'entrée JavaFX
 * 
 * @author Groupe 4
 * @version 1.0.0
 */
public class Main extends Application {

    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    @Override
    public void start(Stage primaryStage) {
        try {
            logger.info("========================================");
            logger.info("Démarrage de l'application Parking Management System");
            logger.info("Version: {}", AppConfig.getProperty("app.version"));
            logger.info("========================================");

            // Vérification de la connexion à la base de données
            if (!DatabaseConnection.testConnection()) {
                logger.error("Impossible de se connecter à la base de données");
                showDatabaseError();
                return;
            }
            logger.info("Connexion à la base de données établie avec succès");
            // Initialisation du schéma et des utilisateurs
            DatabaseInitializer.initializeSchema();
            DatabaseInitializer.initializeDefaultUsers();

            // Chargement de l'écran de connexion
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            Parent root = loader.load();

            // Configuration de la scène
            Scene scene = new Scene(root);
            // scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());

            // Configuration de la fenêtre principale
            primaryStage.setTitle(AppConfig.getProperty("app.name") + " - Connexion");
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);
            primaryStage.centerOnScreen();

            // Icône de l'application (optionnel)
            try {
                primaryStage.getIcons().add(new Image(getClass().getResourceAsStream("/images/icon.png")));
            } catch (Exception e) {
                logger.warn("Icône de l'application non trouvée");
            }

            // Gestion de la fermeture de l'application
            primaryStage.setOnCloseRequest(event -> {
                logger.info("Fermeture de l'application");
                shutdown();
            });

            primaryStage.show();
            logger.info("Interface utilisateur chargée avec succès");

        } catch (Exception e) {
            logger.error("Erreur lors du démarrage de l'application", e);
            showStartupError(e);
        }
    }

    /**
     * Affiche une alerte d'erreur de connexion à la base de données
     */
    private void showDatabaseError() {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.ERROR);
        alert.setTitle("Erreur de connexion");
        alert.setHeaderText("Impossible de se connecter à la base de données");
        alert.setContentText(
                "Veuillez vérifier que :\n" +
                        "1. MySQL est démarré\n" +
                        "2. La base de données 'parking_management' existe\n" +
                        "3. Les identifiants dans config.properties sont corrects");
        alert.showAndWait();
        System.exit(1);
    }

    /**
     * Affiche une alerte d'erreur de démarrage
     */
    private void showStartupError(Exception e) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.ERROR);
        alert.setTitle("Erreur de démarrage");
        alert.setHeaderText("Une erreur est survenue au démarrage");
        alert.setContentText(e.getMessage());
        alert.showAndWait();
        System.exit(1);
    }

    /**
     * Nettoyage des ressources avant fermeture
     */
    private void shutdown() {
        try {
            DatabaseConnection.closePool();
            logger.info("Ressources libérées avec succès");
        } catch (Exception e) {
            logger.error("Erreur lors de la fermeture des ressources", e);
        }
    }

    /**
     * Point d'entrée de l'application
     */
    public static void main(String[] args) {
        launch(args);
    }
}