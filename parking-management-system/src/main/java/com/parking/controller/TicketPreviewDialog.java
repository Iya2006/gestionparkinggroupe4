package com.parking.controller;

import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import com.parking.model.ParkingSession;
import com.parking.util.QRCodeGenerator;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import javax.imageio.ImageIO;
import java.io.ByteArrayOutputStream;

/**
 * Popup moderne pour afficher le ticket d'entrée avec QR code
 */
public class TicketPreviewDialog {

        public static void show(ParkingSession session, String ticketPath) {
                Stage dialog = new Stage();
                dialog.initModality(Modality.APPLICATION_MODAL);
                dialog.initStyle(StageStyle.UTILITY);
                dialog.setTitle("🎫 Ticket d'Entrée Généré");

                VBox root = new VBox(20);
                root.setPadding(new Insets(30));
                root.setAlignment(Pos.CENTER);
                root.setStyle(
                                "-fx-background-color: linear-gradient(to bottom, #667eea 0%, #764ba2 100%);" +
                                                "-fx-background-radius: 15;");

                // Titre
                Label title = new Label("✅ TICKET GÉNÉRÉ AVEC SUCCÈS");
                title.setStyle(
                                "-fx-font-size: 24px; " +
                                                "-fx-font-weight: bold; " +
                                                "-fx-text-fill: white; " +
                                                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0, 0, 2);");

                // Card blanche pour les infos
                VBox card = new VBox(15);
                card.setPadding(new Insets(25));
                card.setAlignment(Pos.CENTER);
                card.setStyle(
                                "-fx-background-color: white; " +
                                                "-fx-background-radius: 12; " +
                                                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 15, 0, 0, 5);");

                // QR Code
                try {
                        BufferedImage qrImage = QRCodeGenerator.generateTicketQRCode(
                                        session.getIdStationnement(),
                                        session.getVehicule().getImmatriculation());

                        if (qrImage != null) {
                                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                ImageIO.write(qrImage, "png", baos);
                                Image fxImage = new Image(new ByteArrayInputStream(baos.toByteArray()));

                                ImageView qrView = new ImageView(fxImage);
                                qrView.setFitWidth(180);
                                qrView.setFitHeight(180);
                                qrView.setPreserveRatio(true);

                                VBox qrBox = new VBox(10);
                                qrBox.setAlignment(Pos.CENTER);
                                qrBox.getChildren().add(qrView);

                                Label qrLabel = new Label("Scannez pour identification rapide");
                                qrLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #666;");
                                qrBox.getChildren().add(qrLabel);

                                card.getChildren().add(qrBox);
                        }
                } catch (Exception e) {
                        e.printStackTrace();
                }

                // Numéro de ticket
                Label ticketNum = new Label("N° " + session.getIdStationnement());
                ticketNum.setStyle(
                                "-fx-font-size: 32px; " +
                                                "-fx-font-weight: bold; " +
                                                "-fx-text-fill: #667eea;");

                // Informations
                VBox infoBox = new VBox(8);
                infoBox.setAlignment(Pos.CENTER_LEFT);
                infoBox.setPadding(new Insets(15, 0, 0, 0));

                addInfoRow(infoBox, "🚗 PLAQUE:", session.getVehicule().getImmatriculation());
                addInfoRow(infoBox, "📦 TYPE:", session.getVehicule().getType().getNomType());
                addInfoRow(infoBox, "🅿️ ZONE:", session.getPlace().getNomZone());
                addInfoRow(infoBox, "📍 PLACE:", session.getPlace().getNumeroPlace());
                addInfoRow(infoBox, "📅 DATE:", session.getHeureEntree().format(
                                java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm")));

                card.getChildren().addAll(ticketNum, infoBox);

                // Boutons
                HBox buttons = new HBox(15);
                buttons.setAlignment(Pos.CENTER);
                buttons.setPadding(new Insets(10, 0, 0, 0));

                Button printBtn = new Button("🖨️ Ouvrir PDF");
                printBtn.setStyle(
                                "-fx-background-color: #667eea; " +
                                                "-fx-text-fill: white; " +
                                                "-fx-font-size: 14px; " +
                                                "-fx-font-weight: bold; " +
                                                "-fx-padding: 12 30; " +
                                                "-fx-background-radius: 8; " +
                                                "-fx-cursor: hand;");
                printBtn.setOnMouseEntered(e -> printBtn.setStyle(
                                "-fx-background-color: #5568d3; " +
                                                "-fx-text-fill: white; " +
                                                "-fx-font-size: 14px; " +
                                                "-fx-font-weight: bold; " +
                                                "-fx-padding: 12 30; " +
                                                "-fx-background-radius: 8; " +
                                                "-fx-cursor: hand; " +
                                                "-fx-effect: dropshadow(gaussian, rgba(102,126,234,0.5), 10, 0, 0, 3);"));
                printBtn.setOnMouseExited(e -> printBtn.setStyle(
                                "-fx-background-color: #667eea; " +
                                                "-fx-text-fill: white; " +
                                                "-fx-font-size: 14px; " +
                                                "-fx-font-weight: bold; " +
                                                "-fx-padding: 12 30; " +
                                                "-fx-background-radius: 8; " +
                                                "-fx-cursor: hand;"));
                printBtn.setOnAction(e -> {
                        com.parking.util.TicketGenerator.openPDF(ticketPath);
                        dialog.close();
                });

                Button closeBtn = new Button("Fermer");
                closeBtn.setStyle(
                                "-fx-background-color: #e0e0e0; " +
                                                "-fx-text-fill: #333; " +
                                                "-fx-font-size: 14px; " +
                                                "-fx-font-weight: bold; " +
                                                "-fx-padding: 12 30; " +
                                                "-fx-background-radius: 8; " +
                                                "-fx-cursor: hand;");
                closeBtn.setOnMouseEntered(e -> closeBtn.setStyle(
                                "-fx-background-color: #d0d0d0; " +
                                                "-fx-text-fill: #333; " +
                                                "-fx-font-size: 14px; " +
                                                "-fx-font-weight: bold; " +
                                                "-fx-padding: 12 30; " +
                                                "-fx-background-radius: 8; " +
                                                "-fx-cursor: hand;"));
                closeBtn.setOnMouseExited(e -> closeBtn.setStyle(
                                "-fx-background-color: #e0e0e0; " +
                                                "-fx-text-fill: #333; " +
                                                "-fx-font-size: 14px; " +
                                                "-fx-font-weight: bold; " +
                                                "-fx-padding: 12 30; " +
                                                "-fx-background-radius: 8; " +
                                                "-fx-cursor: hand;"));
                closeBtn.setOnAction(e -> dialog.close());

                buttons.getChildren().addAll(printBtn, closeBtn);

                root.getChildren().addAll(title, card, buttons);

                Scene scene = new Scene(root, 450, 650);
                dialog.setScene(scene);
                dialog.setResizable(false);
                dialog.showAndWait();
        }

        private static void addInfoRow(VBox parent, String label, String value) {
                HBox row = new HBox(10);
                row.setAlignment(Pos.CENTER_LEFT);

                Label labelLbl = new Label(label);
                labelLbl.setStyle(
                                "-fx-font-size: 13px; " +
                                                "-fx-text-fill: #666; " +
                                                "-fx-font-weight: bold; " +
                                                "-fx-min-width: 100;");

                Label valueLbl = new Label(value);
                valueLbl.setStyle(
                                "-fx-font-size: 14px; " +
                                                "-fx-text-fill: #333; " +
                                                "-fx-font-weight: bold;");

                row.getChildren().addAll(labelLbl, valueLbl);
                parent.getChildren().add(row);
        }
}
