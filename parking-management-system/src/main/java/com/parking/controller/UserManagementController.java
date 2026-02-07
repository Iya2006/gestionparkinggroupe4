package com.parking.controller;

import com.parking.model.User;
import com.parking.service.UserService;
import com.parking.dto.UserStatistics;
import com.parking.util.AlertUtil;
import com.parking.util.SessionManager;
import com.parking.util.AnimationUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.Pos;

import java.time.format.DateTimeFormatter;

/**
 * Contrôleur PREMIUM pour la gestion des utilisateurs
 */
public class UserManagementController {

    @FXML
    private FlowPane usersContainer;
    @FXML
    private TextField searchField;
    @FXML
    private ComboBox<String> roleFilter;
    @FXML
    private ComboBox<String> statusFilter;

    @FXML
    private Label totalUsersLabel;
    @FXML
    private Label activeUsersLabel;
    @FXML
    private Label suspendedUsersLabel;
    @FXML
    private Label newUsersLabel;

    private final UserService userService = new UserService();
    private final ObservableList<User> userList = FXCollections.observableArrayList();
    private final ObservableList<User> filteredList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        if (!SessionManager.isAdmin()) {
            AlertUtil.showError("Accès refusé : seuls les administrateurs peuvent gérer les utilisateurs.");
            return;
        }

