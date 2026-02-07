package com.parking.controller;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.io.FileOutputStream; // Corrected

import com.parking.model.ParkingSession;
import com.parking.service.DashboardService;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;

// Export Libraries
import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.Font;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;

public class ReportsController implements Initializable {

    // --- UI Components ---
    @FXML
    private ComboBox<String> periodComboBox;
    @FXML
    private DatePicker startDatePicker;
    @FXML
    private DatePicker endDatePicker;
    @FXML
    private Button btnRefresh;
    @FXML
    private Label lblDateRange;

    // Export Buttons
    @FXML
    private Button btnExportPdf;
    @FXML
    private Button btnExportExcel;

    // --- KPI Cards ---
    @FXML
    private Label lblTotalRevenue;
    @FXML
    private Label lblTotalSessions;
    @FXML
    private Label lblAvgDuration;
    @FXML
    private Label lblOccupancy;

    // --- Charts ---
    @FXML
    private LineChart<String, Number> chartRevenueEvolution;
    @FXML
    private BarChart<String, Number> chartRevenueByZone;
    @FXML
    private PieChart chartRevenueByType;
    @FXML
    private AreaChart<String, Number> chartHourlyTraffic;

    // --- Table ---
    @FXML
    private TableView<SessionRow> tableSessions;
    @FXML
    private TableColumn<SessionRow, String> colEntry;
    @FXML
    private TableColumn<SessionRow, String> colExit;
    @FXML
    private TableColumn<SessionRow, String> colPlate;
    @FXML
    private TableColumn<SessionRow, String> colZone;
    @FXML
    private TableColumn<SessionRow, String> colType;
    @FXML
    private TableColumn<SessionRow, String> colDuration;
    @FXML
    private TableColumn<SessionRow, String> colAmount;
    @FXML
    private TableColumn<SessionRow, String> colStatus;

    // --- Data & Logic ---
    private final DashboardService dashboardService = new DashboardService();
    private List<ParkingSession> rawSessions = new ArrayList<>();

    private LocalDate currentStart;
    private LocalDate currentEnd;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTable();
        setupFilters();
        setupExportButtons();

