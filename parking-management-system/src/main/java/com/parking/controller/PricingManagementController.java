package com.parking.controller;

import com.parking.model.PricingTier;
import com.parking.model.VehicleType;
import com.parking.service.PricingEngine;
import com.parking.service.VehicleService;
import com.parking.dao.impl.PricingTierDAOImpl;
import com.parking.util.AlertUtil;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.Pos;
import javafx.collections.FXCollections;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Contrôleur PREMIUM pour la gestion professionnelle des tarifs
 * Système de paliers conforme aux standards de l'industrie
 */
public class PricingManagementController {

    @FXML
    private VBox mainContainer;
    @FXML
    private FlowPane tiersContainer;
    @FXML
    private ComboBox<VehicleType> vehicleTypeFilter;
    @FXML
    private Label totalTiersLabel;
    @FXML
    private Label activeTiersLabel;
    @FXML
    private TextArea calculationPreview;

    private final PricingTierDAOImpl pricingTierDAO = new PricingTierDAOImpl();
    private final VehicleService vehicleService = new VehicleService();
    private final PricingEngine pricingEngine = new PricingEngine();

    @FXML
    public void initialize() {
        System.out.println("🎯 Initialisation du module Tarification Professionnelle...");

        setupVehicleTypeFilter();
        loadStatistics();
        loadAllTiers();

        System.out.println("✅ Module Tarification initialisé!");
    }

    private void setupVehicleTypeFilter() {
        if (vehicleTypeFilter != null) {
            List<VehicleType> types = vehicleService.getAllVehicleTypes();
            vehicleTypeFilter.setItems(FXCollections.observableArrayList(types));

            vehicleTypeFilter.setCellFactory(lv -> new ListCell<VehicleType>() {
                @Override
                protected void updateItem(VehicleType item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty ? "" : getVehicleIcon(item.getIdType()) + " " + item.getNomType());
                }
            });

            vehicleTypeFilter.setButtonCell(new ListCell<VehicleType>() {
                @Override
                protected void updateItem(VehicleType item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty ? "Tous les véhicules" : getVehicleIcon(item.getIdType()) + " " + item.getNomType());
                }
            });

