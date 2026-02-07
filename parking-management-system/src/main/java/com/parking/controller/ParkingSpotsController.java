package com.parking.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import com.parking.dao.impl.ParkingSpotDAOImpl;
import com.parking.dao.impl.ZoneDAOImpl;
import com.parking.model.ParkingSpot;
import com.parking.model.Zone;
import com.parking.util.AlertUtil;

import java.util.List;

public class ParkingSpotsController {

    @FXML
    private HBox statsContainer;
    @FXML
    private FlowPane spotsFlowPane;

    private final ParkingSpotDAOImpl spotDAO = new ParkingSpotDAOImpl();
    private final ZoneDAOImpl zoneDAO = new ZoneDAOImpl();

    @FXML
    public void initialize() {
        refresh();
    }

    private void refresh() {
        loadStats();
        loadSpots();
    }

    private void loadStats() {
        if (statsContainer == null)
            return;
        statsContainer.getChildren().clear();

        List<Zone> zones = zoneDAO.findAllWithStats();

        // 1. Carte Globale
        int totalCap = zones.stream().mapToInt(Zone::getCapaciteTotale).sum();
        int totalOcc = zones.stream().mapToInt(Zone::getPlacesOccupees).sum();
        double progress = totalCap > 0 ? (double) totalOcc / totalCap : 0;

        VBox globalCard = createGlobalCard(totalOcc, totalCap, progress);
        statsContainer.getChildren().add(globalCard);

        // 2. Cartes par Zone
        for (Zone z : zones) {
            statsContainer.getChildren().add(createZoneCard(z));
        }
    }

    private VBox createGlobalCard(int occupied, int total, double progress) {
        VBox card = new VBox();
        card.getStyleClass().add("card");
        card.setPrefWidth(250);

        Label title = new Label("Statut Global");
        title.setStyle("-fx-font-weight: bold; -fx-padding: 0 0 10 0;");

        ProgressBar pb = new ProgressBar(progress);
        pb.setMaxWidth(Double.MAX_VALUE);
        pb.setStyle("-fx-accent: #4e73df; -fx-pref-height: 15;");

        HBox bottom = new HBox();
        bottom.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
        bottom.setStyle("-fx-padding: 5 0 0 0;");
        Label desc = new Label(String.format("%d%% Occupé (%d/%d)", (int) (progress * 100), occupied, total));
        desc.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d;");
        bottom.getChildren().add(desc);

        card.getChildren().addAll(title, pb, bottom);
        return card;
    }

    private VBox createZoneCard(Zone z) {
        VBox card = new VBox();
        card.getStyleClass().add("card");
        card.setPrefWidth(250);

        Label title = new Label(z.getNomZone());
        title.setStyle("-fx-font-weight: bold; -fx-padding: 0 0 10 0;");

        Label numbers = new Label(String.format("%d / %d", z.getPlacesOccupees(), z.getCapaciteTotale()));
        numbers.setStyle("-fx-font-size: 24px; -fx-text-fill: "
                + (z.getPlacesOccupees() >= z.getCapaciteTotale() ? "#e74c3c" : "#27ae60")
                + "; -fx-font-weight: bold;");

        Label desc = new Label("Places occupées");
        desc.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d;");

        card.getChildren().addAll(title, numbers, desc);
        return card;
    }

    private void loadSpots() {
        if (spotsFlowPane == null)
            return;
        spotsFlowPane.getChildren().clear();

        List<ParkingSpot> spots = spotDAO.findAll();
        for (ParkingSpot spot : spots) {
            VBox spotBox = new VBox(5);
            spotBox.setAlignment(javafx.geometry.Pos.CENTER);
            spotBox.setMinWidth(60);
            spotBox.setPrefWidth(80);
            spotBox.setPadding(new javafx.geometry.Insets(10));
            spotBox.setStyle("-fx-background-radius: 5;");

            String color = "#27ae60"; // LIBRE
            if ("OCCUPEE".equals(spot.getStatut()))
                color = "#e74c3c";
            else if ("RESERVEE".equals(spot.getStatut()))
                color = "#f39c12";
            else if ("HORS_SERVICE".equals(spot.getStatut()))
                color = "#95a5a6";

            spotBox.setStyle(spotBox.getStyle() + "-fx-background-color: " + color + ";");

            Label nameLabel = new Label(spot.getNumeroPlace());
            nameLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 13px;");

            Label zoneLabel = new Label(spot.getNomZone());
            zoneLabel.setStyle("-fx-text-fill: rgba(255,255,255,0.8); -fx-font-size: 10px;");

            spotBox.getChildren().addAll(nameLabel, zoneLabel);
            Tooltip.install(spotBox, new Tooltip("Place: " + spot.getNumeroPlace() + "\nZone: " + spot.getNomZone()
                    + "\nStatut: " + spot.getStatut()));

            spotsFlowPane.getChildren().add(spotBox);
        }
    }

    @FXML
    private void handleAddZone() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/fxml/zone-form.fxml"));
            javafx.scene.layout.StackPane page = loader.load();
            javafx.stage.Stage dialogStage = new javafx.stage.Stage();
            dialogStage.setTitle("Nouvelle Zone");
            dialogStage.initModality(javafx.stage.Modality.WINDOW_MODAL);
            dialogStage.initOwner(statsContainer.getScene().getWindow());
            javafx.scene.Scene scene = new javafx.scene.Scene(page);
            scene.setFill(javafx.scene.paint.Color.TRANSPARENT);
            dialogStage.setScene(scene);

            // Applique le style transparent au stage pour que les coins arrondis
            // fonctionnent
            dialogStage.initStyle(javafx.stage.StageStyle.TRANSPARENT);

            ZoneFormController controller = loader.getController();
            dialogStage.showAndWait();

            if (controller.isSaveClicked()) {
                refresh();
                AlertUtil.showSuccess("✅ Zone créée avec succès !");
            }
        } catch (java.io.IOException e) {
            e.printStackTrace();
            AlertUtil.showError("Erreur d'ouverture : " + e.getMessage());
        }
    }

    @FXML
    private void handleAddSpots() {
        if (zoneDAO.findAllWithStats().isEmpty()) {
            AlertUtil.showError("⚠️ Aucune zone disponible. Créez d'abord une zone.");
            return;
        }

        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/fxml/spots-form.fxml"));
            javafx.scene.layout.StackPane page = loader.load();
            javafx.stage.Stage dialogStage = new javafx.stage.Stage();
            dialogStage.setTitle("Ajout de Places");
            dialogStage.initModality(javafx.stage.Modality.WINDOW_MODAL);
            dialogStage.initOwner(statsContainer.getScene().getWindow());
            javafx.scene.Scene scene = new javafx.scene.Scene(page);
            scene.setFill(javafx.scene.paint.Color.TRANSPARENT);
            dialogStage.setScene(scene);

            // Applique le style transparent au stage
            dialogStage.initStyle(javafx.stage.StageStyle.TRANSPARENT);

            SpotsFormController controller = loader.getController();
            dialogStage.showAndWait();

            if (controller.isSaveClicked()) {
                refresh();
            }
        } catch (java.io.IOException e) {
            e.printStackTrace();
            AlertUtil.showError("Erreur d'ouverture : " + e.getMessage());
        }
    }
}