        // Initialize with default period (Today)
        periodComboBox.getSelectionModel().select("Aujourd'hui");
        updateDateRangeFromSelection();
        loadData();
    }

    private void setupTable() {
        if (tableSessions == null)
            return;

        colEntry.setCellValueFactory(new PropertyValueFactory<>("entryDate"));
        colExit.setCellValueFactory(new PropertyValueFactory<>("exitDate"));
        colPlate.setCellValueFactory(new PropertyValueFactory<>("plate"));
        colZone.setCellValueFactory(new PropertyValueFactory<>("zone"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colDuration.setCellValueFactory(new PropertyValueFactory<>("duration"));
        colAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        tableSessions.setPlaceholder(new Label("Aucune donnée disponible pour cette période"));
    }

    private void setupFilters() {
        periodComboBox.getItems().addAll("Aujourd'hui", "Hier", "Cette semaine", "Ce mois", "Personnalisé");

        showDatePickers(false);

        periodComboBox.setOnAction(e -> {
            String val = periodComboBox.getValue();
            if ("Personnalisé".equals(val)) {
                showDatePickers(true);
            } else {
                showDatePickers(false);
                updateDateRangeFromSelection();
                loadData();
            }
        });

        if (btnRefresh != null) {
            btnRefresh.setOnAction(e -> {
                if ("Personnalisé".equals(periodComboBox.getValue())) {
                    currentStart = startDatePicker.getValue();
                    currentEnd = endDatePicker.getValue();
                }
                loadData();
            });
        }
    }

    private void setupExportButtons() {
        if (btnExportPdf != null)
            btnExportPdf.setOnAction(e -> handleExportPDF());
        if (btnExportExcel != null)
            btnExportExcel.setOnAction(e -> handleExportExcel());
    }

    private void showDatePickers(boolean show) {
        if (startDatePicker != null && endDatePicker != null) {
            startDatePicker.setVisible(show);
            startDatePicker.setManaged(show);
            endDatePicker.setVisible(show);
            endDatePicker.setManaged(show);
        }
    }

    private void updateDateRangeFromSelection() {
        String selection = periodComboBox.getValue();
        if (selection == null)
            return;

        LocalDate today = LocalDate.now();

        switch (selection) {
            case "Aujourd'hui":
                currentStart = today;
                currentEnd = today;
                break;
            case "Hier":
                currentStart = today.minusDays(1);
                currentEnd = today.minusDays(1);
                break;
            case "Cette semaine":
                currentStart = today.with(java.time.DayOfWeek.MONDAY);
                currentEnd = today.with(java.time.DayOfWeek.SUNDAY);
                break;
            case "Ce mois":
                currentStart = today.withDayOfMonth(1);
                currentEnd = today.withDayOfMonth(today.lengthOfMonth());
                break;
            case "Personnalisé":
                break;
        }

        if (!"Personnalisé".equals(selection) && startDatePicker != null) {
            try {
                startDatePicker.setValue(currentStart);
                endDatePicker.setValue(currentEnd);
            } catch (Exception e) {
            }
        }
    }

    private void loadData() {
        if (currentStart == null || currentEnd == null)
            return;

        if (lblDateRange != null) {
            lblDateRange.setText(String.format("Période: %s au %s", currentStart, currentEnd));
        }

        // Fetch Data
        rawSessions = dashboardService.getDetailedSessions(currentStart, currentEnd);

        // Fetch Stats (for Occupancy and Totals)
        com.parking.dto.PeriodStats stats = dashboardService.getPeriodStats(currentStart, currentEnd);

        updateKPIs(stats);
        updateTable();
        updateCharts();
    }

    private void updateKPIs(com.parking.dto.PeriodStats stats) {
        // Use stats from service for consistency and to get Occupancy Rate
        if (lblTotalRevenue != null)
            lblTotalRevenue.setText(String.format("%,.0f GNF", stats.getTotalRevenue()));
        if (lblTotalSessions != null)
            lblTotalSessions.setText(String.valueOf(stats.getTotalVehicles()));
        if (lblAvgDuration != null)
            lblAvgDuration.setText(String.format("%.0f min", stats.getAverageDuration()));
        if (lblOccupancy != null)
            lblOccupancy.setText(String.format("%.1f %%", stats.getOccupationRate()));
    }

    private void updateTable() {
        if (tableSessions == null)
            return;

        List<SessionRow> rows = new ArrayList<>();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        for (ParkingSession s : rawSessions) {
            rows.add(new SessionRow(
                    s.getHeureEntree() != null ? s.getHeureEntree().format(dtf) : "-",
                    s.getHeureSortie() != null ? s.getHeureSortie().format(dtf) : "En cours",
                    s.getVehicule() != null ? s.getVehicule().getImmatriculation() : "?",
                    (s.getPlace() != null && s.getPlace().getNomZone() != null) ? s.getPlace().getNomZone() : "N/A",
                    (s.getVehicule() != null && s.getVehicule().getType() != null)
                            ? s.getVehicule().getType().getNomType()
                            : "N/A",
                    s.getDureeMinutes() != null ? s.getDureeMinutes() + " min" : "-",
                    String.format("%,.0f GNF", calculateSessionAmount(s)),
                    s.getStatut()));
        }
        tableSessions.setItems(FXCollections.observableArrayList(rows));
    }

    private void updateCharts() {
        // --- Revenue by Zone ---
        if (chartRevenueByZone != null) {
            chartRevenueByZone.getData().clear();
            Map<String, Double> zoneMap = new HashMap<>();
            for (ParkingSession s : rawSessions) {
                if (s.getPlace() != null && s.getPlace().getNomZone() != null) {
                    zoneMap.merge(s.getPlace().getNomZone(), calculateSessionAmount(s), Double::sum);
                }
            }
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Revenus");
            zoneMap.forEach((k, v) -> series.getData().add(new XYChart.Data<>(k, v)));
            chartRevenueByZone.getData().add(series);
        }

        // --- Revenue by Type ---
        if (chartRevenueByType != null) {
            chartRevenueByType.getData().clear();
            chartRevenueByType.setLabelsVisible(true);
            chartRevenueByType.setLegendVisible(true);

            Map<String, Double> typeMap = new HashMap<>();
            for (ParkingSession s : rawSessions) {
                if (s.getVehicule() != null && s.getVehicule().getType() != null) {
                    typeMap.merge(s.getVehicule().getType().getNomType(), calculateSessionAmount(s), Double::sum);
                }
            }

            ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
            typeMap.forEach((k, v) -> {
                // Include amount in label for better visibility
                String label = String.format("%s (%,.0f GNF)", k, v);
                pieData.add(new PieChart.Data(label, v));
            });
            chartRevenueByType.setData(pieData);
        }

        // --- Hourly Traffic ---
        if (chartHourlyTraffic != null) {
            chartHourlyTraffic.getData().clear();
            Map<Integer, Integer> hourMap = new TreeMap<>();
            for (ParkingSession s : rawSessions) {
                if (s.getHeureEntree() != null) {
                    hourMap.merge(s.getHeureEntree().getHour(), 1, Integer::sum);
                }
            }
            XYChart.Series<String, Number> seriesH = new XYChart.Series<>();
            seriesH.setName("Entrées");
            for (int i = 0; i < 24; i++) {
                seriesH.getData().add(new XYChart.Data<>(i + "h", hourMap.getOrDefault(i, 0)));
            }
            chartHourlyTraffic.getData().add(seriesH);
        }

        // --- Evolution ---
        if (chartRevenueEvolution != null) {
            chartRevenueEvolution.getData().clear();
            Map<String, Double> dayMap = new TreeMap<>();
            for (ParkingSession s : rawSessions) {
                if (s.getHeureEntree() != null) {
                    String day = s.getHeureEntree().toLocalDate().toString();
                    dayMap.merge(day, calculateSessionAmount(s), Double::sum);
                }
            }
            XYChart.Series<String, Number> seriesE = new XYChart.Series<>();
            seriesE.setName("Evolution");
            dayMap.forEach((k, v) -> seriesE.getData().add(new XYChart.Data<>(k, v)));
            chartRevenueEvolution.getData().add(seriesE);
        }
    }

    // --- EXPORT FUNCTIONALITY ---

    private void handleExportPDF() {
        if (rawSessions.isEmpty()) {
            showAlert("Export impossible", "Aucune donnée à exporter.");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Enregistrer le rapport PDF");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers PDF", "*.pdf"));
        fileChooser.setInitialFileName("Rapport_Parking_" + LocalDate.now() + ".pdf");
        java.io.File file = fileChooser.showSaveDialog(tableSessions.getScene().getWindow());

        if (file != null) {
            try {
                Document document = new Document();
                PdfWriter.getInstance(document, new FileOutputStream(file));
                document.open();

                // fonts
                Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
                Font subFont = new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL);
                Font headerFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);

                // Title
                document.add(new Paragraph("Rapport de Gestion Parking", titleFont));
                document.add(new Paragraph("Période: " + currentStart + " au " + currentEnd, subFont));
                document.add(Chunk.NEWLINE);

                // Summary
                document.add(new Paragraph("Résumé Statistiques:", headerFont));
                if (lblTotalRevenue != null)
                    document.add(new Paragraph("Chiffre d'Affaires: " + lblTotalRevenue.getText()));
                if (lblTotalSessions != null)
                    document.add(new Paragraph("Total Véhicules: " + lblTotalSessions.getText()));
                if (lblAvgDuration != null)
                    document.add(new Paragraph("Durée Moyenne: " + lblAvgDuration.getText()));
                document.add(Chunk.NEWLINE);

                // Table
                PdfPTable table = new PdfPTable(5); // 5 key columns
                table.setWidthPercentage(100);

                // Header
                java.util.stream.Stream.of("Entrée", "Sortie", "Zone", "Type", "Montant").forEach(columnTitle -> {
                    PdfPCell header = new PdfPCell();
                    header.setBackgroundColor(BaseColor.LIGHT_GRAY);
                    header.setPhrase(new Phrase(columnTitle, headerFont));
                    table.addCell(header);
                });

                DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM HH:mm");

                for (ParkingSession s : rawSessions) {
                    table.addCell(s.getHeureEntree() != null ? s.getHeureEntree().format(dtf) : "-");
                    table.addCell(s.getHeureSortie() != null ? s.getHeureSortie().format(dtf) : "En cours");
                    table.addCell(
                            (s.getPlace() != null && s.getPlace().getNomZone() != null) ? s.getPlace().getNomZone()
                                    : "-");
                    table.addCell((s.getVehicule() != null && s.getVehicule().getType() != null)
                            ? s.getVehicule().getType().getNomType()
                            : "-");
                    table.addCell(String.format("%,.0f", calculateSessionAmount(s)));
                }

                document.add(table);
                document.close();

                showAlert("Succès", "Rapport PDF exporté avec succès !");

            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Erreur", "Erreur lors de l'export PDF: " + e.getMessage());
            }
        }
    }

    private void handleExportExcel() {
        if (rawSessions.isEmpty()) {
            showAlert("Export impossible", "Aucune donnée à exporter.");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Enregistrer le rapport Excel");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers Excel", "*.xlsx"));
        fileChooser.setInitialFileName("Rapport_Parking_" + LocalDate.now() + ".xlsx");
        java.io.File file = fileChooser.showSaveDialog(tableSessions.getScene().getWindow());

        if (file != null) {
            try (XSSFWorkbook workbook = new XSSFWorkbook()) {
                Sheet sheet = workbook.createSheet("Rapport");

                // Header
                Row headerRow = sheet.createRow(0);
                String[] headers = { "Entrée", "Sortie", "Immatriculation", "Zone", "Type", "Durée (min)",
                        "Montant (GNF)", "Statut" };
                for (int i = 0; i < headers.length; i++) {
                    Cell cell = headerRow.createCell(i);
                    cell.setCellValue(headers[i]);
                    CellStyle style = workbook.createCellStyle();
                    org.apache.poi.ss.usermodel.Font font = workbook.createFont();
                    font.setBold(true);
                    style.setFont(font);
                    cell.setCellStyle(style);
                }

                // Data
                int rowNum = 1;
                DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

                for (ParkingSession s : rawSessions) {
                    Row row = sheet.createRow(rowNum++);
                    row.createCell(0).setCellValue(s.getHeureEntree() != null ? s.getHeureEntree().format(dtf) : "-");
                    row.createCell(1)
                            .setCellValue(s.getHeureSortie() != null ? s.getHeureSortie().format(dtf) : "En cours");
                    row.createCell(2)
                            .setCellValue(s.getVehicule() != null ? s.getVehicule().getImmatriculation() : "?");
                    row.createCell(3)
                            .setCellValue((s.getPlace() != null && s.getPlace().getNomZone() != null)
                                    ? s.getPlace().getNomZone()
                                    : "-");
                    row.createCell(4)
                            .setCellValue((s.getVehicule() != null && s.getVehicule().getType() != null)
                                    ? s.getVehicule().getType().getNomType()
                                    : "-");
                    row.createCell(5).setCellValue(s.getDureeMinutes() != null ? s.getDureeMinutes() : 0);
                    row.createCell(6).setCellValue(calculateSessionAmount(s));
                    row.createCell(7).setCellValue(s.getStatut());
                }

                for (int i = 0; i < headers.length; i++) {
                    sheet.autoSizeColumn(i);
                }

                try (FileOutputStream fileOut = new FileOutputStream(file)) {
                    workbook.write(fileOut);
                }

                showAlert("Succès", "Rapport Excel exporté avec succès !");
            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Erreur", "Erreur lors de l'export Excel: " + e.getMessage());
            }
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private double calculateSessionAmount(ParkingSession session) {
        if (session.getVehicule() != null && session.getVehicule().getIdType() != 0) {
            int duration = session.getDureeMinutes() != null ? session.getDureeMinutes() : 0;
            if (duration == 0 && session.getHeureEntree() != null) {
                long diff = ChronoUnit.MINUTES.between(session.getHeureEntree(), LocalDateTime.now());
                duration = (int) diff;
            }
            if (duration > 0) {
                return dashboardService.calculatePrice(session.getVehicule().getIdType(), duration);
            }
        }
        return 0.0;
    }

    // --- Inner Class ---
    public static class SessionRow {
        private String entryDate, exitDate, plate, zone, type, duration, amount, status;

        public SessionRow(String e, String ex, String p, String z, String t, String d, String a, String s) {
            this.entryDate = e;
            this.exitDate = ex;
            this.plate = p;
            this.zone = z;
            this.type = t;
            this.duration = d;
            this.amount = a;
            this.status = s;
        }

        public String getEntryDate() {
            return entryDate;
        }

        public String getExitDate() {
            return exitDate;
        }

        public String getPlate() {
            return plate;
        }

        public String getZone() {
            return zone;
        }

        public String getType() {
            return type;
        }

        public String getDuration() {
            return duration;
        }

        public String getAmount() {
            return amount;
        }

        public String getStatus() {
            return status;
        }
    }
}
