package com.parking.util;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.parking.model.ParkingSession;
import com.parking.model.Payment;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;

/**
 * Générateur de tickets PDF professionnels pour le parking
 */
public class TicketGenerator {

    private static final String TICKETS_DIR = "tickets";
    private static final String ENTRY_DIR = TICKETS_DIR + "/entree";
    private static final String EXIT_DIR = TICKETS_DIR + "/sortie";

    private static final Font FONT_TITLE = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLACK);
    private static final Font FONT_HEADER = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, BaseColor.BLACK);
    private static final Font FONT_NORMAL = FontFactory.getFont(FontFactory.HELVETICA, 11, BaseColor.BLACK);
    private static final Font FONT_SMALL = FontFactory.getFont(FontFactory.HELVETICA, 9, BaseColor.GRAY);
    private static final Font FONT_LARGE = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, BaseColor.BLACK);

    static {
        // Créer les répertoires si nécessaire
        try {
            Files.createDirectories(Paths.get(ENTRY_DIR));
            Files.createDirectories(Paths.get(EXIT_DIR));
        } catch (IOException e) {
            System.err.println("Erreur création répertoires tickets: " + e.getMessage());
        }
    }

    /**
     * Génère un ticket d'entrée PDF
     */
    public static String generateEntryTicket(ParkingSession session) {
        try {
            String filename = String.format("TICKET-ENTREE-%s-%d.pdf",
                    session.getHeureEntree().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")),
                    session.getIdStationnement());

            String filepath = ENTRY_DIR + "/" + filename;

            // Créer le document PDF (format A6 - 105x148mm)
            Document document = new Document(PageSize.A6);
            PdfWriter.getInstance(document, new FileOutputStream(filepath));

            document.open();

            // En-tête
            addHeader(document, "TICKET D'ENTRÉE");

            // QR Code avec informations détaillées
            BufferedImage qrImage = QRCodeGenerator.generateTicketQRCode(
                    session.getIdStationnement(),
                    session.getVehicule().getImmatriculation(),
                    session.getHeureEntree().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                    session.getPlace().getNomZone(),
                    session.getPlace().getNumeroPlace(),
                    session.getVehicule().getMarque(),
                    session.getVehicule().getModele(),
                    session.getVehicule().getCouleur(),
                    session.getVehicule().getProprietaireNom());
            if (qrImage != null) {
                Image qrCode = convertToITextImage(qrImage);
                qrCode.setAlignment(Element.ALIGN_CENTER);
                qrCode.scaleToFit(120, 120);
                document.add(qrCode);
                document.add(new Paragraph(" ")); // Espace
            }

            // Numéro de ticket
            Paragraph ticketNum = new Paragraph("N° " + session.getIdStationnement(), FONT_LARGE);
            ticketNum.setAlignment(Element.ALIGN_CENTER);
            document.add(ticketNum);
            document.add(new Paragraph(" "));

            // Informations du véhicule
            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10);

            addTableRow(table, "PLAQUE:", session.getVehicule().getImmatriculation());
            addTableRow(table, "TYPE:", session.getVehicule().getType().getNomType());
            addTableRow(table, "ZONE:", session.getPlace().getNomZone());
            addTableRow(table, "PLACE:", session.getPlace().getNumeroPlace());
            addTableRow(table, "DATE:", session.getHeureEntree().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            addTableRow(table, "HEURE:", session.getHeureEntree().format(DateTimeFormatter.ofPattern("HH:mm:ss")));

            document.add(table);

            // Pied de page
            document.add(new Paragraph(" "));
            addFooter(document);

            document.close();

            System.out.println("✅ Ticket d'entrée généré: " + filepath);
            return filepath;

        } catch (Exception e) {
            System.err.println("❌ Erreur génération ticket d'entrée: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Génère un reçu de sortie/paiement PDF
     */
    public static String generateExitReceipt(ParkingSession session, Payment payment) {
        try {
            String filename = String.format("RECU-%s.pdf", payment.getReferenceTransaction());
            String filepath = EXIT_DIR + "/" + filename;

            // Créer le document PDF (format A6)
            Document document = new Document(PageSize.A6);
            PdfWriter.getInstance(document, new FileOutputStream(filepath));

            document.open();

            // En-tête
            addHeader(document, "REÇU DE PAIEMENT");

            // Référence de transaction
            Paragraph ref = new Paragraph("Réf: " + payment.getReferenceTransaction(), FONT_HEADER);
            ref.setAlignment(Element.ALIGN_CENTER);
            document.add(ref);
            document.add(new Paragraph(" "));

            // QR Code du paiement avec informations détaillées
            BufferedImage qrImage = QRCodeGenerator.generatePaymentQRCode(
                    payment.getReferenceTransaction(),
                    payment.getMontantDu().doubleValue(),
                    payment.getModePaiement(),
                    session.getVehicule().getImmatriculation());
            if (qrImage != null) {
                Image qrCode = convertToITextImage(qrImage);
                qrCode.setAlignment(Element.ALIGN_CENTER);
                qrCode.scaleToFit(100, 100);
                document.add(qrCode);
                document.add(new Paragraph(" "));
            }

            // Informations du véhicule
            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            infoTable.setSpacingBefore(5);

            addTableRow(infoTable, "PLAQUE:", session.getVehicule().getImmatriculation());
            addTableRow(infoTable, "TYPE:", session.getVehicule().getType().getNomType());
            addTableRow(infoTable, "PLACE:", session.getPlace().getNumeroPlace());

            document.add(infoTable);
            document.add(new Paragraph(" "));

            // Détails de stationnement
            PdfPTable timeTable = new PdfPTable(2);
            timeTable.setWidthPercentage(100);

            addTableRow(timeTable, "ENTRÉE:",
                    session.getHeureEntree().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
            addTableRow(timeTable, "SORTIE:",
                    session.getHeureSortie().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
            addTableRow(timeTable, "DURÉE:", session.getDureeMinutes() + " minutes");

            document.add(timeTable);
            document.add(new Paragraph(" "));

            // Détails de paiement
            PdfPTable paymentTable = new PdfPTable(2);
            paymentTable.setWidthPercentage(100);
            paymentTable.setSpacingBefore(5);

            addTableRow(paymentTable, "MONTANT DÛ:", String.format("%,.0f GNF", payment.getMontantDu()));
            addTableRow(paymentTable, "MONTANT PAYÉ:", String.format("%,.0f GNF", payment.getMontantPaye()));
            addTableRow(paymentTable, "MONNAIE:", String.format("%,.0f GNF", payment.getMontantRendu()));
            addTableRow(paymentTable, "MODE:", payment.getModePaiement());

            document.add(paymentTable);

            // Total en gros
            document.add(new Paragraph(" "));
            Paragraph total = new Paragraph(
                    String.format("TOTAL: %,.0f GNF", payment.getMontantDu()),
                    FONT_TITLE);
            total.setAlignment(Element.ALIGN_CENTER);
            document.add(total);

            // Pied de page
            document.add(new Paragraph(" "));
            addFooter(document);

            document.close();

            System.out.println("✅ Reçu de paiement généré: " + filepath);
            return filepath;

        } catch (Exception e) {
            System.err.println("❌ Erreur génération reçu: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Ajoute l'en-tête du document
     */
    private static void addHeader(Document document, String title) throws DocumentException {
        Paragraph header = new Paragraph("🅿️ PARKING MANAGEMENT", FONT_TITLE);
        header.setAlignment(Element.ALIGN_CENTER);
        document.add(header);

        Paragraph subtitle = new Paragraph(title, FONT_HEADER);
        subtitle.setAlignment(Element.ALIGN_CENTER);
        subtitle.setSpacingAfter(10);
        document.add(subtitle);

        // Ligne de séparation
        Paragraph separator = new Paragraph("_____________________________________");
        separator.setAlignment(Element.ALIGN_CENTER);
        separator.getFont().setColor(BaseColor.LIGHT_GRAY);
        document.add(separator);
        document.add(new Paragraph(" "));
    }

    /**
     * Ajoute le pied de page
     */
    private static void addFooter(Document document) throws DocumentException {
        Paragraph separator = new Paragraph("_____________________________________");
        separator.setAlignment(Element.ALIGN_CENTER);
        separator.getFont().setColor(BaseColor.LIGHT_GRAY);
        document.add(separator);

        Paragraph footer = new Paragraph("Merci de votre visite !", FONT_SMALL);
        footer.setAlignment(Element.ALIGN_CENTER);
        document.add(footer);

        Paragraph contact = new Paragraph("Contact: +224 660612944", FONT_SMALL);
        contact.setAlignment(Element.ALIGN_CENTER);
        document.add(contact);
    }

    /**
     * Ajoute une ligne au tableau
     */
    private static void addTableRow(PdfPTable table, String label, String value) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, FONT_NORMAL));
        labelCell.setBorder(Rectangle.NO_BORDER);
        labelCell.setPadding(5);

        PdfPCell valueCell = new PdfPCell(new Phrase(value, FONT_LARGE));
        valueCell.setBorder(Rectangle.NO_BORDER);
        valueCell.setPadding(5);
        valueCell.setHorizontalAlignment(Element.ALIGN_RIGHT);

        table.addCell(labelCell);
        table.addCell(valueCell);
    }

    /**
     * Convertit BufferedImage en Image iText
     */
    private static Image convertToITextImage(BufferedImage bufferedImage) throws IOException, BadElementException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(bufferedImage, "png", baos);
        return Image.getInstance(baos.toByteArray());
    }

    /**
     * Ouvre le fichier PDF généré
     */
    public static void openPDF(String filepath) {
        try {
            File file = new File(filepath);
            if (file.exists()) {
                java.awt.Desktop.getDesktop().open(file);
            }
        } catch (Exception e) {
            System.err.println("Impossible d'ouvrir le PDF: " + e.getMessage());
        }
    }
}
