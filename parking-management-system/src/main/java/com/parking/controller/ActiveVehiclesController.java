package com.parking.controller;

import com.parking.dto.ActiveVehicleSession;
import com.parking.service.DashboardService;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Duration;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * EXEMPLE: Contrôleur pour afficher les véhicules actifs avec prix en temps
 * réel
 * 
 * Ce contrôleur peut être intégré dans le dashboard principal
 * ou créé comme page séparée "Véhicules Actifs"
 */
public class ActiveVehiclesController {

    @FXML
    private TableView<ActiveVehicleSession> tableActiveVehicles;

    @FXML
    private TableColumn<ActiveVehicleSession, String> colImmatriculation;

    @FXML
    private TableColumn<ActiveVehicleSession, String> colType;

    @FXML
    private TableColumn<ActiveVehicleSession, String> colPlace;

    @FXML
    private TableColumn<ActiveVehicleSession, String> colZone;

    @FXML
    private TableColumn<ActiveVehicleSession, String> colHeureEntree;

    @FXML
    private TableColumn<ActiveVehicleSession, String> colDuree;

    @FXML
    private TableColumn<ActiveVehicleSession, String> colMontant;

    @FXML
    private Label lblTotalVehicles;

    @FXML
    private Label lblMontantTotal;

    @FXML
    private Label lblLastUpdate;

    private final DashboardService dashboardService = new DashboardService();
    private Timeline autoRefreshTimeline;
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

    @FXML
    public void initialize() {
        setupTable();
        loadActiveVehicles();
        startAutoRefresh();
    }

    /**
     * Configure les colonnes du TableView
     */
    private void setupTable() {
        // Colonnes simples
        colImmatriculation.setCellValueFactory(new PropertyValueFactory<>("immatriculation"));
        colType.setCellValueFactory(new PropertyValueFactory<>("typeVehicule"));
        colPlace.setCellValueFactory(new PropertyValueFactory<>("numeroPlace"));
        colZone.setCellValueFactory(new PropertyValueFactory<>("nomZone"));

        // Colonne heure d'entrée formatée
        colHeureEntree.setCellValueFactory(cellData -> {
            if (cellData.getValue().getHeureEntree() != null) {
                String formatted = cellData.getValue().getHeureEntree().format(timeFormatter);
                return new javafx.beans.property.SimpleStringProperty(formatted);
            }
            return new javafx.beans.property.SimpleStringProperty("-");
        });

        // Colonne durée formatée (ex: "1h 25min")
        colDuree.setCellValueFactory(cellData -> {
            String duree = cellData.getValue().getDureeFormatee();
            return new javafx.beans.property.SimpleStringProperty(duree);
        });

        // Colonne montant formaté (ex: "2,500 GNF")
        colMontant.setCellValueFactory(cellData -> {
            String montant = cellData.getValue().getMontantFormate();
            return new javafx.beans.property.SimpleStringProperty(montant);
        });

        // Style pour la colonne montant (en gras, couleur verte)
        colMontant.setStyle("-fx-font-weight: bold; -fx-text-fill: #27ae60;");
    }

