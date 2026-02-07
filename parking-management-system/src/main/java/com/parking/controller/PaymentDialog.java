package com.parking.controller;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import com.parking.model.ParkingSession;
import com.parking.model.Payment;
import com.parking.util.QRCodeGenerator;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

/**
 * Dialog moderne et premium pour le paiement
 */
public class PaymentDialog {

        private String selectedMode = "ESPECES";
        private double montantPaye = 0;
        private boolean confirmed = false;

        public static class PaymentResult {
                public boolean confirmed;
                public String mode;
                public double montantPaye;

                public PaymentResult(boolean confirmed, String mode, double montantPaye) {
                        this.confirmed = confirmed;
                        this.mode = mode;
                        this.montantPaye = montantPaye;
                }
        }

        public static PaymentResult show(ParkingSession session, double montantDu) {
                PaymentDialog dialog = new PaymentDialog();
                return dialog.showDialog(session, montantDu);
        }

        private PaymentResult showDialog(ParkingSession session, double montantDu) {
                Stage stage = new Stage();
                stage.initModality(Modality.APPLICATION_MODAL);
                stage.initStyle(StageStyle.UTILITY);
                stage.setTitle("💳 Paiement");

                VBox root = new VBox(12);
                root.setPadding(new Insets(18));
                root.setStyle(
                                "-fx-background-color: linear-gradient(to bottom right, #11998e 0%, #38ef7d 100%);");

                // Titre
                Label title = new Label("💰 PAIEMENT DU STATIONNEMENT");
                title.setStyle(
                                "-fx-font-size: 20px; " +
                                                "-fx-font-weight: bold; " +
                                                "-fx-text-fill: white; " +
                                                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0, 0, 2);");

                // Card principale
                VBox card = new VBox(12);
                card.setPadding(new Insets(18));
                card.setStyle(
                                "-fx-background-color: white; " +
                                                "-fx-background-radius: 15; " +
                                                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 15, 0, 0, 5);");

                // Infos véhicule
                VBox infoBox = new VBox(8);

                // Calculer la durée manuellement
                long dureeMinutes = java.time.Duration.between(
                                session.getHeureEntree(),
                                java.time.LocalDateTime.now()).toMinutes();

                String vehiculePlaque = session.getVehicule() != null
                                && session.getVehicule().getImmatriculation() != null
                                                ? session.getVehicule().getImmatriculation()
                                                : "N/A";

                addInfoRow(infoBox, "🚗 Véhicule:", vehiculePlaque);
                addInfoRow(infoBox, "⏱️ Durée:", dureeMinutes + " minutes");

                // Montant dû - GROS et visible
                VBox montantBox = new VBox(5);
                montantBox.setAlignment(Pos.CENTER);
                montantBox.setPadding(new Insets(12, 0, 12, 0));
                montantBox.setStyle(
                                "-fx-background-color: #f0f9ff; " +
                                                "-fx-background-radius: 10; " +
                                                "-fx-border-color: #0ea5e9; " +
                                                "-fx-border-width: 2; " +
                                                "-fx-border-radius: 10;");

                Label montantLabel = new Label("MONTANT À PAYER");
                montantLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #0369a1; -fx-font-weight: bold;");

                Label montantValue = new Label(String.format("%,.0f GNF", montantDu));
                montantValue.setStyle(
                                "-fx-font-size: 36px; " +
                                                "-fx-font-weight: bold; " +
                                                "-fx-text-fill: #0ea5e9;");

                montantBox.getChildren().addAll(montantLabel, montantValue);

                // Mode de paiement - Boutons colorés
                Label modeLabel = new Label("💳 Mode de Paiement:");
                modeLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #333;");

                HBox modeButtons = new HBox(10);
                modeButtons.setAlignment(Pos.CENTER);

                ToggleGroup modeGroup = new ToggleGroup();

                ToggleButton especes = createModeButton("💵 ESPÈCES", "#10b981", modeGroup);
                ToggleButton carte = createModeButton("💳 CARTE", "#3b82f6", modeGroup);
                ToggleButton mobile = createModeButton("📱 MOBILE MONEY", "#8b5cf6", modeGroup);

                especes.setSelected(true);
                selectedMode = "ESPECES";

                especes.setOnAction(e -> selectedMode = "ESPECES");
                carte.setOnAction(e -> selectedMode = "CARTE_BANCAIRE");
                mobile.setOnAction(e -> selectedMode = "MOBILE_MONEY");

                modeButtons.getChildren().addAll(especes, carte, mobile);

                // Montant payé
                Label payeLabel = new Label("💰 Montant Payé:");
                payeLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #333;");

                TextField payeField = new TextField(String.format("%.0f", montantDu));
                payeField.setStyle(
                                "-fx-font-size: 20px; " +
                                                "-fx-font-weight: bold; " +
                                                "-fx-padding: 12; " +
                                                "-fx-background-radius: 8; " +
                                                "-fx-border-color: #d1d5db; " +
                                                "-fx-border-radius: 8; " +
                                                "-fx-border-width: 2;");
                payeField.setPromptText("Entrez le montant");

                // Monnaie rendue - Calcul dynamique
                Label monnaieLabel = new Label("Monnaie à rendre:");
                monnaieLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #666;");

                Label monnaieValue = new Label("0 GNF");
                monnaieValue.setStyle(
                                "-fx-font-size: 24px; " +
                                                "-fx-font-weight: bold; " +
                                                "-fx-text-fill: #059669;");

                payeField.textProperty().addListener((obs, old, newVal) -> {
                        try {
                                double paye = Double.parseDouble(newVal.replaceAll("[^0-9.]", ""));
                                double monnaie = Math.max(0, paye - montantDu);
                                monnaieValue.setText(String.format("%,.0f GNF", monnaie));
                                monnaieValue.setStyle(
                                                "-fx-font-size: 24px; " +
                                                                "-fx-font-weight: bold; " +
                                                                "-fx-text-fill: "
                                                                + (monnaie >= 0 ? "#059669" : "#dc2626") + ";");
                        } catch (Exception e) {
                                monnaieValue.setText("0 GNF");
                        }
                });

                VBox monnaieBox = new VBox(5);
                monnaieBox.setAlignment(Pos.CENTER);
                monnaieBox.setPadding(new Insets(12));
                monnaieBox.setStyle(
                                "-fx-background-color: #f0fdf4; " +
                                                "-fx-background-radius: 8; " +
                                                "-fx-border-color: #10b981; " +
                                                "-fx-border-width: 2; " +
                                                "-fx-border-radius: 8;");
                monnaieBox.getChildren().addAll(monnaieLabel, monnaieValue);

                card.getChildren().addAll(
                                infoBox,
                                montantBox,
                                modeLabel,
                                modeButtons,
                                payeLabel,
                                payeField,
                                monnaieBox);

                // Boutons d'action
                HBox buttons = new HBox(15);
                buttons.setAlignment(Pos.CENTER);

                Button confirmBtn = new Button("✅ CONFIRMER LE PAIEMENT");
                confirmBtn.setStyle(
                                "-fx-background-color: #10b981; " +
                                                "-fx-text-fill: white; " +
                                                "-fx-font-size: 14px; " +
                                                "-fx-font-weight: bold; " +
                                                "-fx-padding: 12 30; " +
                                                "-fx-background-radius: 10; " +
                                                "-fx-cursor: hand;");
                confirmBtn.setOnMouseEntered(e -> confirmBtn.setStyle(
                                "-fx-background-color: #059669; " +
                                                "-fx-text-fill: white; " +
                                                "-fx-font-size: 14px; " +
                                                "-fx-font-weight: bold; " +
                                                "-fx-padding: 12 30; " +
                                                "-fx-background-radius: 10; " +
                                                "-fx-cursor: hand; " +
                                                "-fx-effect: dropshadow(gaussian, rgba(16,185,129,0.5), 15, 0, 0, 5);"));
                confirmBtn.setOnMouseExited(e -> confirmBtn.setStyle(
                                "-fx-background-color: #10b981; " +
                                                "-fx-text-fill: white; " +
                                                "-fx-font-size: 14px; " +
                                                "-fx-font-weight: bold; " +
                                                "-fx-padding: 12 30; " +
                                                "-fx-background-radius: 10; " +
                                                "-fx-cursor: hand;"));
                confirmBtn.setOnAction(e -> {
                        try {
                                montantPaye = Double.parseDouble(payeField.getText().replaceAll("[^0-9.]", ""));
                                if (montantPaye < montantDu) {
                                        com.parking.util.AlertUtil.showError("Le montant payé est insuffisant !");
                                        return;
                                }
                                confirmed = true;
                                stage.close();
                        } catch (Exception ex) {
                                com.parking.util.AlertUtil.showError("Montant invalide !");
                        }
                });

                Button cancelBtn = new Button("Annuler");
                cancelBtn.setStyle(
                                "-fx-background-color: #ef4444; " +
                                                "-fx-text-fill: white; " +
                                                "-fx-font-size: 13px; " +
                                                "-fx-font-weight: bold; " +
                                                "-fx-padding: 12 25; " +
                                                "-fx-background-radius: 10; " +
                                                "-fx-cursor: hand;");
                cancelBtn.setOnMouseEntered(e -> cancelBtn.setStyle(
                                "-fx-background-color: #dc2626; " +
                                                "-fx-text-fill: white; " +
                                                "-fx-font-size: 13px; " +
                                                "-fx-font-weight: bold; " +
                                                "-fx-padding: 12 25; " +
                                                "-fx-background-radius: 10; " +
                                                "-fx-cursor: hand;"));
                cancelBtn.setOnMouseExited(e -> cancelBtn.setStyle(
                                "-fx-background-color: #ef4444; " +
                                                "-fx-text-fill: white; " +
                                                "-fx-font-size: 13px; " +
                                                "-fx-font-weight: bold; " +
                                                "-fx-padding: 12 25; " +
                                                "-fx-background-radius: 10; " +
                                                "-fx-cursor: hand;"));
                cancelBtn.setOnAction(e -> {
                        confirmed = false;
                        stage.close();
                });

                buttons.getChildren().addAll(confirmBtn, cancelBtn);

                root.getChildren().addAll(title, card, buttons);

                Scene scene = new Scene(root, 480, 640);
                stage.setScene(scene);
                stage.setResizable(false);
                stage.showAndWait();

                return new PaymentResult(confirmed, selectedMode, montantPaye);
        }

