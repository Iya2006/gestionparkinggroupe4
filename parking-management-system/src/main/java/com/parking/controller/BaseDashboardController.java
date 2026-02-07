package com.parking.controller;

import com.parking.model.User;
import com.parking.service.AuthService;
import com.parking.util.SessionManager;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class BaseDashboardController {

    @FXML
    private VBox menuContainer;
    @FXML
    private Label welcomeLabel;
    @FXML
    private Label roleLabel;
    @FXML
    private StackPane contentArea;

    private User currentUser;

    @FXML
    private Label appNameLabel; // FXML injection needed
    @FXML
    private javafx.scene.image.ImageView appLogoView; // FXML injection needed

    // ================= INITIALISATION =================
    @FXML
    private void initialize() {
        currentUser = SessionManager.getCurrentUser();

        if (currentUser == null) {
            System.out.println("ERREUR : Utilisateur non connecté");
            return;
        }

        System.out.println("Utilisateur connecté : " + currentUser.getIdentifiant() + " - Rôle : "
                + currentUser.getNomRoleAffiche());

        welcomeLabel.setText("Bienvenue, " + currentUser.getPrenom() + " " + currentUser.getNom());
        roleLabel.setText(currentUser.getNomRoleAffiche());

        buildMenu();
        loadDefaultContent();

        setupSettingsListeners();
    }

    // ================= LISTENERS PARAMÈTRES =================
    private void setupSettingsListeners() {
        com.parking.util.SettingsManager settings = com.parking.util.SettingsManager.getInstance();

        // Listen to App Name changes
        if (appNameLabel != null) {
            appNameLabel.textProperty().bind(settings.appNameProperty());
        }

        // Listen to Logo changes
        if (appLogoView != null) {
            settings.appLogoPathProperty().addListener((obs, oldVal, newVal) -> {
                updateLogo(newVal);
            });
            // Initial load
            updateLogo(settings.getAppLogoPath());
        }

        // Apply theme (simulation)
        settings.themeProperty().addListener((obs, oldVal, newVal) -> {
            applyTheme(newVal);
        });
        applyTheme(settings.getTheme());
    }

    private void updateLogo(String path) {
        if (appLogoView == null)
            return;

        if (path != null && !path.isEmpty()) {
            try {
                java.io.File file = new java.io.File(path);
                if (file.exists()) {
                    javafx.scene.image.Image image = new javafx.scene.image.Image(file.toURI().toString());
                    appLogoView.setImage(image);
                }
            } catch (Exception e) {
                System.err.println("Erreur chargement logo: " + e.getMessage());
            }
        }
    }

    private void applyTheme(String theme) {
        // Simulation: In a real app we would swap stylesheets here
        // scene.getStylesheets().add(...)
        System.out.println("Thème appliqué: " + theme);
        if ("Sombre".equals(theme)) {
            // Simulating dark mode logic if needed or just logging
        }
    }
    // ... existing existing methods ...

    // ================= CONSTRUCTION DU MENU =================
    private void buildMenu() {
        menuContainer.getChildren().clear();

        // Menu commun à tous
        addMenuItem("Tableau de bord", "HOME", "/fxml/dashboard_home.fxml");

        // Menus ADMIN
        if (currentUser.isAdmin()) {
            addMenuItem("Gestion utilisateurs", "USERS", "/fxml/user-management.fxml");
            addMenuItem("Gestion tarifs", "MONEY", "/fxml/pricing-management.fxml");
            addMenuItem("Gestion zones / places", "MAP_MARKER", "/fxml/parking-spots.fxml");
            addMenuItem("Paramètres", "COGS", "/fxml/settings.fxml");
        }

        // Menus CAISSIER / ADMIN
        if (currentUser.isAdmin() || currentUser.isCaissier()) {
            addMenuItem("Entrée véhicule", "SIGN_IN", "/fxml/vehicle-entry.fxml");
            addMenuItem("Sortie véhicule", "SIGN_OUT", "/fxml/vehicle-exit-new.fxml"); // NOUVELLE VERSION PREMIUM
        }

        // Menus GESTIONNAIRE / ADMIN
        if (currentUser.isAdmin() || currentUser.isGestionnaire()) {
            addMenuItem("Rapports & Statistiques", "BAR_CHART", "/fxml/reports-statistics.fxml");
            addMenuItem("Historique Activités", "HISTORY", "/fxml/activity-log-premium.fxml");
        }

        // Si aucun menu (cas rare)
        if (menuContainer.getChildren().isEmpty()) {
            Label noMenu = new Label("Aucun menu disponible pour votre rôle");
            noMenu.setStyle("-fx-text-fill: red; -fx-font-size: 16px;");
            menuContainer.getChildren().add(noMenu);
        }
    }

    // ================= AJOUT D'UN ITEM MENU =================
    private void addMenuItem(String text, String iconName, String fxmlPath) {
        Button button = new Button(text);
        button.setPrefWidth(280);
        button.getStyleClass().add("sidebar-button");

        // Action selon si le FXML existe
        if (fxmlPath != null) {
            button.setOnAction(e -> loadContent(fxmlPath));
        } else {
            button.setOnAction(e -> showDevelopmentMessage(text));
        }

        FontAwesomeIconView icon = new FontAwesomeIconView();
        icon.setGlyphName(iconName);
        icon.setSize("18");
        icon.setFill(javafx.scene.paint.Color.WHITE);

        button.setGraphic(icon);
        button.setContentDisplay(ContentDisplay.LEFT);
        button.setGraphicTextGap(15);

        menuContainer.getChildren().add(button);
    }

    // ================= CHARGEMENT DU CONTENU (CORRIGÉ ET SIMPLE) =================
    private void loadContent(String fxmlPath) {
        try {
            System.out.println("Tentative de chargement : " + fxmlPath);
            System.out.println("Resource URL : " + getClass().getResource(fxmlPath));

            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent view = loader.load();

            contentArea.getChildren().clear();
            contentArea.getChildren().add(view);

        } catch (Exception e) {
            e.printStackTrace();
            Throwable cause = e.getCause();
            String msg = "Erreur de chargement : " + e.getMessage();
            if (cause != null) {
                msg += "\nCause : " + cause.getMessage();
            }
            showError(msg + "\n\n(Vérifiez la console pour les détails complets)");
        }
    }

    // ================= CONTENU PAR DÉFAUT =================
    private void loadDefaultContent() {
        // Charger le tableau de bord par défaut
        loadContent("/fxml/dashboard_home.fxml");
    }

    // ================= MESSAGE "EN DÉVELOPPEMENT" =================
    private void showDevelopmentMessage(String text) {
        Label info = new Label("Écran \"" + text + "\" en cours de développement");
        info.setStyle("-fx-font-size: 20px; -fx-text-fill: #3498db;");
        contentArea.getChildren().clear();
        contentArea.getChildren().add(info);
    }

    // ================= MESSAGE D'ERREUR =================
    private void showError(String message) {
        Label error = new Label(message);
        error.setStyle("-fx-text-fill: red; -fx-font-size: 18px; -fx-font-weight: bold;");
        contentArea.getChildren().clear();
        contentArea.getChildren().add(error);
    }

    // ================= DÉCONNEXION =================
    @FXML
    private void handleLogout() {
        new AuthService().logout();

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Parking Management - Connexion");

            // Réinitialiser les propriétés de la fenêtre pour l'écran de connexion
            stage.setMaximized(false);
            stage.setResizable(false);
            stage.setWidth(800);
            stage.setHeight(500);
            stage.centerOnScreen();

            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}