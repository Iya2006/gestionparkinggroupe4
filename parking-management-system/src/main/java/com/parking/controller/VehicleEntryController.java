package com.parking.controller;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class VehicleEntryController {

    @FXML
    private TextField licensePlateField;
    @FXML
    private ComboBox<String> vehicleTypeCombo;
    @FXML
    private ComboBox<String> zoneCombo;
    @FXML
    private Label ticketPlateLabel;
    @FXML
    private Label ticketDateLabel;
    @FXML
    private Label ticketTimeLabel;

    @FXML
    private TextField marqueField;
    @FXML
    private TextField modeleField;
    @FXML
    private TextField couleurField;
    @FXML
    private TextField proprietaireNomField;
    @FXML
    private TextField proprietaireTelephoneField;

    private final com.parking.service.VehicleService vehicleService = new com.parking.service.VehicleService();
    private final com.parking.service.ParkingService parkingService = new com.parking.service.ParkingService();
    private final com.parking.service.ParkingEntryExitService entryExitService = new com.parking.service.ParkingEntryExitService();

    @FXML
    public void initialize() {
        try {
            // Chargement des données au démarrage
            loadVehicleTypes();
            // On charge quand même les zones pour info, même si la sélection est auto
            loadZones();
        } catch (Exception e) {
            System.err.println("Erreur CRITIQUE lors de l'init des données (VehicleEntry) : " + e.getMessage());
            e.printStackTrace();
            com.parking.util.AlertUtil.showError("Erreur chargement données: " + e.getMessage());
        }

        // Réessayer de charger si vide lors de l'ouverture du combo
        vehicleTypeCombo.setOnShowing(e -> {
            if (vehicleTypeCombo.getItems().isEmpty())
                loadVehicleTypes();
        });

        // zoneCombo désactivé, plus de listener nécessaire

        // Listener pour mettre à jour l'aperçu du ticket
        licensePlateField.textProperty().addListener((obs, oldVal, newVal) -> {
            ticketPlateLabel.setText("PLAQUE : " + newVal.toUpperCase());
        });

        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        ticketDateLabel.setText("DATE : " + now.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        ticketTimeLabel.setText("HEURE : " + now.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")));
    }

    private void loadVehicleTypes() {
        javafx.collections.ObservableList<String> types = javafx.collections.FXCollections.observableArrayList();
        vehicleService.getAllVehicleTypes().forEach(t -> types.add(t.getNomType()));
        vehicleTypeCombo.setItems(types);
        if (!types.isEmpty())
            vehicleTypeCombo.getSelectionModel().select(0);
    }

    // loadZones() supprimé car attribution automatique

    @FXML
    private void handleProcessEntry() {
        String plate = licensePlateField.getText();
        String type = vehicleTypeCombo.getValue();

        if (plate == null || plate.trim().isEmpty()) {
            com.parking.util.AlertUtil.showError("Veuillez saisir un numéro de plaque.");
            return;
        }

        if (type == null || type.isEmpty()) {
            com.parking.util.AlertUtil.showError("Veuillez sélectionner un type de véhicule.");
            return;
        }

        try {
            // Enregistrer l'entrée
            java.util.Optional<com.parking.model.ParkingSession> sessionResult = entryExitService.registerEntry(
                    plate,
                    type,
                    marqueField.getText(),
                    modeleField.getText(),
                    couleurField.getText(),
                    proprietaireNomField.getText(),
                    proprietaireTelephoneField.getText());

            if (sessionResult.isPresent()) {
                com.parking.model.ParkingSession session = sessionResult.get();

                // Générer le ticket PDF automatiquement
                String ticketPath = com.parking.util.TicketGenerator.generateEntryTicket(session);

                if (ticketPath != null) {
                    // Afficher le popup premium avec le ticket
                    TicketPreviewDialog.show(session, ticketPath);
                } else {
                    System.err.println("❌ Erreur : Le chemin du ticket est null, échec de génération PDF.");
                }

                com.parking.util.AlertUtil.showSuccess("Véhicule enregistré avec succès !");
                clearFields();
            }
        } catch (RuntimeException e) {
            com.parking.util.AlertUtil.showError(e.getMessage());
        } catch (Exception e) {
            com.parking.util.AlertUtil.showError("Erreur inattendue : " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void clearFields() {
        licensePlateField.clear();
        marqueField.clear();
        modeleField.clear();
        couleurField.clear();
        proprietaireNomField.clear();
        proprietaireTelephoneField.clear();
    }

    private void loadZones() {
        if (zoneCombo == null)
            return;
        try {
            java.util.List<com.parking.model.Zone> zones = parkingService.getAllZonesWithStats();
            javafx.collections.ObservableList<String> zoneNames = javafx.collections.FXCollections
                    .observableArrayList();
            for (com.parking.model.Zone z : zones) {
                // On pourrait afficher "Zone A (10 libres)" si on voulait
                zoneNames.add(z.getNomZone());
            }
            zoneCombo.setItems(zoneNames);
        } catch (Exception e) {
            System.err.println("Erreur chargement zones : " + e.getMessage());
        }
    }
}
