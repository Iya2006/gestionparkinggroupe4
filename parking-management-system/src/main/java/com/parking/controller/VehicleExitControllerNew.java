package com.parking.controller;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Duration;
import com.parking.dto.ActiveVehicleSession;
import com.parking.service.DashboardService;
import com.parking.service.ParkingEntryExitService;
import com.parking.service.PaymentService;
import com.parking.model.Payment;
import com.parking.util.AlertUtil;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * NOUVEAU Contrôleur Premium pour la Sortie de Véhicules
 * Design moderne, recherche intelligente, temps réel
 */
public class VehicleExitControllerNew {

    // ==================== Recherche ====================
    @FXML
    private TextField searchField;
    @FXML
    private Button btnSearch;
    @FXML
    private Button btnRefresh;

    // ==================== Table Véhicules Actifs ====================
    @FXML
    private TableView<ActiveVehicleSession> tableVehicles;
    @FXML
    private TableColumn<ActiveVehicleSession, String> colPlate;
    @FXML
    private TableColumn<ActiveVehicleSession, String> colType;
    @FXML
    private TableColumn<ActiveVehicleSession, String> colZone;
    @FXML
    private TableColumn<ActiveVehicleSession, String> colSpot;
    @FXML
    private TableColumn<ActiveVehicleSession, String> colEntry;
    @FXML
    private TableColumn<ActiveVehicleSession, String> colDuration;
    @FXML
    private TableColumn<ActiveVehicleSession, String> colAmount;

    // ==================== Détails Véhicule Sélectionné ====================
    @FXML
    private Label lblSelectedPlate;
    @FXML
    private Label lblSelectedType;
    @FXML
    private Label lblSelectedEntry;
    @FXML
    private Label lblSelectedDuration;
    @FXML
    private Label lblSelectedAmount;
    @FXML
    private Label lblSelectedSpot;
    @FXML
    private Label lblSelectedZone;
    @FXML
    private Label lblTotalVehicles;

    @FXML
    private Button btnProcessExit;

    // ==================== Services ====================
    private final DashboardService dashboardService = new DashboardService();
    private final ParkingEntryExitService entryExitService = new ParkingEntryExitService();
    private final PaymentService paymentService = new PaymentService();

    private Timeline autoRefreshTimeline;
    private ActiveVehicleSession selectedVehicle;
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML
    public void initialize() {
        System.out.println("🚀 Initialisation NOUVELLE page de sortie...");

        setupTable();

        // VÉRIFICATION INJECTION FXML
        System.out.println("=== VÉRIFICATION INJECTION FXML ===");
        System.out.println("tableVehicles: " + (tableVehicles != null ? "✅ OK" : "❌ NULL"));
        System.out.println("lblSelectedPlate: " + (lblSelectedPlate != null ? "✅ OK" : "❌ NULL"));
        System.out.println("lblSelectedType: " + (lblSelectedType != null ? "✅ OK" : "❌ NULL"));
        System.out.println("lblSelectedEntry: " + (lblSelectedEntry != null ? "✅ OK" : "❌ NULL"));
        System.out.println("lblSelectedDuration: " + (lblSelectedDuration != null ? "✅ OK" : "❌ NULL"));
        System.out.println("lblSelectedAmount: " + (lblSelectedAmount != null ? "✅ OK" : "❌ NULL"));
        System.out.println("lblSelectedSpot: " + (lblSelectedSpot != null ? "✅ OK" : "❌ NULL"));
        System.out.println("lblSelectedZone: " + (lblSelectedZone != null ? "✅ OK" : "❌ NULL"));
        System.out.println("btnProcessExit: " + (btnProcessExit != null ? "✅ OK" : "❌ NULL"));
        System.out.println("lblTotalVehicles: " + (lblTotalVehicles != null ? "✅ OK" : "❌ NULL"));
        System.out.println("searchField: " + (searchField != null ? "✅ OK" : "❌ NULL"));
        System.out.println("=====================================");

        loadAllVehicles();
        startAutoRefresh();

        // Désactiver le bouton de sortie par défaut
        btnProcessExit.setDisable(true);

        System.out.println("✅ Nouvelle page de sortie initialisée !");
    }

    /**
     * Configure les colonnes du TableView
     */
    private void setupTable() {
        // Configuration des colonnes
        colPlate.setCellValueFactory(new PropertyValueFactory<>("immatriculation"));
        colType.setCellValueFactory(new PropertyValueFactory<>("typeVehicule"));
        colZone.setCellValueFactory(new PropertyValueFactory<>("nomZone"));
        colSpot.setCellValueFactory(new PropertyValueFactory<>("numeroPlace"));

        // Colonne Entry formatée
        colEntry.setCellValueFactory(cellData -> {
            if (cellData.getValue().getHeureEntree() != null) {
                String formatted = cellData.getValue().getHeureEntree().format(timeFormatter);
                return new javafx.beans.property.SimpleStringProperty(formatted);
            }
            return new javafx.beans.property.SimpleStringProperty("--");
        });

        // Colonne Duration formatée
        colDuration.setCellValueFactory(
                cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getDureeFormatee()));

