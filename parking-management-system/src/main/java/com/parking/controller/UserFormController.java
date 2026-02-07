package com.parking.controller;

import com.parking.model.User;
import com.parking.service.UserService;
import com.parking.util.AlertUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class UserFormController {
    @FXML
    private Label titleLabel;
    @FXML
    private TextField identifiantField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label passwordLabel;
    @FXML
    private TextField nomField;
    @FXML
    private TextField prenomField;
    @FXML
    private ComboBox<String> roleCombo;
    @FXML
    private ComboBox<String> statutCombo;
    @FXML
    private javafx.scene.image.ImageView photoPreview;

    private String selectedPhotoPath;

    private User user;
    private boolean saveClicked = false;
    private final UserService userService = new UserService();

    @FXML
    private void initialize() {
        roleCombo.setItems(FXCollections.observableArrayList("ADMINISTRATEUR", "CAISSIER", "GESTIONNAIRE"));
        statutCombo.setItems(FXCollections.observableArrayList("ACTIF", "INACTIF", "SUSPENDU"));
    }

    public void setUser(User user) {
        this.user = user;
        if (user != null) {
            titleLabel.setText("Modifier l'Utilisateur");
            identifiantField.setText(user.getIdentifiant());
            identifiantField.setEditable(false);

            // Allow password change
            passwordLabel.setVisible(true);
            passwordField.setVisible(true);
            passwordField.setText("");
            passwordField.setPromptText("Laisser vide pour ne pas modifier");

            nomField.setText(user.getNom());
            prenomField.setText(user.getPrenom());
            roleCombo.setValue(user.getNomRole());
            statutCombo.setValue(user.getStatut());
            loadUserPhoto(user.getPhotoPath());
            selectedPhotoPath = user.getPhotoPath();
        }
    }

    public boolean isSaveClicked() {
        return saveClicked;
    }

    @FXML
    private void handleSave() {
        if (isInputValid()) {
            if (user == null) {
                User newUser = new User();
                newUser.setIdentifiant(identifiantField.getText());
                newUser.setMotDePasse(passwordField.getText()); // Will be hashed by service
                newUser.setNom(nomField.getText());
                newUser.setPrenom(prenomField.getText());
                newUser.setStatut(statutCombo.getValue());
                newUser.setNomRole(roleCombo.getValue());
                newUser.setPhotoPath(selectedPhotoPath); // Set photo path

                userService.createUserWithPhoto(
                        identifiantField.getText(),
                        passwordField.getText(),
                        nomField.getText(),
                        prenomField.getText(),
                        null, null,
                        roleCombo.getSelectionModel().getSelectedIndex() + 1,
                        statutCombo.getValue(),
                        selectedPhotoPath);
            } else {
                // Update
                user.setNom(nomField.getText());
                user.setPrenom(prenomField.getText());
                user.setStatut(statutCombo.getValue());
                user.setNomRole(roleCombo.getValue());
                user.setPhotoPath(selectedPhotoPath);

                userService.updateUserWithPhoto(user);

                // Update password if provided
                if (passwordField.getText() != null && !passwordField.getText().isEmpty()) {
                    userService.changeUserPassword(user.getIdUtilisateur(), passwordField.getText());
                }
            }
            saveClicked = true;
            ((Stage) titleLabel.getScene().getWindow()).close();
        }
    }

    @FXML
    private void handleCancel() {
        ((Stage) titleLabel.getScene().getWindow()).close();
    }

    private boolean isInputValid() {
        String errorMessage = "";
        if (identifiantField.getText() == null || identifiantField.getText().isEmpty())
            errorMessage += "Identifiant invalide!\n";
        if (user == null && (passwordField.getText() == null || passwordField.getText().isEmpty()))
            errorMessage += "Mot de passe invalide!\n";
        if (roleCombo.getValue() == null)
            errorMessage += "Rôle non sélectionné!\n";
        if (statutCombo.getValue() == null)
            errorMessage += "Statut non sélectionné!\n";

        if (errorMessage.isEmpty()) {
            return true;
        } else {
            AlertUtil.showError(errorMessage);
            return false;
        }
    }

    @FXML
    private void handleChoosePhoto() {
        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Choisir une photo de profil");
        fileChooser.getExtensionFilters().addAll(
                new javafx.stage.FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg"));
        java.io.File file = fileChooser.showOpenDialog(titleLabel.getScene().getWindow());
        if (file != null) {
            try {
                // Créer le dossier s'il n'existe pas
                java.io.File destDir = new java.io.File("user_photos");
                if (!destDir.exists())
                    destDir.mkdir();

                // Copier l'image avec un nom unique
                String fileName = "user_" + System.currentTimeMillis() + "_" + file.getName();
                java.nio.file.Path destPath = java.nio.file.Paths.get("user_photos", fileName);
                java.nio.file.Files.copy(file.toPath(), destPath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);

                selectedPhotoPath = destPath.toString();

                // Afficher l'aperçu
                javafx.scene.image.Image image = new javafx.scene.image.Image(file.toURI().toString());
                photoPreview.setImage(image);

                // Clip rond pour l'aperçu
                javafx.scene.shape.Circle clip = new javafx.scene.shape.Circle(25, 25, 25);
                photoPreview.setClip(clip);

            } catch (Exception e) {
                AlertUtil.showError("Erreur lors du chargement de l'image : " + e.getMessage());
            }
        }
    }

    private void loadUserPhoto(String path) {
        if (path != null && !path.isEmpty()) {
            java.io.File file = new java.io.File(path);
            if (file.exists()) {
                javafx.scene.image.Image image = new javafx.scene.image.Image(file.toURI().toString());
                photoPreview.setImage(image);
                javafx.scene.shape.Circle clip = new javafx.scene.shape.Circle(25, 25, 25);
                photoPreview.setClip(clip);
            }
        }
    }
}