            vehicleTypeFilter.setOnAction(e -> filterTiers());
        }
    }

    private void loadStatistics() {
        List<PricingTier> allTiers = pricingTierDAO.findAll();
        int total = allTiers.size();
        int active = (int) allTiers.stream().filter(PricingTier::getActive).count();

        if (totalTiersLabel != null) {
            totalTiersLabel.setText(String.valueOf(total));
        }
        if (activeTiersLabel != null) {
            activeTiersLabel.setText(String.valueOf(active));
        }
    }

    private void loadAllTiers() {
        if (tiersContainer == null)
            return;

        tiersContainer.getChildren().clear();

        List<PricingTier> tiers = pricingTierDAO.findAll();

        // Grouper par type de véhicule
        Map<Integer, List<PricingTier>> tiersByVehicle = tiers.stream()
                .collect(Collectors.groupingBy(PricingTier::getIdVehicleType));

        for (Map.Entry<Integer, List<PricingTier>> entry : tiersByVehicle.entrySet()) {
            VBox vehicleCard = createVehiclePricingCard(entry.getKey(), entry.getValue());
            tiersContainer.getChildren().add(vehicleCard);
        }
    }

    private void filterTiers() {
        if (tiersContainer == null)
            return;

        tiersContainer.getChildren().clear();

        VehicleType selectedType = vehicleTypeFilter.getValue();

        if (selectedType == null) {
            loadAllTiers();
            return;
        }

        List<PricingTier> tiers = pricingTierDAO.findActiveByVehicleType(selectedType.getIdType());
        VBox vehicleCard = createVehiclePricingCard(selectedType.getIdType(), tiers);
        tiersContainer.getChildren().add(vehicleCard);
    }

    private VBox createVehiclePricingCard(int vehicleTypeId, List<PricingTier> tiers) {
        VBox card = new VBox(15);
        card.setStyle(
                "-fx-background-color: white; " +
                        "-fx-background-radius: 15; " +
                        "-fx-padding: 25; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 15, 0, 0, 5);");
        card.setPrefWidth(450);
        card.setMaxWidth(450);

        // En-tête
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);

        Label icon = new Label(getVehicleIcon(vehicleTypeId));
        icon.setStyle("-fx-font-size: 48px;");

        VBox titleBox = new VBox(5);
        Label vehicleName = new Label(getVehicleName(vehicleTypeId));
        vehicleName.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

        Label tierCount = new Label(tiers.size() + " palier(s) configuré(s)");
        tierCount.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");

        titleBox.getChildren().addAll(vehicleName, tierCount);
        header.getChildren().addAll(icon, titleBox);

        // Liste des paliers
        VBox tiersList = new VBox(10);
        for (PricingTier tier : tiers) {
            HBox tierRow = createTierRow(tier);
            tiersList.getChildren().add(tierRow);
        }

        // Boutons d'action
        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER);

        Button addTierBtn = new Button("➕ Ajouter un palier");
        addTierBtn.setStyle(
                "-fx-background-color: #3b82f6; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-weight: bold; " +
                        "-fx-padding: 10 20; " +
                        "-fx-background-radius: 8; " +
                        "-fx-cursor: hand;");
        addTierBtn.setOnAction(e -> handleAddTier(vehicleTypeId));

        Button testBtn = new Button("🧪 Tester");
        testBtn.setStyle(
                "-fx-background-color: #10b981; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-weight: bold; " +
                        "-fx-padding: 10 20; " +
                        "-fx-background-radius: 8; " +
                        "-fx-cursor: hand;");
        testBtn.setOnAction(e -> showPriceCalculator(vehicleTypeId));

        actions.getChildren().addAll(addTierBtn, testBtn);

        card.getChildren().addAll(header, new Separator(), tiersList, new Separator(), actions);

        return card;
    }

    private HBox createTierRow(PricingTier tier) {
        HBox row = new HBox(15);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle(
                "-fx-background-color: #f8fafc; " +
                        "-fx-background-radius: 8; " +
                        "-fx-padding: 12;");

        // Durée
        VBox durationBox = new VBox(2);
        Label durationLabel = new Label("Durée");
        durationLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

        String durationText = tier.getDurationFromMinutes() + "-" +
                (tier.getDurationToMinutes() != null ? tier.getDurationToMinutes() + " min" : "∞");
        Label durationValue = new Label(durationText);
        durationValue.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

        durationBox.getChildren().addAll(durationLabel, durationValue);

        // Prix
        VBox priceBox = new VBox(2);
        Label priceLabel = new Label("Tarif");
        priceLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

        String priceText = String.format("%,.0f GNF (%s)",
                tier.getRateAmount(),
                "FLAT".equals(tier.getRateType()) ? "Forfait" : "Par heure");
        Label priceValue = new Label(priceText);
        priceValue.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #3b82f6;");

        priceBox.getChildren().addAll(priceLabel, priceValue);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Boutons
        Button editBtn = new Button("✏️");
        editBtn.setStyle(
                "-fx-background-color: #f59e0b; -fx-text-fill: white; -fx-cursor: hand; -fx-background-radius: 6;");
        editBtn.setOnAction(e -> handleEditTier(tier));

        Button deleteBtn = new Button("🗑️");
        deleteBtn.setStyle(
                "-fx-background-color: #ef4444; -fx-text-fill: white; -fx-cursor: hand; -fx-background-radius: 6;");
        deleteBtn.setOnAction(e -> handleDeleteTier(tier));

        row.getChildren().addAll(durationBox, priceBox, spacer, editBtn, deleteBtn);

        return row;
    }

    @FXML
    private void handleAddTier() {
        // Par défaut, on ouvre pour le type Voiture (1), l'utilisateur pourra changer
        handleAddTier(1);
    }

    private void handleAddTier(int vehicleTypeId) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource("/fxml/pricing-tier-form.fxml"));
            javafx.scene.Parent root = loader.load();

            PricingTierFormController controller = loader.getController();

            // Créer un nouveau palier avec le type de véhicule pré-sélectionné
            PricingTier newTier = new PricingTier();
            newTier.setIdVehicleType(vehicleTypeId);
            controller.setTier(newTier);

            javafx.stage.Stage stage = new javafx.stage.Stage();
            stage.setTitle("Nouveau Palier Tarifaire");
            stage.setScene(new javafx.scene.Scene(root, 500, 650)); // Taille fixe raisonnable
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            stage.setResizable(true); // Permettre le redimensionnement
            stage.showAndWait();

            if (controller.isSaved()) {
                loadAllTiers();
                loadStatistics();
            }
        } catch (Exception e) {
            AlertUtil.showError("Erreur lors de l'ouverture du formulaire: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleEditTier(PricingTier tier) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource("/fxml/pricing-tier-form.fxml"));
            javafx.scene.Parent root = loader.load();

            PricingTierFormController controller = loader.getController();
            controller.setTier(tier);

            javafx.stage.Stage stage = new javafx.stage.Stage();
            stage.setTitle("Modifier Palier Tarifaire");
            stage.setScene(new javafx.scene.Scene(root));
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            stage.setResizable(false);
            stage.showAndWait();

            if (controller.isSaved()) {
                loadAllTiers();
                loadStatistics();
            }
        } catch (Exception e) {
            AlertUtil.showError("Erreur lors de l'ouverture du formulaire: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleDeleteTier(PricingTier tier) {
        if (AlertUtil.showConfirmation("Suppression",
                "Voulez-vous vraiment supprimer ce palier tarifaire ?")) {
            pricingTierDAO.deleteById(tier.getIdTier());
            loadAllTiers();
            loadStatistics();
            AlertUtil.showSuccess("✅ Palier supprimé avec succès!");
        }
    }

    private void showPriceCalculator(int vehicleTypeId) {
        TextInputDialog dialog = new TextInputDialog("120");
        dialog.setTitle("Calculateur de Prix");
        dialog.setHeaderText("Test de tarification pour " + getVehicleName(vehicleTypeId));
        dialog.setContentText("Durée (en minutes):");

        dialog.showAndWait().ifPresent(input -> {
            try {
                int minutes = Integer.parseInt(input);
                BigDecimal price = pricingEngine.calculatePrice(vehicleTypeId, minutes);
                String breakdown = pricingEngine.getCalculationBreakdown(vehicleTypeId, minutes);

                Alert result = new Alert(Alert.AlertType.INFORMATION);
                result.setTitle("Résultat du calcul");
                result.setHeaderText(String.format("Prix pour %d minutes: %,.0f GNF", minutes, price));
                result.setContentText(breakdown);
                result.showAndWait();
            } catch (NumberFormatException e) {
                AlertUtil.showError("Veuillez entrer un nombre valide");
            }
        });
    }

    @FXML
    private void handleRefresh() {
        loadStatistics();
        loadAllTiers();
        AlertUtil.showInfo("🔄 Données actualisées!");
    }

    private String getVehicleIcon(int typeId) {
        return switch (typeId) {
            case 1 -> "🚗";
            case 2 -> "🏍️";
            case 3 -> "🚚";
            case 4 -> "🚐";
            case 5 -> "🚌";
            default -> "🚙";
        };
    }

    private String getVehicleName(int typeId) {
        return switch (typeId) {
            case 1 -> "VOITURE";
            case 2 -> "MOTO";
            case 3 -> "CAMION";
            case 4 -> "VAN";
            case 5 -> "BUS";
            default -> "VÉHICULE";
        };
    }
}