        // Colonne Amount formatée
        colAmount.setCellValueFactory(
                cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getMontantFormate()));

        // Listener pour la sélection
        tableVehicles.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                handleVehicleSelected(newSelection);
            }
        });

        // Style pour rendre la table plus belle
        tableVehicles.setRowFactory(tv -> {
            TableRow<ActiveVehicleSession> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (!row.isEmpty() && event.getClickCount() == 2) {
                    // Double-clic pour sortie directe
                    handleProcessExit();
                }
            });
            return row;
        });
    }

    /**
     * Charge TOUS les véhicules actifs
     */
    private void loadAllVehicles() {
        try {
            System.out.println("📋 Chargement de tous les véhicules actifs...");

            List<ActiveVehicleSession> vehicles = dashboardService.getActiveVehiclesWithRealTimePrice();

            ObservableList<ActiveVehicleSession> data = FXCollections.observableArrayList(vehicles);
            tableVehicles.setItems(data);

            // Mettre à jour le compteur
            if (lblTotalVehicles != null) {
                lblTotalVehicles.setText(String.valueOf(vehicles.size()));
            }

            System.out.println("✅ " + vehicles.size() + " véhicules chargés");

        } catch (Exception e) {
            System.err.println("❌ Erreur chargement véhicules: " + e.getMessage());
            e.printStackTrace();
            AlertUtil.showError("Erreur lors du chargement des véhicules: " + e.getMessage());
        }
    }

    /**
     * Recherche intelligente (filtre la liste existante)
     */
    @FXML
    private void handleSearch() {
        String searchText = searchField.getText();

        if (searchText == null || searchText.trim().isEmpty()) {
            // Si vide, recharger tout
            loadAllVehicles();
            return;
        }

        try {
            // Nettoyer la recherche
            String cleanSearch = searchText.trim().toUpperCase()
                    .replace("-", "")
                    .replace(" ", "");

            System.out.println("🔍 Recherche: '" + searchText + "' -> '" + cleanSearch + "'");

            // Récupérer tous les véhicules
            List<ActiveVehicleSession> allVehicles = dashboardService.getActiveVehiclesWithRealTimePrice();

            // Filtrer localement
            List<ActiveVehicleSession> filtered = allVehicles.stream()
                    .filter(v -> {
                        String vehiclePlate = v.getImmatriculation().toUpperCase()
                                .replace("-", "")
                                .replace(" ", "");
                        return vehiclePlate.contains(cleanSearch);
                    })
                    .toList();

            System.out.println("✅ Trouvé " + filtered.size() + " véhicule(s)");

            if (filtered.isEmpty()) {
                AlertUtil.showWarning("Aucun véhicule trouvé avec: " + searchText);
                loadAllVehicles(); // Recharger tout
            } else {
                ObservableList<ActiveVehicleSession> data = FXCollections.observableArrayList(filtered);
                tableVehicles.setItems(data);

                // Sélectionner automatiquement si un seul résultat
                if (filtered.size() == 1) {
                    tableVehicles.getSelectionModel().select(0);
                    handleVehicleSelected(filtered.get(0));
                }
            }

        } catch (Exception e) {
            System.err.println("❌ Erreur recherche: " + e.getMessage());
            e.printStackTrace();
            AlertUtil.showError("Erreur lors de la recherche: " + e.getMessage());
        }
    }

    /**
     * Gère la sélection d'un véhicule
     */
    private void handleVehicleSelected(ActiveVehicleSession vehicle) {
        try {
            if (vehicle == null) {
                System.err.println("⚠️ Véhicule null sélectionné!");
                return;
            }

            selectedVehicle = vehicle;

            System.out.println("✅ Véhicule sélectionné: " + vehicle.getImmatriculation());
            System.out.println("   Type: " + vehicle.getTypeVehicule());
            System.out.println("   Zone: " + vehicle.getNomZone());
            System.out.println("   Place: " + vehicle.getNumeroPlace());
            System.out.println("   Montant: " + vehicle.getMontantFormate());

            // Remplir les détails avec vérification null
            if (lblSelectedPlate != null) {
                lblSelectedPlate.setText(vehicle.getImmatriculation() != null ? vehicle.getImmatriculation() : "--");
            }
            if (lblSelectedType != null) {
                lblSelectedType.setText(vehicle.getTypeVehicule() != null ? vehicle.getTypeVehicule() : "--");
            }
            if (lblSelectedEntry != null && vehicle.getHeureEntree() != null) {
                lblSelectedEntry.setText(vehicle.getHeureEntree().format(timeFormatter));
            }
            if (lblSelectedDuration != null) {
                lblSelectedDuration.setText(vehicle.getDureeFormatee() != null ? vehicle.getDureeFormatee() : "--");
            }
            if (lblSelectedAmount != null) {
                lblSelectedAmount.setText(vehicle.getMontantFormate() != null ? vehicle.getMontantFormate() : "0 GNF");
            }
            if (lblSelectedSpot != null) {
                lblSelectedSpot.setText(vehicle.getNumeroPlace() != null ? vehicle.getNumeroPlace() : "--");
            }
            if (lblSelectedZone != null) {
                lblSelectedZone.setText(vehicle.getNomZone() != null ? vehicle.getNomZone() : "--");
            }

            // Activer le bouton de sortie
            if (btnProcessExit != null) {
                btnProcessExit.setDisable(false);
                System.out.println("✅ Bouton 'Procéder au Paiement' activé");
            }

            // Remplir le champ de recherche
            if (searchField != null) {
                searchField.setText(vehicle.getImmatriculation());
            }

            System.out.println("✅ Détails affichés avec succès");

        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la sélection du véhicule: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Traite la sortie du véhicule
     */
    @FXML
    private void handleProcessExit() {
        if (selectedVehicle == null) {
            AlertUtil.showWarning("Veuillez sélectionner un véhicule dans la liste");
            return;
        }

        try {
            System.out.println("💰 Traitement sortie pour: " + selectedVehicle.getImmatriculation());
            System.out.println("   ID Stationnement: " + selectedVehicle.getIdStationnement());

            // SOLUTION DE CONTOURNEMENT ROBUSTE:
            // Au lieu de faire une requête DB qui semble échouer à cause de problèmes de
            // mapping,
            // nous construisons une session temporaire suffisante pour l'affichage du
            // dialogue de paiement.
            // L'enregistrement réel de la sortie se fera via
            // entryExitService.registerExit() qui gère sa propre logique.

            com.parking.model.Vehicle tempVehicle = com.parking.model.Vehicle.builder()
                    .immatriculation(selectedVehicle.getImmatriculation())
                    // Autres champs non critiques pour l'affichage du paiement
                    .build();

            com.parking.model.ParkingSession tempSession = com.parking.model.ParkingSession.builder()
                    .idStationnement(selectedVehicle.getIdStationnement())
                    .heureEntree(selectedVehicle.getHeureEntree())
                    .vehicule(tempVehicle)
                    // Autres champs non critiques
                    .build();

            System.out.println("✅ Session temporaire construite pour affichage");

            // Afficher le dialogue de paiement avec la session temporaire
            PaymentDialog.PaymentResult result = PaymentDialog.show(
                    tempSession,
                    selectedVehicle.getMontantActuel());

            if (result.confirmed) {
                // Enregistrer la sortie - Utiliser l'ID de stationnement pour plus de fiabilité
                var exitResult = entryExitService.registerExit(selectedVehicle.getIdStationnement());

                if (exitResult.isPresent()) {
                    var completedSession = exitResult.get();

                    // Enregistrer le paiement
                    Payment payment = paymentService.processPayment(
                            completedSession,
                            java.math.BigDecimal.valueOf(result.montantPaye),
                            result.mode);

                    // Générer le reçu
                    String receiptPath = paymentService.generatePaymentReceipt(payment, completedSession);

                    if (receiptPath != null) {
                        PaymentDialog.showReceipt(completedSession, payment, receiptPath);
                    }

                    AlertUtil.showSuccess("✅ Sortie enregistrée avec succès !\nBon voyage !");

                    // Réinitialiser
                    clearSelection();
                    loadAllVehicles();

                    return; // Sortie réussie
                } else {
                    // Échec de l'enregistrement
                    String errorMsg = "Erreur lors de l'enregistrement de la sortie.\n" +
                            "ID Stationnement: " + selectedVehicle.getIdStationnement() + "\n" +
                            "Vérifiez que le véhicule est toujours stationné.";
                    System.err.println("❌ " + errorMsg);
                    AlertUtil.showError(errorMsg);
                }
            }

        } catch (Exception e) {
            System.err.println("❌ Erreur traitement sortie: " + e.getMessage());
            e.printStackTrace();
            AlertUtil.showError("Erreur: " + e.getMessage());
        }
    }

    /**
     * Rafraîchir manuellement
     */
    @FXML
    private void handleRefresh() {
        System.out.println("🔄 Rafraîchissement manuel...");
        loadAllVehicles();
        clearSelection();
    }

    /**
     * Efface la sélection
     */
    private void clearSelection() {
        selectedVehicle = null;
        tableVehicles.getSelectionModel().clearSelection();
        searchField.clear();

        lblSelectedPlate.setText("--");
        lblSelectedType.setText("--");
        lblSelectedEntry.setText("--");
        lblSelectedDuration.setText("--");
        lblSelectedAmount.setText("0 GNF");
        lblSelectedSpot.setText("--");
        lblSelectedZone.setText("--");

        btnProcessExit.setDisable(true);
    }

    /**
     * Démarre le rafraîchissement automatique
     */
    private void startAutoRefresh() {
        autoRefreshTimeline = new Timeline(
                new KeyFrame(Duration.seconds(30), event -> {
                    System.out.println("🔄 Rafraîchissement automatique...");
                    loadAllVehicles();
                }));
        autoRefreshTimeline.setCycleCount(Timeline.INDEFINITE);
        autoRefreshTimeline.play();

        System.out.println("✅ Rafraîchissement auto activé (30s)");
    }

    /**
     * Arrête le rafraîchissement automatique
     */
    public void stopAutoRefresh() {
        if (autoRefreshTimeline != null) {
            autoRefreshTimeline.stop();
        }
    }
}
