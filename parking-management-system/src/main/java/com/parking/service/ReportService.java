package com.parking.service;

import com.parking.dto.DashboardStats;
import com.parking.dto.PeriodStats;
import com.parking.util.DatabaseConnection;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.itextpdf.text.*;
import com.itextpdf.text.Font;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.pdf.draw.LineSeparator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Service pour les rapports et statistiques
 * Génère des rapports PDF et Excel professionnels
 */
public class ReportService {

    private static final Logger logger = LoggerFactory.getLogger(ReportService.class);

    // Couleurs Premium
    private static final BaseColor PRIMARY_COLOR = new BaseColor(102, 126, 234); // #667eea
    private static final BaseColor SECONDARY_COLOR = new BaseColor(118, 75, 162); // #764ba2
    // ACCENT_COLOR removed as it was unused
    private static final BaseColor TABLE_HEADER_COLOR = new BaseColor(241, 245, 249); // #f1f5f9
    private static final BaseColor TEXT_COLOR = new BaseColor(30, 41, 59); // #1e293b

    // Polices
    private static final Font TITLE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 24, BaseColor.WHITE);
    private static final Font SUBTITLE_FONT = FontFactory.getFont(FontFactory.HELVETICA, 12,
            new BaseColor(240, 240, 240));
    private static final Font SECTION_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, SECONDARY_COLOR);
    private static final Font NORMAL_FONT = FontFactory.getFont(FontFactory.HELVETICA, 10, TEXT_COLOR);
    private static final Font BOLD_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, TEXT_COLOR);

    private static final String DASHBOARD_STATS = "SELECT * FROM v_dashboard_stats";
    private static final String DAILY_REPORT = "SELECT DATE(s.heure_entree) AS date, " +
            "COUNT(*) AS nombre_vehicules, " +
            "COALESCE(SUM(p.montant_paye), 0) AS recettes " +
            "FROM stationnements s " +
            "LEFT JOIN paiements p ON s.id_stationnement = p.id_stationnement " +
            "WHERE s.heure_entree BETWEEN ? AND ? " +
            "GROUP BY DATE(s.heure_entree) " +
            "ORDER BY date";

    /**
     * Stats en temps réel pour le dashboard
     */
    public DashboardStats getDashboardStats() {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(DASHBOARD_STATS);
                ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return DashboardStats.builder()
                        .placesLibres(rs.getLong("places_libres"))
                        .placesOccupees(rs.getLong("places_occupees"))
                        .vehiculesActuels(rs.getLong("vehicules_actuels"))
                        .recettesJour(rs.getDouble("recettes_jour"))
                        .entreesJour(rs.getLong("entrees_jour"))
                        .build();
            }
        } catch (Exception e) {
            logger.error("Erreur chargement stats dashboard", e);
        }
        return DashboardStats.builder().build();
    }

    /**
     * Génère un rapport PDF complet pour le Dashboard
     */
    public void generateDashboardReport(File destination, PeriodStats stats, LocalDate start, LocalDate end) {
        Document document = new Document();
        try {
            PdfWriter.getInstance(document, new FileOutputStream(destination));
            document.open();

            addPremiumHeader(document, "RAPPORT DASHBOARD");
            addPeriodInfo(document, start, end);

            addSectionTitle(document, "INDICATEURS CLÉS DE PERFORMANCE");
            addKPICards(document, stats);

            addSectionTitle(document, "DÉTAILS STATISTIQUES");
            addDetailedStats(document, stats);

            addFooter(document);
            document.close();
            logger.info("Rapport Dashboard généré : {}", destination.getAbsolutePath());
        } catch (Exception e) {
            logger.error("Erreur génération rapport dashboard", e);
        }
    }

    /**
     * Génère un rapport PDF d'activité
     */
    public void generateActivityReport(File destination, List<Object[]> logs) {
        Document document = new Document();
        try {
            PdfWriter.getInstance(document, new FileOutputStream(destination));
            document.open();

            addPremiumHeader(document, "HISTORIQUE DES ACTIVITÉS");

            Paragraph p = new Paragraph("Date de génération: " + LocalDate.now(),
                    FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 12, BaseColor.GRAY));
            p.setAlignment(Element.ALIGN_RIGHT);
            p.setSpacingAfter(20);
            document.add(p);

            addSectionTitle(document, "DÉTAILS DES ACTIVITÉS");
            addActivityTable(document, logs);

            addFooter(document);
            document.close();
            logger.info("Rapport Activité généré : {}", destination.getAbsolutePath());
        } catch (Exception e) {
            logger.error("Erreur génération rapport activité", e);
        }
    }

    /**
     * Génère un rapport PDF global (pour Reports & Statistics)
     */
    public void generateGlobalReport(File destination, PeriodStats stats, List<Object[]> sessionData, LocalDate start,
            LocalDate end) {
        Document document = new Document();
        try {
            PdfWriter.getInstance(document, new FileOutputStream(destination));
            document.open();

            addPremiumHeader(document, "RAPPORT GLOBAL ET STATISTIQUES");
            addPeriodInfo(document, start, end);

            addSectionTitle(document, "PERFORMANCES GLOBALES");
            addKPICards(document, stats);

            addSectionTitle(document, "HISTORIQUE DES SESSIONS");
            addSessionTable(document, sessionData);

            addFooter(document);
            document.close();
            logger.info("Rapport Global généré : {}", destination.getAbsolutePath());
        } catch (Exception e) {
            logger.error("Erreur génération rapport global", e);
        }
    }

    // ==================== Méthodes de Style PDF ====================

    private void addPremiumHeader(Document document, String title) throws DocumentException {
        // Table pour le header simulant un bandeau coloré
        PdfPTable headerTable = new PdfPTable(1);
        headerTable.setWidthPercentage(100);

        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(PRIMARY_COLOR);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(20);
        cell.setFixedHeight(80);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);

        Paragraph pTitle = new Paragraph(title, TITLE_FONT);
        pTitle.setAlignment(Element.ALIGN_CENTER);
        cell.addElement(pTitle);

        Paragraph pSubtitle = new Paragraph("PARKING MANAGEMENT SYSTEM", SUBTITLE_FONT);
        pSubtitle.setAlignment(Element.ALIGN_CENTER);
        cell.addElement(pSubtitle);

        headerTable.addCell(cell);
        document.add(headerTable);
        document.add(new Paragraph("\n"));
    }

    private void addPeriodInfo(Document document, LocalDate start, LocalDate end) throws DocumentException {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String period = "Période du " + start.format(fmt) + " au " + end.format(fmt);

        Paragraph p = new Paragraph(period, FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 12, BaseColor.GRAY));
        p.setAlignment(Element.ALIGN_RIGHT);
        p.setSpacingAfter(20);
        document.add(p);
    }

    private void addSectionTitle(Document document, String title) throws DocumentException {
        Paragraph p = new Paragraph(title, SECTION_FONT);
        p.setSpacingBefore(10);
        p.setSpacingAfter(10);
        document.add(p);

        LineSeparator ls = new LineSeparator();
        ls.setLineColor(BaseColor.LIGHT_GRAY);
        document.add(ls);
        document.add(new Paragraph("\n"));
    }

    private void addKPICards(Document document, PeriodStats stats) throws DocumentException {
        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setSpacingAfter(20);
        table.setWidths(new float[] { 1, 1, 1, 1 }); // Largeurs égales

        addKPICell(table, "REVENUS", String.format("%,.0f GNF", stats.getTotalRevenue()), BaseColor.ORANGE);
        addKPICell(table, "VÉHICULES", String.valueOf(stats.getTotalVehicles()), BaseColor.GREEN);
        addKPICell(table, "OCCUPATION", String.format("%.1f %%", stats.getOccupationRate()), BaseColor.BLUE);
        addKPICell(table, "DURÉE MOY.", String.format("%.0f min", stats.getAverageDuration()), BaseColor.MAGENTA);

        document.add(table);
    }

    private void addKPICell(PdfPTable table, String label, String value, BaseColor color) {
        PdfPCell cell = new PdfPCell();
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(10);

        // Table interne pour la bordure colorée (simule une card)
        PdfPTable card = new PdfPTable(1);
        PdfPCell inner = new PdfPCell();
        inner.setBorderColor(color);
        inner.setBorderWidthLeft(3f);
        inner.setBorderWidthBottom(0);
        inner.setBorderWidthRight(0);
        inner.setBorderWidthTop(0);
        inner.setBackgroundColor(new BaseColor(250, 250, 250));
        inner.setPadding(10);
        inner.setPaddingLeft(15);

        Paragraph pLabel = new Paragraph(label, FontFactory.getFont(FontFactory.HELVETICA, 8, BaseColor.GRAY));
        Paragraph pValue = new Paragraph(value, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, TEXT_COLOR));

        inner.addElement(pLabel);
        inner.addElement(pValue);

        card.addCell(inner);
        cell.addElement(card);
        table.addCell(cell);
    }

    private void addDetailedStats(Document document, PeriodStats stats) throws DocumentException {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);

        addDetailRow(table, "Heure de pointe", stats.getPeakHour() + " h");
        addDetailRow(table, "Type de véhicule fréquent", stats.getMostCommonVehicleType());
        addDetailRow(table, "Tendance Revenus", stats.getRevenueChange() + "%");
        addDetailRow(table, "Tendance Trafic", stats.getVehiclesChange() + " vh.");

        document.add(table);
    }

    private void addDetailRow(PdfPTable table, String label, String value) {
        PdfPCell c1 = new PdfPCell(new Phrase(label, NORMAL_FONT));
        c1.setBorder(Rectangle.BOTTOM);
        c1.setPadding(8);
        c1.setBorderColor(BaseColor.LIGHT_GRAY);

        PdfPCell c2 = new PdfPCell(new Phrase(value, BOLD_FONT));
        c2.setBorder(Rectangle.BOTTOM);
        c2.setPadding(8);
        c2.setHorizontalAlignment(Element.ALIGN_RIGHT);
        c2.setBorderColor(BaseColor.LIGHT_GRAY);

        table.addCell(c1);
        table.addCell(c2);
    }

    private void addSessionTable(Document document, List<Object[]> data) throws DocumentException {
        // En vrai, on adapterait les colonnes selon l'objet passé
        // Ici on suppose une structure générique, mais pour `generateGlobalReport`
        // on peut s attendre à ce que le contrôleur passe des données formatées

        if (data == null || data.isEmpty())
            return;

        int cols = data.get(0).length;
        PdfPTable table = new PdfPTable(cols);
        table.setWidthPercentage(100);
        table.setHeaderRows(1);

        // Headers (Simulés, à adapter ou passer en argument)
        String[] headers = { "Date", "Sortie", "Plaque", "Type", "Zone", "Durée", "Montant", "Statut" };
        if (cols == headers.length) {
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, BOLD_FONT));
                cell.setBackgroundColor(TABLE_HEADER_COLOR);
                cell.setPadding(8);
                cell.setBorderColor(BaseColor.LIGHT_GRAY);
                table.addCell(cell);
            }
        }

        boolean alternate = false;
        for (Object[] row : data) {
            for (Object obj : row) {
                String text = (obj == null) ? "" : obj.toString();
                PdfPCell cell = new PdfPCell(new Phrase(text, NORMAL_FONT));
                cell.setPadding(6);
                cell.setBorderColor(BaseColor.LIGHT_GRAY);
                if (alternate)
                    cell.setBackgroundColor(new BaseColor(250, 250, 250));
                table.addCell(cell);
            }
            alternate = !alternate;
        }

        document.add(table);
    }

    private void addActivityTable(Document document, List<Object[]> data) throws DocumentException {
        if (data == null || data.isEmpty())
            return;

        String[] headers = { "Date", "Utilisateur", "Module", "Action", "Description" };
        PdfPTable table = new PdfPTable(headers.length);
        table.setWidthPercentage(100);
        table.setHeaderRows(1);

        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, BOLD_FONT));
            cell.setBackgroundColor(TABLE_HEADER_COLOR);
            cell.setPadding(8);
            cell.setBorderColor(BaseColor.LIGHT_GRAY);
            table.addCell(cell);
        }

        boolean alternate = false;
        for (Object[] row : data) {
            for (Object obj : row) {
                String text = (obj == null) ? "" : obj.toString();
                PdfPCell cell = new PdfPCell(new Phrase(text, NORMAL_FONT));
                cell.setPadding(6);
                cell.setBorderColor(BaseColor.LIGHT_GRAY);
                if (alternate)
                    cell.setBackgroundColor(new BaseColor(250, 250, 250));
                table.addCell(cell);
            }
            alternate = !alternate;
        }
        document.add(table);
    }

    private void addFooter(Document document) throws DocumentException {
        Paragraph p = new Paragraph("\nDocument généré automatiquement le " + LocalDate.now(),
                FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8, BaseColor.GRAY));
        p.setAlignment(Element.ALIGN_CENTER);
        document.add(p);
    }

    // ==================== Export Excel existant (inchangé) ====================

    /**
     * Rapport journalier/mensuel (utilisé par export Excel)
     */
    public List<Object[]> getDailyReport(LocalDate from, LocalDate to) {
        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(DAILY_REPORT)) {

            ps.setObject(1, from);
            ps.setObject(2, to.plusDays(1));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[] {
                            rs.getDate("date").toLocalDate(),
                            rs.getInt("nombre_vehicules"),
                            rs.getDouble("recettes")
                    });
                }
            }
        } catch (Exception e) {
            logger.error("Erreur génération rapport journalier", e);
        }
        return rows;
    }

    public String exportToExcel(List<Object[]> data, File destination) {
        String[] headers = { "Date", "Véhicules", "Recettes (GNF)" };
        return exportToExcelGeneric(headers, data, destination);
    }

    public String exportToExcelGeneric(String[] headers, List<Object[]> data, File destination) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Rapport");

            // Style pour les en-têtes
            CellStyle headerStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);

            // En-tête
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Données
            int rowNum = 1;
            for (Object[] rowData : data) {
                Row row = sheet.createRow(rowNum++);
                for (int i = 0; i < rowData.length; i++) {
                    Cell cell = row.createCell(i);
                    Object value = rowData[i];

                    if (value == null) {
                        cell.setCellValue("");
                    } else if (value instanceof String) {
                        cell.setCellValue((String) value);
                    } else if (value instanceof Number) {
                        cell.setCellValue(((Number) value).doubleValue());
                    } else if (value instanceof LocalDate) {
                        cell.setCellValue(((LocalDate) value).format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
                    } else {
                        cell.setCellValue(value.toString());
                    }
                }
            }

            // Auto-size (limité à 10 colonnes pour perf)
            for (int i = 0; i < headers.length && i < 10; i++) {
                sheet.autoSizeColumn(i);
            }

            try (FileOutputStream out = new FileOutputStream(destination)) {
                workbook.write(out);
            }
            logger.info("Rapport Excel généré : {}", destination.getAbsolutePath());
            return destination.getAbsolutePath();
        } catch (IOException e) {
            logger.error("Erreur export Excel", e);
            return null;
        }
    }
}