        private ToggleButton createModeButton(String text, String color, ToggleGroup group) {
                ToggleButton btn = new ToggleButton(text);
                btn.setToggleGroup(group);
                btn.setStyle(
                                "-fx-background-color: white; " +
                                                "-fx-text-fill: " + color + "; " +
                                                "-fx-font-size: 12px; " +
                                                "-fx-font-weight: bold; " +
                                                "-fx-padding: 10 16; " +
                                                "-fx-background-radius: 8; " +
                                                "-fx-border-color: " + color + "; " +
                                                "-fx-border-width: 2; " +
                                                "-fx-border-radius: 8; " +
                                                "-fx-cursor: hand;");

                btn.selectedProperty().addListener((obs, old, selected) -> {
                        if (selected) {
                                btn.setStyle(
                                                "-fx-background-color: " + color + "; " +
                                                                "-fx-text-fill: white; " +
                                                                "-fx-font-size: 12px; " +
                                                                "-fx-font-weight: bold; " +
                                                                "-fx-padding: 10 16; " +
                                                                "-fx-background-radius: 8; " +
                                                                "-fx-border-color: " + color + "; " +
                                                                "-fx-border-width: 2; " +
                                                                "-fx-border-radius: 8; " +
                                                                "-fx-cursor: hand; " +
                                                                "-fx-effect: dropshadow(gaussian, " + color
                                                                + "80, 10, 0, 0, 3);");
                        } else {
                                btn.setStyle(
                                                "-fx-background-color: white; " +
                                                                "-fx-text-fill: " + color + "; " +
                                                                "-fx-font-size: 12px; " +
                                                                "-fx-font-weight: bold; " +
                                                                "-fx-padding: 10 16; " +
                                                                "-fx-background-radius: 8; " +
                                                                "-fx-border-color: " + color + "; " +
                                                                "-fx-border-width: 2; " +
                                                                "-fx-border-radius: 8; " +
                                                                "-fx-cursor: hand;");
                        }
                });

                return btn;
        }