        setupFilters();
        loadAllData();
        setupSearchListener();
    }

    private void setupFilters() {
        if (roleFilter != null) {
            roleFilter.setItems(FXCollections.observableArrayList(
                    "Tous les rôles", "ADMINISTRATEUR", "CAISSIER", "GESTIONNAIRE"));
            roleFilter.setValue("Tous les rôles");
            roleFilter.setOnAction(e -> applyFilters());
        }

        if (statusFilter != null) {
            statusFilter.setItems(FXCollections.observableArrayList(
                    "Tous les statuts", "ACTIF", "INACTIF", "SUSPENDU"));
            statusFilter.setValue("Tous les statuts");
            statusFilter.setOnAction(e -> applyFilters());
        }
    }

    private void setupSearchListener() {
        if (searchField != null) {
            searchField.textProperty().addListener((obs, old, newVal) -> applyFilters());
        }
    }

    private void loadAllData() {
        loadUsers();
        loadStatistics();
    }

    private void loadUsers() {
        userList.clear();
        userList.addAll(userService.getAllUsers());
        applyFilters();
    }

    private void applyFilters() {
        filteredList.clear();

        String searchText = searchField != null ? searchField.getText().toLowerCase() : "";
        String roleValue = roleFilter != null ? roleFilter.getValue() : "Tous les rôles";
        String statusValue = statusFilter != null ? statusFilter.getValue() : "Tous les statuts";

        for (User u : userList) {
            boolean matchesSearch = searchText.isEmpty() ||
                    u.getIdentifiant().toLowerCase().contains(searchText) ||
                    u.getNom().toLowerCase().contains(searchText) ||
                    u.getPrenom().toLowerCase().contains(searchText);

            boolean matchesRole = roleValue.equals("Tous les rôles") ||
                    roleValue.equals(u.getNomRole());

            boolean matchesStatus = statusValue.equals("Tous les statuts") ||
                    statusValue.equals(u.getStatut());

            if (matchesSearch && matchesRole && matchesStatus) {
                filteredList.add(u);
            }
        }

        refreshUserCards();
    }

    private void loadStatistics() {
        UserStatistics stats = userService.getUserStatistics();

        if (totalUsersLabel != null) {
            AnimationUtils.countUpAnimation(totalUsersLabel, 0, stats.getTotalUsers(),
                    javafx.util.Duration.seconds(1));
        }

        if (activeUsersLabel != null) {
            AnimationUtils.countUpAnimation(activeUsersLabel, 0, stats.getActiveUsers(),
                    javafx.util.Duration.seconds(1));
        }

        if (suspendedUsersLabel != null) {
            AnimationUtils.countUpAnimation(suspendedUsersLabel, 0, stats.getSuspendedUsers(),
                    javafx.util.Duration.seconds(1));
        }

        if (newUsersLabel != null) {
            AnimationUtils.countUpAnimation(newUsersLabel, 0, stats.getUsersCreatedThisMonth(),
                    javafx.util.Duration.seconds(1));
        }
    }

    private void refreshUserCards() {
        if (usersContainer == null)
            return;
        usersContainer.getChildren().clear();

        for (User user : filteredList) {
            VBox card = createPremiumUserCard(user);
            usersContainer.getChildren().add(card);
        }
    }

    private VBox createPremiumUserCard(User user) {
        VBox card = new VBox(15);
        // Bind width to container width (responsive) - minus padding/gap
        card.prefWidthProperty().bind(usersContainer.widthProperty().subtract(40));
        card.setStyle(
                "-fx-background-color: white; " +
                        "-fx-background-radius: 15; " +
                        "-fx-padding: 25; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 12, 0, 0, 3); " +
                        "-fx-cursor: hand;");

        // Header avec avatar et statut
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);

        // Avatar
        javafx.scene.Node avatar = createAvatar(user);

        // Info utilisateur
        VBox userInfo = new VBox(5);
        Label nameLabel = new Label(user.getPrenom() + " " + user.getNom());
        nameLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

        Label usernameLabel = new Label("@" + user.getIdentifiant());
        usernameLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #64748b; -fx-font-style: italic;");

        userInfo.getChildren().addAll(nameLabel, usernameLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Badge de statut
        Label statusBadge = new Label(getStatusIcon(user.getStatut()) + " " + user.getStatut());
        statusBadge.setStyle(getStatusStyle(user.getStatut()));

        header.getChildren().addAll(avatar, userInfo, spacer, statusBadge);

        // Badge de rôle
        Label roleBadge = new Label(getRoleIcon(user.getNomRole()) + " " + user.getNomRoleAffiche());
        roleBadge.setStyle(getRoleStyle(user.getNomRole()));

        // Dernière connexion
        Label lastLogin = new Label("📅 Dernière connexion: " + formatLastLogin(user));
        lastLogin.setStyle("-fx-font-size: 12px; -fx-text-fill: #94a3b8;");

        // Actions
        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER);

        Button editBtn = createActionButton("✏️ Modifier", "#3b82f6");
        editBtn.setOnAction(e -> handleEditUser(user));

        Button resetBtn = createActionButton("🔒 Réinit MDP", "#f59e0b");
        resetBtn.setOnAction(e -> handleResetPassword(user));

        Button toggleBtn = createActionButton(
                user.getStatut().equals("ACTIF") ? "⏸️ Suspendre" : "▶️ Activer",
                "#8b5cf6");
        toggleBtn.setOnAction(e -> handleToggleStatus(user));

        Button deleteBtn = createActionButton("🗑️ Supprimer", "#ef4444");
        deleteBtn.setOnAction(e -> handleDeleteUser(user));

        actions.getChildren().addAll(editBtn, resetBtn, toggleBtn, deleteBtn);

        card.getChildren().addAll(header, roleBadge, lastLogin, new Separator(), actions);

        AnimationUtils.scaleOnHover(card);

        return card;
    }

    private javafx.scene.Node createAvatar(User user) {
        if (user.getPhotoPath() != null && !user.getPhotoPath().isEmpty()) {
            java.io.File file = new java.io.File(user.getPhotoPath());
            if (file.exists()) {
                javafx.scene.image.ImageView imageView = new javafx.scene.image.ImageView(
                        new javafx.scene.image.Image(file.toURI().toString()));
                imageView.setFitWidth(60);
                imageView.setFitHeight(60);
                imageView.setPreserveRatio(false); // Fill circle

                // Clip rond
                javafx.scene.shape.Circle clip = new javafx.scene.shape.Circle(30, 30, 30);
                imageView.setClip(clip);

                return imageView;
            }
        }

        // Fallback to initials
        String initials = getInitials(user);
        Label avatar = new Label(initials);
        avatar.setStyle(
                "-fx-background-radius: 50%; " +
                        "-fx-min-width: 60px; -fx-min-height: 60px; " +
                        "-fx-max-width: 60px; -fx-max-height: 60px; " +
                        "-fx-alignment: center; " +
                        "-fx-font-size: 24px; -fx-font-weight: bold; " +
                        "-fx-text-fill: white; " +
                        getAvatarColor(user.getNomRole()));
        return avatar;
    }

    private String getInitials(User user) {
        String first = user.getPrenom() != null && !user.getPrenom().isEmpty()
                ? user.getPrenom().substring(0, 1).toUpperCase()
                : "";
        String last = user.getNom() != null && !user.getNom().isEmpty() ? user.getNom().substring(0, 1).toUpperCase()
                : "";
        return first + last;
    }

    private String getAvatarColor(String role) {
        return switch (role) {
            case "ADMINISTRATEUR" -> "-fx-background-color: linear-gradient(135deg, #8b5cf6 0%, #6366f1 100%);";
            case "CAISSIER" -> "-fx-background-color: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);";
            case "GESTIONNAIRE" -> "-fx-background-color: linear-gradient(135deg, #10b981 0%, #059669 100%);";
            default -> "-fx-background-color: #94a3b8;";
        };
    }

    private String getRoleIcon(String role) {
        return switch (role) {
            case "ADMINISTRATEUR" -> "👑";
            case "CAISSIER" -> "💰";
            case "GESTIONNAIRE" -> "📊";
            default -> "👤";
        };
    }

    private String getRoleStyle(String role) {
        String baseStyle = "-fx-background-radius: 20; -fx-padding: 5 15; -fx-font-size: 11px; -fx-font-weight: bold; ";
        return switch (role) {
            case "ADMINISTRATEUR" -> baseStyle + "-fx-background-color: #ede9fe; -fx-text-fill: #6d28d9;";
            case "CAISSIER" -> baseStyle + "-fx-background-color: #dbeafe; -fx-text-fill: #1e40af;";
            case "GESTIONNAIRE" -> baseStyle + "-fx-background-color: #d1fae5; -fx-text-fill: #065f46;";
            default -> baseStyle + "-fx-background-color: #f1f5f9; -fx-text-fill: #64748b;";
        };
    }

    private String getStatusIcon(String status) {
        return switch (status) {
            case "ACTIF" -> "✓";
            case "SUSPENDU" -> "⏸";
            case "INACTIF" -> "✗";
            default -> "?";
        };
    }

    private String getStatusStyle(String status) {
        String baseStyle = "-fx-background-radius: 20; -fx-padding: 6 16; -fx-font-size: 11px; -fx-font-weight: bold; ";
        return switch (status) {
            case "ACTIF" -> baseStyle + "-fx-background-color: #10b981; -fx-text-fill: white;";
            case "SUSPENDU" -> baseStyle + "-fx-background-color: #f59e0b; -fx-text-fill: white;";
            case "INACTIF" -> baseStyle + "-fx-background-color: #94a3b8; -fx-text-fill: white;";
            default -> baseStyle + "-fx-background-color: #64748b; -fx-text-fill: white;";
        };
    }

    private String formatLastLogin(User user) {
        if (user.getDerniereConnexion() == null) {
            return "Jamais connecté";
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        return user.getDerniereConnexion().format(formatter);
    }

    private Button createActionButton(String text, String color) {
        Button btn = new Button(text);
        btn.setStyle(
                "-fx-background-color: " + color + "; " +
                        "-fx-text-fill: white; " +
                        "-fx-background-radius: 8; " +
                        "-fx-padding: 8 16; " +
                        "-fx-font-size: 12px; " +
                        "-fx-font-weight: bold; " +
                        "-fx-cursor: hand;");
        btn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(btn, Priority.ALWAYS);
        return btn;
    }

    @FXML
    private void handleNewUser() {
        if (showUserForm(null)) {
            loadAllData();
            AlertUtil.showSuccess("✅ Utilisateur créé avec succès!");
        }
    }

    private void handleEditUser(User user) {
        if (showUserForm(user)) {
            loadAllData();
            AlertUtil.showSuccess("✅ Utilisateur modifié avec succès!");
        }
    }

    private void handleResetPassword(User user) {
        if (AlertUtil.showConfirmation("Réinitialisation",
                "Voulez-vous réinitialiser le mot de passe de '" + user.getIdentifiant() + "' ?")) {
            String newPassword = userService.resetUserPassword(user.getIdUtilisateur());
            if (newPassword != null) {
                AlertUtil.showInfo("🔒 Nouveau mot de passe temporaire:\n\n" + newPassword +
                        "\n\nVeuillez le communiquer à l'utilisateur.");
            } else {
                AlertUtil.showError("Erreur lors de la réinitialisation du mot de passe.");
            }
        }
    }

    private void handleToggleStatus(User user) {
        String action = user.getStatut().equals("ACTIF") ? "suspendre" : "activer";
        if (AlertUtil.showConfirmation("Changement de statut",
                "Voulez-vous " + action + " l'utilisateur '" + user.getIdentifiant() + "' ?")) {
            if (userService.toggleUserStatus(user.getIdUtilisateur())) {
                loadAllData();
                AlertUtil.showSuccess("✅ Statut modifié avec succès!");
            }
        }
    }

    private void handleDeleteUser(User user) {
        if (AlertUtil.showConfirmation("Suppression",
                "⚠️ Voulez-vous vraiment supprimer l'utilisateur '" + user.getIdentifiant() + "' ?")) {
            if (userService.deleteUser(user.getIdUtilisateur())) {
                loadAllData();
                AlertUtil.showSuccess("✅ Utilisateur supprimé avec succès!");
            } else {
                AlertUtil.showError("Impossible de supprimer cet utilisateur.");
            }
        }
    }

    private boolean showUserForm(User user) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource("/fxml/user-form.fxml"));

            // Fix: UserForm is now a StackPane, using Parent avoids casting issues
            javafx.scene.Parent page = loader.load();

            javafx.scene.layout.StackPane root = new javafx.scene.layout.StackPane(page);
            root.setStyle("-fx-background-color: transparent;");

            javafx.stage.Stage dialogStage = new javafx.stage.Stage();
            dialogStage.setTitle(user == null ? "➕ Nouvel Utilisateur" : "✏️ Modifier l'Utilisateur");
            dialogStage.initModality(javafx.stage.Modality.WINDOW_MODAL);
            dialogStage.initOwner(usersContainer.getScene().getWindow());

            javafx.scene.Scene scene = new javafx.scene.Scene(root);
            scene.setFill(javafx.scene.paint.Color.TRANSPARENT);
            dialogStage.setScene(scene);
            dialogStage.initStyle(javafx.stage.StageStyle.TRANSPARENT);

            UserFormController controller = loader.getController();
            controller.setUser(user);

            dialogStage.showAndWait();
            return controller.isSaveClicked();
        } catch (java.io.IOException e) {
            e.printStackTrace();
            AlertUtil.showError("Erreur lors de l'ouverture du formulaire : " + e.getMessage());
            return false;
        } catch (Exception e) {
            e.printStackTrace(); // Catch generic errors like ClassCastException
            AlertUtil.showError("Erreur inattendue : " + e.getMessage());
            return false;
        }
    }

    @FXML
    private void handleRefresh() {
        loadAllData();
        AlertUtil.showInfo("🔄 Données actualisées!");
    }
}