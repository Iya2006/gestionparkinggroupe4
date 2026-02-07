package com.parking.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

/**
 * Générateur de QR codes pour les tickets de parking
 */
public class QRCodeGenerator {

    /**
     * Génère un QR code contenant les informations du ticket
     * 
     * @param data   Données à encoder (ex: "TICKET-20260113-00001")
     * @param width  Largeur du QR code en pixels
     * @param height Hauteur du QR code en pixels
     * @return BufferedImage du QR code généré
     */
    public static BufferedImage generateQRCode(String data, int width, int height) {
        try {
            QRCodeWriter qrCodeWriter = new QRCodeWriter();

            // Configuration du QR code
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H); // Haute correction d'erreur
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.MARGIN, 1); // Marge minimale

            BitMatrix bitMatrix = qrCodeWriter.encode(data, BarcodeFormat.QR_CODE, width, height, hints);

            return MatrixToImageWriter.toBufferedImage(bitMatrix);

        } catch (WriterException e) {
            System.err.println("Erreur lors de la génération du QR code: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Génère un QR code pour un ticket d'entrée avec informations détaillées
     * Format JSON pour plus de sécurité et de traçabilité
     */
    /**
     * Génère un QR code pour un ticket d'entrée avec informations détaillées
     * Format TEXTE LISIBLE pour une expérience utilisateur premium lors du scan
     */
    /**
     * Génère un QR code pour un ticket d'entrée avec informations détaillées
     * Format TEXTE LISIBLE avec TOUS les détails du véhicule
     */
    public static BufferedImage generateTicketQRCode(int idStationnement, String immatriculation,
            String heureEntree, String nomZone, String numeroPlace,
            String marque, String modele, String couleur, String proprietaire) {
        // Format lisible pour l'humain
        StringBuilder sb = new StringBuilder();
        sb.append("🅿️ TICKET STATIONNEMENT\n");
        sb.append("-----------------------\n");
        sb.append("PLAQUE  : ").append(immatriculation).append("\n");
        sb.append("MARQUE  : ").append(marque != null ? marque : "-").append("\n");
        if (modele != null && !modele.isEmpty())
            sb.append("MODELE  : ").append(modele).append("\n");
        if (couleur != null && !couleur.isEmpty())
            sb.append("COULEUR : ").append(couleur).append("\n");
        if (proprietaire != null && !proprietaire.isEmpty())
            sb.append("PROPRIO : ").append(proprietaire).append("\n");
        sb.append("-----------------------\n");
        sb.append("ENTRÉE  : ").append(heureEntree).append("\n");
        sb.append("ZONE    : ").append(nomZone).append(" (").append(numeroPlace).append(")\n");
        sb.append("REF     : #").append(idStationnement).append("\n");
        sb.append("-----------------------\n");
        sb.append("Scannez à la sortie");

        return generateQRCode(sb.toString(), 250, 250); // Taille augmentée pour contenir plus de données
    }

    /**
     * Version simplifiée
     */
    public static BufferedImage generateTicketQRCode(int idStationnement, String immatriculation) {
        String data = String.format("TICKET #%d\nPlaque: %s", idStationnement, immatriculation);
        return generateQRCode(data, 200, 200);
    }

    /**
     * Génère un QR code pour un reçu de paiement avec informations détaillées
     */
    public static BufferedImage generatePaymentQRCode(String referencePaiement, double montantDu,
            String modePaiement, String immatriculation) {
        // Format lisible pour l'humain
        StringBuilder sb = new StringBuilder();
        sb.append("RECU DE PAIEMENT\n");
        sb.append("----------------\n");
        sb.append("Ref    : ").append(referencePaiement).append("\n");
        sb.append("Plaque : ").append(immatriculation).append("\n");
        sb.append("Montant: ").append(String.format("%,.0f GNF", montantDu)).append("\n");
        sb.append("Statut : PAYÉ ✅\n");
        sb.append("----------------\n");
        sb.append("Merci de votre visite !");

        return generateQRCode(sb.toString(), 150, 150);
    }

    /**
     * Version simplifiée
     */
    public static BufferedImage generatePaymentQRCode(String referencePaiement) {
        String data = String.format("RECU #%s\nStatut: PAYÉ", referencePaiement);
        return generateQRCode(data, 150, 150);
    }
}
