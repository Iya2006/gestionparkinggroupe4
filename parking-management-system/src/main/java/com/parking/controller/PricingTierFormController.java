package com.parking.controller;

import com.parking.model.PricingTier;
import com.parking.model.VehicleType;
import com.parking.service.VehicleService;
import com.parking.dao.impl.PricingTierDAOImpl;
import com.parking.util.AlertUtil;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.stage.Stage;

import java.math.BigDecimal;

/**
 * Contrôleur pour le formulaire d'ajout/édition de paliers tarifaires
 */
public class PricingTierFormController {

    @FXML
    private ComboBox<VehicleType> vehicleTypeCombo;
    @FXML
    private TextField tierNameField;
    @FXML
    private Spinner<Integer> durationFromSpinner;
    @FXML
    private Spinner<Integer> durationToSpinner;
    @FXML
    private CheckBox unlimitedCheckBox;
    @FXML
    private TextField rateAmountField;
    @FXML
    private ComboBox<String> rateTypeCombo;
    @FXML
    private TextField dailyMaxField;
    @FXML
    private Spinner<Integer> gracePeriodSpinner;
    @FXML
    private Spinner<Integer> prioritySpinner;
    @FXML
    private CheckBox activeCheckBox;
    @FXML
    private Button saveButton;
    @FXML
    private Button cancelButton;

    private final VehicleService vehicleService = new VehicleService();
    private final PricingTierDAOImpl pricingTierDAO = new PricingTierDAOImpl();

    private PricingTier currentTier;
    private boolean saved = false;

    @FXML
    public void initialize() {
        setupVehicleTypeCombo();
        setupRateTypeCombo();
        setupSpinners();
        setupUnlimitedCheckBox();

        // Valeurs par défaut
        activeCheckBox.setSelected(true);
        gracePeriodSpinner.getValueFactory().setValue(0); // Par défaut 0 min de grâce (payant dès le début)
        prioritySpinner.getValueFactory().setValue(1);
        rateTypeCombo.setValue("HOURLY");
    }

    private void setupVehicleTypeCombo() {
        vehicleTypeCombo.setItems(FXCollections.observableArrayList(
                vehicleService.getAllVehicleTypes()));

        vehicleTypeCombo.setCellFactory(lv -> new ListCell<VehicleType>() {
            @Override
            protected void updateItem(VehicleType item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? "" : getVehicleIcon(item.getIdType()) + " " + item.getNomType());
            }
        });