    /**
     * Charge les véhicules actifs avec calcul temps réel
     */
    private void loadActiveVehicles() {
        try {
            // Récupérer les véhicules avec montant temps réel
            List<ActiveVehicleSession> activeVehicles = dashboardService.getActiveVehiclesWithRealTimePrice();

            // Mettre à jour le TableView
            ObservableList<ActiveVehicleSession> data = FXCollections.observableArrayList(activeVehicles);
            tableActiveVehicles.setItems(data);

            // Calculer et afficher les totaux
            int totalVehicles = activeVehicles.size();
            double montantTotal = activeVehicles.stream()
                    .mapToDouble(v -> v.getMontantActuel() != null ? v.getMontantActuel() : 0.0)
                    .sum();

            if (lblTotalVehicles != null) {
                lblTotalVehicles.setText(String.valueOf(totalVehicles));
            }

            if (lblMontantTotal != null) {
                lblMontantTotal.setText(String.format("%,.0f GNF", montantTotal));
            }

            // Mettre à jour l'heure de dernière mise à jour
            if (lblLastUpdate != null) {
                lblLastUpdate.setText("Dernière mise à jour: " +
                        java.time.LocalTime.now().format(timeFormatter));
            }

            System.out.println("✅ " + totalVehicles + " véhicules actifs chargés. Total: " +
                    String.format("%,.0f GNF", montantTotal));

        } catch (Exception e) {
            System.err.println("❌ Erreur lors du chargement des véhicules actifs: " + e.getMessage());
            e.printStackTrace();

            // Afficher un message d'erreur à l'utilisateur
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText("Impossible de charger les véhicules actifs");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    /**
     * Démarre le rafraîchissement automatique toutes les 30 secondes
     */
    private void startAutoRefresh() {
        // Créer une Timeline qui se répète indéfiniment
        autoRefreshTimeline = new Timeline(
                new KeyFrame(Duration.seconds(30), event -> {
                    System.out.println("🔄 Rafraîchissement automatique des véhicules actifs...");
                    loadActiveVehicles();
                }));

        autoRefreshTimeline.setCycleCount(Timeline.INDEFINITE);
        autoRefreshTimeline.play();

        System.out.println("✅ Rafraîchissement automatique activé (toutes les 30 secondes)");
    }

    /**
     * Arrête le rafraîchissement automatique
     * À appeler quand la page est fermée
     */
    public void stopAutoRefresh() {
        if (autoRefreshTimeline != null) {
            autoRefreshTimeline.stop();
            System.out.println("⏹️ Rafraîchissement automatique arrêté");
        }
    }

    /**
     * Bouton pour rafraîchir manuellement
     */
    @FXML
    private void handleRefresh() {
        System.out.println("🔄 Rafraîchissement manuel...");
        loadActiveVehicles();
    }

    /**
     * Bouton pour voir les détails d'un véhicule
     */
    @FXML
    private void handleViewDetails() {
        ActiveVehicleSession selected = tableActiveVehicles.getSelectionModel().getSelectedItem();

        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Aucune sélection");
            alert.setHeaderText("Veuillez sélectionner un véhicule");
            alert.showAndWait();
            return;
        }

        // Afficher les détails dans une boîte de dialogue
        Alert details = new Alert(Alert.AlertType.INFORMATION);
        details.setTitle("Détails du Véhicule");
        details.setHeaderText("Informations Complètes");

        String content = String.format(
                "Immatriculation: %s\n" +
                        "Type: %s\n" +
                        "Place: %s\n" +
                        "Zone: %s\n" +
                        "Heure d'entrée: %s\n" +
                        "Durée écoulée: %s\n" +
                        "Tarif horaire: %,.0f GNF/h\n" +
                        "Montant actuel: %s",
                selected.getImmatriculation(),
                selected.getTypeVehicule(),
                selected.getNumeroPlace(),
                selected.getNomZone(),
                selected.getHeureEntree().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")),
                selected.getDureeFormatee(),
                selected.getTarifHoraire(),
                selected.getMontantFormate());

        details.setContentText(content);
        details.showAndWait();
    }

    /**
     * Bouton pour effectuer la sortie d'un véhicule
     */
    private final com.parking.service.ParkingEntryExitService entryExitService = new com.parking.service.ParkingEntryExitService();
    private final com.parking.service.PaymentService paymentService = new com.parking.service.PaymentService();

    /**
     * Bouton pour effectuer la sortie d'un véhicule
     */
    @FXML
    private void handleProcessExit() {
        ActiveVehicleSession selected = tableActiveVehicles.getSelectionModel().getSelectedItem();

        if (selected == null) {
            com.parking.util.AlertUtil.showWarning("Veuillez sélectionner un véhicule");
            return;
        }

        try {
            // Construire une session temporaire pour l'affichage du paiement
            com.parking.model.Vehicle tempVehicle = com.parking.model.Vehicle.builder()
                    .immatriculation(selected.getImmatriculation())
                    .build();

            com.parking.model.ParkingSession tempSession = com.parking.model.ParkingSession.builder()
                    .idStationnement(selected.getIdStationnement())
                    .heureEntree(selected.getHeureEntree())
                    .vehicule(tempVehicle)
                    .build();

            // Afficher le dialogue de paiement
            PaymentDialog.PaymentResult result = PaymentDialog.show(
                    tempSession,
                    selected.getMontantActuel());

            if (result.confirmed) {
                // Enregistrer la sortie via l'ID de stationnement (méthode robuste)
                var exitResult = entryExitService.registerExit(selected.getIdStationnement());

                if (exitResult.isPresent()) {
                    var completedSession = exitResult.get();

                    // Enregistrer le paiement
                    com.parking.model.Payment payment = paymentService.processPayment(
                            completedSession,
                            java.math.BigDecimal.valueOf(result.montantPaye),
                            result.mode);

                    // Générer le reçu
                    String receiptPath = paymentService.generatePaymentReceipt(payment, completedSession);

                    if (receiptPath != null) {
                        PaymentDialog.showReceipt(completedSession, payment, receiptPath);
                    }

                    com.parking.util.AlertUtil.showSuccess("✅ Sortie enregistrée avec succès !");

                    // Rafraîchir la liste
                    loadActiveVehicles();

                } else {
                    com.parking.util.AlertUtil.showError(
                            "Erreur lors de l'enregistrement de la sortie.\nVérifiez que le véhicule est toujours stationné.");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            com.parking.util.AlertUtil.showError("Erreur: " + e.getMessage());
        }
    }
}
