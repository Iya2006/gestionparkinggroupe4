package com.parking.controller;

import com.parking.dao.impl.ZoneDAOImpl;
import com.parking.model.Zone;
import com.parking.util.AlertUtil;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ZoneFormController {

    @FXML
    private TextField nameField;
    @FXML
    private TextField capacityField;

    private boolean saveClicked = false;
    private final ZoneDAOImpl zoneDAO = new ZoneDAOImpl();

    public boolean isSaveClicked() {
        return saveClicked;
    }

    @FXML
    private void handleSave() {
        if (isInputValid()) {
            String name = nameField.getText();
            int capacity = Integer.parseInt(capacityField.getText());

            Zone newZone = Zone.builder()
                    .nomZone(name)
                    .description("Zone " + name)
                    .capaciteTotale(capacity)
                    .statut("ACTIVE")
                    .build();

            zoneDAO.save(newZone);
            saveClicked = true;
            closeDialog();
        }
    }

    @FXML
    private void handleCancel() {
        closeDialog();
    }

    private void closeDialog() {
        ((Stage) nameField.getScene().getWindow()).close();
    }

    private boolean isInputValid() {
        String errorMessage = "";

        if (nameField.getText() == null || nameField.getText().trim().isEmpty()) {
            errorMessage += "Le nom de la zone est invalide !\n";
        }

        if (capacityField.getText() == null || capacityField.getText().trim().isEmpty()) {
            errorMessage += "La capacité est requise !\n";
        } else {
            try {
                int cap = Integer.parseInt(capacityField.getText());
                if (cap <= 0) {
                    errorMessage += "La capacité doit être supérieure à 0 !\n";
                }
            } catch (NumberFormatException e) {
                errorMessage += "La capacité doit être un nombre entier !\n";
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