        private static void addInfoRow(VBox parent, String label, String value) {
                HBox row = new HBox(10);
                row.setAlignment(Pos.CENTER_LEFT);

                Label labelLbl = new Label(label);
                labelLbl.setStyle(
                                "-fx-font-size: 14px; " +
                                                "-fx-text-fill: #666; " +
                                                "-fx-font-weight: bold;");

                Label valueLbl = new Label(value);
                valueLbl.setStyle(
                                "-fx-font-size: 14px; " +
                                                "-fx-text-fill: #333; " +
                                                "-fx-font-weight: bold;");

                row.getChildren().addAll(labelLbl, valueLbl);
                parent.getChildren().add(row);
        }

        public static void showReceipt(ParkingSession session, Payment payment, String receiptPath) {
                Stage dialog = new Stage();
                dialog.initModality(Modality.APPLICATION_MODAL);
                dialog.initStyle(StageStyle.UTILITY);
                dialog.setTitle("🧾 Reçu de Paiement");

                VBox root = new VBox(10); // Spacing réduit
                root.setPadding(new Insets(15)); // Padding réduit
                root.setAlignment(Pos.CENTER);
                root.setStyle(
                                "-fx-background-color: linear-gradient(to bottom, #f093fb 0%, #f5576c 100%);");

                // Titre
                Label title = new Label("✅ PAIEMENT RÉUSSI");
                title.setStyle(
                                "-fx-font-size: 24px; " + // Taille réduite
                                                "-fx-font-weight: bold; " +
                                                "-fx-text-fill: white; " +
                                                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0, 0, 2);");

                // Card
                VBox card = new VBox(15); // Spacing réduit
                card.setPadding(new Insets(20)); // Padding réduit
                card.setAlignment(Pos.CENTER);
                card.setStyle(
                                "-fx-background-color: white; " +
                                                "-fx-background-radius: 15; " +
                                                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 15, 0, 0, 5);");

                // QR Code
                try {
                        BufferedImage qrImage = QRCodeGenerator
                                        .generatePaymentQRCode(payment.getReferenceTransaction());
                        if (qrImage != null) {
                                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                ImageIO.write(qrImage, "png", baos);
                                Image fxImage = new Image(new ByteArrayInputStream(baos.toByteArray()));

                                ImageView qrView = new ImageView(fxImage);
                                qrView.setFitWidth(100); // Encore réduit
                                qrView.setFitHeight(100);
                                card.getChildren().add(qrView);
                        }
                } catch (Exception e) {
                        e.printStackTrace();
                }

                // Référence
                Label ref = new Label("Réf: " + payment.getReferenceTransaction());
                ref.setStyle(
                                "-fx-font-size: 12px; " +
                                                "-fx-font-weight: bold; " +
                                                "-fx-text-fill: #f5576c;");

                // Montant
                Label montant = new Label(String.format("%,.0f GNF", payment.getMontantDu()));
                montant.setStyle(
                                "-fx-font-size: 32px; " + // Taille réduite
                                                "-fx-font-weight: bold; " +
                                                "-fx-text-fill: #10b981;");

                // Monnaie
                double monnaie = payment.getMontantRendu().doubleValue();
                if (monnaie > 0) {
                        Label monnaieLabel = new Label(String.format("Monnaie rendue: %,.0f GNF", monnaie));
                        monnaieLabel.setStyle(
                                        "-fx-font-size: 14px; " +
                                                        "-fx-font-weight: bold; " +
                                                        "-fx-text-fill: #059669;");
                        card.getChildren().add(monnaieLabel);
                }

                card.getChildren().addAll(ref, montant);

                // Boutons
                HBox buttons = new HBox(10);
                buttons.setAlignment(Pos.CENTER);

                Button openBtn = new Button("🖨️ Ouvrir Reçu PDF");
                openBtn.setStyle(
                                "-fx-background-color: #f5576c; " +
                                                "-fx-text-fill: white; " +
                                                "-fx-font-size: 12px; " +
                                                "-fx-font-weight: bold; " +
                                                "-fx-padding: 8 20; " +
                                                "-fx-background-radius: 8; " +
                                                "-fx-cursor: hand;");
                openBtn.setOnAction(e -> {
                        com.parking.util.TicketGenerator.openPDF(receiptPath);
                        dialog.close();
                });

                Button closeBtn = new Button("Fermer");
                closeBtn.setStyle(
                                "-fx-background-color: white; " +
                                                "-fx-text-fill: #333; " +
                                                "-fx-font-size: 12px; " +
                                                "-fx-font-weight: bold; " +
                                                "-fx-padding: 8 20; " +
                                                "-fx-background-radius: 8; " +
                                                "-fx-cursor: hand;");
                closeBtn.setOnAction(e -> dialog.close());

                buttons.getChildren().addAll(openBtn, closeBtn);

                root.getChildren().addAll(title, card, buttons);

                // Taille de fenêtre réduite fixée
                Scene scene = new Scene(root, 400, 520);
                dialog.setScene(scene);
                dialog.setResizable(false);
                dialog.showAndWait();
        }
}