        vehicleTypeCombo.setButtonCell(new ListCell<VehicleType>() {
            @Override
            protected void updateItem(VehicleType item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? "Sélectionner un type" : getVehicleIcon(item.getIdType()) + " " + item.getNomType());
            }
        });
    }

    private void setupRateTypeCombo() {
        rateTypeCombo.setItems(FXCollections.observableArrayList("FLAT", "HOURLY"));

        rateTypeCombo.setCellFactory(lv -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (!empty && item != null) {
                    setText("FLAT".equals(item) ? "💰 Forfait" : "⏱️ Par heure");
                }
            }
        });

        rateTypeCombo.setButtonCell(new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (!empty && item != null) {
                    setText("FLAT".equals(item) ? "💰 Forfait" : "⏱️ Par heure");
                }
            }
        });
    }

    private void setupSpinners() {
        durationFromSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 10000, 0, 1));
        durationToSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10000, 60, 1));
        gracePeriodSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 120, 15, 5));
        prioritySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 1, 1));

        // Rendre les spinners éditables
        durationFromSpinner.setEditable(true);
        durationToSpinner.setEditable(true);
        gracePeriodSpinner.setEditable(true);
        prioritySpinner.setEditable(true);
    }

    private void setupUnlimitedCheckBox() {
        unlimitedCheckBox.selectedProperty().addListener((obs, oldVal, newVal) -> {
            durationToSpinner.setDisable(newVal);
            if (newVal) {
                durationToSpinner.getValueFactory().setValue(null);
            }
        });
    }

    public void setTier(PricingTier tier) {
        this.currentTier = tier;

        if (tier != null) {
            // Mode édition ou nouvel ajout
            VehicleType vehicleType = vehicleService.getAllVehicleTypes().stream()
                    .filter(vt -> vt.getIdType() == tier.getIdVehicleType())
                    .findFirst()
                    .orElse(null);

            vehicleTypeCombo.setValue(vehicleType);
            tierNameField.setText(tier.getTierName() != null ? tier.getTierName() : "");

            if (tier.getDurationFromMinutes() != null) {
                durationFromSpinner.getValueFactory().setValue(tier.getDurationFromMinutes());
            }

            if (tier.getDurationToMinutes() != null) {
                durationToSpinner.getValueFactory().setValue(tier.getDurationToMinutes());
                unlimitedCheckBox.setSelected(false);
            } else {
                unlimitedCheckBox.setSelected(true);
            }

            // CORRECTION CRITIQUE (Null Checks)
            if (tier.getRateAmount() != null) {
                rateAmountField.setText(tier.getRateAmount().toString());
            } else {
                rateAmountField.setText("");
            }

            if (tier.getRateType() != null) {
                rateTypeCombo.setValue(tier.getRateType());
            }

            if (tier.getDailyMaximum() != null) {
                dailyMaxField.setText(tier.getDailyMaximum().toString());
            } else {
                dailyMaxField.setText("");
            }

            if (tier.getGracePeriodMinutes() != null) {
                gracePeriodSpinner.getValueFactory().setValue(tier.getGracePeriodMinutes());
            }

            if (tier.getPriority() != null) {
                prioritySpinner.getValueFactory().setValue(tier.getPriority());
            }

            if (tier.getActive() != null) {
                activeCheckBox.setSelected(tier.getActive());
            }
        }
    }

    @FXML
    private void handleSave() {
        if (!validateForm()) {
            return;
        }

        try {
            if (currentTier == null) {
                currentTier = new PricingTier();
            }

            // Récupérer les valeurs du formulaire
            currentTier.setIdVehicleType(vehicleTypeCombo.getValue().getIdType());
            currentTier.setTierName(tierNameField.getText().trim());
            currentTier.setDurationFromMinutes(durationFromSpinner.getValue());

            if (unlimitedCheckBox.isSelected()) {
                currentTier.setDurationToMinutes(null);
            } else {
                currentTier.setDurationToMinutes(durationToSpinner.getValue());
            }

            currentTier.setRateAmount(new BigDecimal(rateAmountField.getText().trim()));
            currentTier.setRateType(rateTypeCombo.getValue());

            if (!dailyMaxField.getText().trim().isEmpty()) {
                currentTier.setDailyMaximum(new BigDecimal(dailyMaxField.getText().trim()));
            }

            currentTier.setGracePeriodMinutes(gracePeriodSpinner.getValue());
            currentTier.setPriority(prioritySpinner.getValue());
            currentTier.setActive(activeCheckBox.isSelected());

            // Sauvegarder
            if (currentTier.getIdTier() == null) {
                pricingTierDAO.save(currentTier);
                AlertUtil.showSuccess("✅ Palier tarifaire créé avec succès!");
            } else {
                pricingTierDAO.update(currentTier);
                AlertUtil.showSuccess("✅ Palier tarifaire modifié avec succès!");
            }

            saved = true;
            closeWindow();

        } catch (NumberFormatException e) {
            AlertUtil.showError("Erreur de format numérique. Vérifiez les montants.");
        } catch (Exception e) {
            AlertUtil.showError("Erreur lors de la sauvegarde: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private boolean validateForm() {
        if (vehicleTypeCombo.getValue() == null) {
            AlertUtil.showWarning("Veuillez sélectionner un type de véhicule");
            return false;
        }

        if (tierNameField.getText().trim().isEmpty()) {
            AlertUtil.showWarning("Veuillez entrer un nom pour ce palier");
            return false;
        }

        if (rateAmountField.getText().trim().isEmpty()) {
            AlertUtil.showWarning("Veuillez entrer un montant");
            return false;
        }

        try {
            BigDecimal amount = new BigDecimal(rateAmountField.getText().trim());
            if (amount.compareTo(BigDecimal.ZERO) < 0) {
                AlertUtil.showWarning("Le montant doit être positif");
                return false;
            }
        } catch (NumberFormatException e) {
            AlertUtil.showWarning("Le montant doit être un nombre valide");
            return false;
        }

        if (!unlimitedCheckBox.isSelected()) {
            if (durationToSpinner.getValue() <= durationFromSpinner.getValue()) {
                AlertUtil.showWarning("La durée de fin doit être supérieure à la durée de début");
                return false;
            }
        }

        return true;
    }

    @FXML
    private void handleCancel() {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        stage.close();
    }

    public boolean isSaved() {
        return saved;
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
}
