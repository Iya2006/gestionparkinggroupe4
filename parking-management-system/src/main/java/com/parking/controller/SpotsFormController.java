package com.parking.controller;

import com.parking.dao.impl.ParkingSpotDAOImpl;
import com.parking.dao.impl.ZoneDAOImpl;
import com.parking.model.ParkingSpot;
import com.parking.model.Zone;
import com.parking.util.AlertUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.util.List;

public class SpotsFormController {

    @FXML
    private ComboBox<Zone> zoneCombo;
    @FXML
    private TextField countField;

    private boolean saveClicked = false;
    private final ZoneDAOImpl zoneDAO = new ZoneDAOImpl();
    private final ParkingSpotDAOImpl spotDAO = new ParkingSpotDAOImpl();

    @FXML
    public void initialize() {
        List<Zone> zones = zoneDAO.findAllWithStats();
        zoneCombo.setItems(FXCollections.observableArrayList(zones));

        zoneCombo.setConverter(new StringConverter<Zone>() {
            @Override
            public String toString(Zone object) {
                return object != null ? object.getNomZone() : "";
            }

            @Override
            public Zone fromString(String string) {
                return zoneCombo.getItems().stream().filter(z -> z.getNomZone().equals(string)).findFirst()
                        .orElse(null);
            }
        });
    }

    public boolean isSaveClicked() {
        return saveClicked;
    }

    public void setSelectedZone(Zone zone) {
        if (zone != null) {
            // Find the matching zone in the items to ensure selection works
            // (equals/hashcode dependent, or instance dependent)
            for (Zone z : zoneCombo.getItems()) {
                if (z.getIdZone() == zone.getIdZone()) {
                    zoneCombo.setValue(z);
                    break;
                }
            }
        }
    }

    @FXML
    private void handleSave() {
        if (isInputValid()) {
            Zone zone = zoneCombo.getValue();
            int count = Integer.parseInt(countField.getText());

            for (int i = 1; i <= count; i++) {
                ParkingSpot p = ParkingSpot.builder()
                        .numeroPlace(zone.getNomZone().substring(0, 1) + "-"
                                + System.currentTimeMillis() % 10000 + "-" + i)
                        .idZone(zone.getIdZone())
                        .typePlace("STANDARD")
                        .statut("LIBRE")
                        .build();
                spotDAO.save(p);
            }

            AlertUtil.showSuccess(count + " places ajoutées à la zone " + zone.getNomZone());
            saveClicked = true;
            closeDialog();
        }
    }

    @FXML
    private void handleCancel() {
        closeDialog();
    }

    private void closeDialog() {
        ((Stage) countField.getScene().getWindow()).close();
    }

    private boolean isInputValid() {
        String errorMessage = "";

        if (zoneCombo.getValue() == null) {
            errorMessage += "Veuillez sélectionner une zone !\n";
        }

        if (countField.getText() == null || countField.getText().trim().isEmpty()) {
            errorMessage += "Le nombre de places est requis !\n";
        } else {
            try {
                int count = Integer.parseInt(countField.getText());
                if (count <= 0) {
                    errorMessage += "Le nombre doit être supérieur à 0 !\n";
                }
            } catch (NumberFormatException e) {
                errorMessage += "Le nombre doit être un entier valide !\n";
            }
        }

        if (errorMessage.isEmpty()) {
            return true;
        } else {
            AlertUtil.showError(errorMessage);
            return false;
        }
    }
}
