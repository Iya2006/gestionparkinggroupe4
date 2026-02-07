package com.parking.controller;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.chart.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.util.Duration;

import com.parking.service.DashboardService;
import com.parking.service.ReportService;
import com.parking.dto.*;
import com.parking.util.AnimationUtils;
import com.parking.util.ChartStyler;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Contrôleur Premium pour le tableau de bord
 * Gère les animations, le rafraîchissement automatique et les interactions
 * avancées
 */
public class DashboardHomeController {

    // ==================== Cartes statistiques ====================
    @FXML
    private VBox freeSpotsCard, occupiedSpotsCard, activeVehiclesCard, revenueCard;
    @FXML
    private Label freeSpotsLabel, occupiedSpotsLabel, activeVehiclesLabel, dailyRevenueLabel;
    @FXML
    private Label freeTrendLabel, occupiedTrendLabel, vehiclesTrendLabel, revenueTrendLabel;

    // ==================== Filtres ====================
    @FXML
    private ComboBox<String> periodFilter;
    @FXML
    private DatePicker startDatePicker, endDatePicker;
    @FXML
    private Button refreshButton, fullscreenButton;
    @FXML
    private Label lastUpdateLabel;

    // ==================== Graphiques ====================
    @FXML
    private LineChart<String, Number> hourlyRevenueChart;
    @FXML
    private BarChart<String, Number> occupationChart;
    @FXML
    private PieChart vehicleTypeChart;
    @FXML
    private AreaChart<String, Number> revenueTrendChart;

    // ==================== Statistiques détaillées ====================
    @FXML
    private Label avgDurationLabel, occupationRateLabel, peakHourLabel, mostCommonTypeLabel;
    @FXML
    private GridPane topZonesGrid;
    @FXML
    private Label infoLabel;

    private final DashboardService dashboardService = new DashboardService();
    private final ReportService reportService = new ReportService();

    private LocalDate currentStartDate;
    private LocalDate currentEndDate;
    private Timeline autoRefreshTimeline;

    @FXML
    public void initialize() {
        System.out.println("🚀 Initialisation du Dashboard Premium...");

        setupPeriodFilter();
        setDefaultPeriod();
        setupAnimations();
        refreshAllData();
        startAutoRefresh();

        System.out.println("✅ Dashboard Premium initialisé avec succès!");
    }

    /**
     * Configure le ComboBox des filtres de période
     */
    private void setupPeriodFilter() {
        ObservableList<String> periods = FXCollections.observableArrayList(
                "Aujourd'hui",
                "Cette semaine",
                "Ce mois",
                "Cette année",
                "Personnalisé");
        periodFilter.setItems(periods);
        periodFilter.setValue("Aujourd'hui");
    }

    /**
     * Définit la période par défaut (aujourd'hui)
     */
    private void setDefaultPeriod() {
        currentStartDate = LocalDate.now();
        currentEndDate = LocalDate.now();
    }

    /**
     * Configure les animations pour les cartes
     */
    private void setupAnimations() {
        // Animation de scale au survol pour les cartes
        if (freeSpotsCard != null)
            AnimationUtils.scaleOnHover(freeSpotsCard);
        if (occupiedSpotsCard != null)
            AnimationUtils.scaleOnHover(occupiedSpotsCard);
        if (activeVehiclesCard != null)
            AnimationUtils.scaleOnHover(activeVehiclesCard);
        if (revenueCard != null)
            AnimationUtils.scaleOnHover(revenueCard);
    }

    /**
     * Démarre le rafraîchissement automatique toutes les 30 secondes
     */
    private void startAutoRefresh() {
        autoRefreshTimeline = new Timeline(new KeyFrame(Duration.seconds(30), event -> {
            System.out.println("🔄 Rafraîchissement automatique...");
            refreshAllData();
        }));
        autoRefreshTimeline.setCycleCount(Timeline.INDEFINITE);
        autoRefreshTimeline.play();
    }

    /**
     * Gère le changement de période
     */
    @FXML
    public void handlePeriodChange() {
        String selected = periodFilter.getValue();
        if (selected == null)
            return;

        switch (selected) {
            case "Aujourd'hui":
                currentStartDate = LocalDate.now();
                currentEndDate = LocalDate.now();
                hideDatePickers();
                break;

            case "Cette semaine":
                currentStartDate = LocalDate.now().minusDays(LocalDate.now().getDayOfWeek().getValue() - 1);
                currentEndDate = LocalDate.now();
                hideDatePickers();
                break;

            case "Ce mois":
                currentStartDate = LocalDate.now().withDayOfMonth(1);
                currentEndDate = LocalDate.now();
                hideDatePickers();
                break;

            case "Cette année":
                currentStartDate = LocalDate.now().withDayOfYear(1);
                currentEndDate = LocalDate.now();
                hideDatePickers();
                break;

            case "Personnalisé":
                showDatePickers();
                return;
        }

        refreshAllData();
    }

    /**
     * Gère le changement de dates personnalisées
     */
    @FXML
    public void handleCustomDateChange() {
        if (startDatePicker.getValue() != null && endDatePicker.getValue() != null) {
            currentStartDate = startDatePicker.getValue();
            currentEndDate = endDatePicker.getValue();

            if (currentStartDate.isAfter(currentEndDate)) {
                showAlert("Erreur", "La date de début doit être avant la date de fin");
                return;
            }

            refreshAllData();
        }
    }

    /**
     * Rafraîchissement manuel avec animation
     */
    @FXML
    public void handleRefresh() {
        System.out.println("🔄 Rafraîchissement manuel...");

        // Animation de rotation du bouton
        if (refreshButton != null) {
            AnimationUtils.rotateAnimation(refreshButton, 360, Duration.millis(500));
        }

        refreshAllData();
        showInfo("✅ Données actualisées avec succès");
    }

    /**
     * Rafraîchit toutes les données du dashboard
     */
    private void refreshAllData() {
        try {
            // Mise à jour du label de dernière mise à jour
            updateLastUpdateLabel();

            // Statistiques en temps réel
            DashboardStats realtimeStats = dashboardService.getEnhancedDashboardStats();
            updateRealtimeStatsWithAnimation(realtimeStats);

            // Statistiques de la période
            PeriodStats stats = dashboardService.getPeriodStats(currentStartDate, currentEndDate);
            updatePeriodStats(stats);

            // Graphiques
            loadHourlyRevenueChart();
            loadOccupationChart();
            loadVehicleTypeChart();
            loadRevenueTrendChart();

            // Statistiques détaillées
            updateDetailedStats(stats);

            // Top zones
            loadTopZones();

        } catch (Exception e) {
            System.err.println("❌ ERREUR lors du rafraîchissement: " + e.getMessage());
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger les données: " + e.getMessage());
        }
    }

    /**
     * Met à jour les statistiques en temps réel avec animations
     */
    private void updateRealtimeStatsWithAnimation(DashboardStats stats) {
        // Places libres avec animation count-up
        if (freeSpotsLabel != null) {
            double currentValue = parseCurrentValue(freeSpotsLabel.getText());
            AnimationUtils.countUpAnimation(freeSpotsLabel, currentValue, stats.getPlacesLibres(), Duration.seconds(1));
        }

        // Places occupées
        if (occupiedSpotsLabel != null) {
            double currentValue = parseCurrentValue(occupiedSpotsLabel.getText());
            AnimationUtils.countUpAnimation(occupiedSpotsLabel, currentValue, stats.getPlacesOccupees(),
                    Duration.seconds(1));
        }

        // Véhicules actuels
        if (activeVehiclesLabel != null) {
            double currentValue = parseCurrentValue(activeVehiclesLabel.getText());
            AnimationUtils.countUpAnimation(activeVehiclesLabel, currentValue, stats.getVehiculesActuels(),
                    Duration.seconds(1));
        }

        // Recettes avec animation de devise
        if (dailyRevenueLabel != null) {
            double currentValue = parseCurrentCurrencyValue(dailyRevenueLabel.getText());
            AnimationUtils.countUpCurrency(dailyRevenueLabel, currentValue, stats.getRecettesJour(),
                    Duration.seconds(1));
        }
    }

    /**
     * Met à jour les statistiques de période
     */
    private void updatePeriodStats(PeriodStats stats) {
        // Indicateurs de tendance
        if (revenueTrendLabel != null) {
            String trend = formatTrend(stats.getRevenueChange(), stats.getRevenueTrend());
            revenueTrendLabel.setText(trend);
        }

        if (vehiclesTrendLabel != null) {
            String trend = formatVehiclesTrend(stats.getVehiclesChange(), stats.getVehiclesTrend());
            vehiclesTrendLabel.setText(trend);
        }
    }

    /**
     * Met à jour les statistiques détaillées
     */
    private void updateDetailedStats(PeriodStats stats) {
        if (avgDurationLabel != null) {
            avgDurationLabel.setText(String.format("%.0f min", stats.getAverageDuration()));
        }
        if (occupationRateLabel != null) {
            occupationRateLabel.setText(String.format("%.1f %%", stats.getOccupationRate()));
        }
        if (peakHourLabel != null) {
            peakHourLabel.setText(stats.getPeakHour() + "h");
        }
        if (mostCommonTypeLabel != null) {
            mostCommonTypeLabel.setText(stats.getMostCommonVehicleType());
        }
    }

    /**
     * Charge le graphique des revenus horaires
     */
    private void loadHourlyRevenueChart() {
        if (hourlyRevenueChart == null)
            return;

        hourlyRevenueChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Revenus");

        // Utiliser la méthode dynamique qui prend en compte la période sélectionnée
        List<HourlyRevenueData> hourlyData = dashboardService.getHourlyRevenue(currentStartDate, currentEndDate);

        for (HourlyRevenueData data : hourlyData) {
            series.getData().add(new XYChart.Data<>(data.getFormattedHour(), data.getRevenue()));
        }

        hourlyRevenueChart.getData().add(series);
        ChartStyler.styleLineChart(hourlyRevenueChart);
        ChartStyler.addRichTooltips(hourlyRevenueChart);
    }

    /**
     * Charge le graphique d'occupation par zone
     */
    private void loadOccupationChart() {
        if (occupationChart == null)
            return;

        occupationChart.getData().clear();

        boolean isToday = currentStartDate.equals(LocalDate.now()) && currentEndDate.equals(LocalDate.now());

        XYChart.Series<String, Number> occupiedSeries = new XYChart.Series<>();
        occupiedSeries.setName(isToday ? "Occupées" : "Total Sessions");

        XYChart.Series<String, Number> freeSeries = new XYChart.Series<>();
        freeSeries.setName("Libres");

        // Utiliser la méthode dynamique
        List<ZoneOccupation> zones = dashboardService.getOccupationByZone(currentStartDate, currentEndDate);

        for (ZoneOccupation zone : zones) {
            occupiedSeries.getData().add(new XYChart.Data<>(zone.getZoneName(), zone.getOccupiedSpots()));
            // On n'affiche les places libres que si c'est aujourd'hui (Temps réel)
            if (isToday) {
                freeSeries.getData().add(new XYChart.Data<>(zone.getZoneName(), zone.getFreeSpots()));
            } else {
                freeSeries.getData().add(new XYChart.Data<>(zone.getZoneName(), 0));
            }
        }

        occupationChart.getData().add(occupiedSeries);
        if (isToday) {
            occupationChart.getData().add(freeSeries);
        }
        ChartStyler.styleBarChart(occupationChart);
    }

    /**
     * Charge le graphique de distribution des types de véhicules
     */
    private void loadVehicleTypeChart() {
        if (vehicleTypeChart == null)
            return;

        vehicleTypeChart.getData().clear();

        Map<String, Integer> distribution = dashboardService.getVehicleTypeDistribution(currentStartDate,
                currentEndDate);

        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();

        for (Map.Entry<String, Integer> entry : distribution.entrySet()) {
            pieData.add(new PieChart.Data(entry.getKey() + " (" + entry.getValue() + ")", entry.getValue()));
        }

        vehicleTypeChart.setData(pieData);
        ChartStyler.stylePieChart(vehicleTypeChart);
        ChartStyler.applyPremiumColorsToPie(vehicleTypeChart);
        ChartStyler.addRichTooltipsToPie(vehicleTypeChart);
    }

    /**
     * Charge le graphique de tendance des revenus
     */
    private void loadRevenueTrendChart() {
        if (revenueTrendChart == null)
            return;

        revenueTrendChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Revenus");

        List<RevenueDataPoint> dataPoints = dashboardService.getRevenueByDay(currentStartDate, currentEndDate);

        for (RevenueDataPoint point : dataPoints) {
            series.getData().add(new XYChart.Data<>(point.getFormattedDate(), point.getRevenue()));
        }

        revenueTrendChart.getData().add(series);
        ChartStyler.styleAreaChart(revenueTrendChart);
    }

    /**
     * Charge le top 3 des zones performantes
     */
    private void loadTopZones() {
        if (topZonesGrid == null)
            return;

        topZonesGrid.getChildren().clear();

        List<ZonePerformance> topZones = dashboardService.getTopPerformingZones();

        if (topZones.isEmpty()) {
            Label placeholder = new Label("Aucune donnée disponible pour cette période");
            placeholder.setStyle("-fx-text-fill: #94a3b8; -fx-font-style: italic; -fx-padding: 20;");
            topZonesGrid.add(placeholder, 0, 0);
            return;
        }

        for (int i = 0; i < Math.min(3, topZones.size()); i++) {
            ZonePerformance zone = topZones.get(i);

            // Container principal de la carte
            VBox zoneCard = new VBox(10);
            zoneCard.setPrefWidth(220);
            zoneCard.setMinWidth(220);
            zoneCard.setStyle(
                    "-fx-background-color: white; " +
                            "-fx-background-radius: 12; " +
                            "-fx-padding: 15; " +
                            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2); " +
                            "-fx-border-color: " + zone.getPerformanceColor() + "; " +
                            "-fx-border-width: 0 0 0 4; " +
                            "-fx-border-radius: 2;");

            // En-tête: Rang + Nom
            javafx.scene.layout.HBox header = new javafx.scene.layout.HBox(10);
            header.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

            Label rankLabel = new Label("#" + zone.getRank());
            rankLabel.setStyle(
                    "-fx-font-size: 14px; " +
                            "-fx-font-weight: bold; " +
                            "-fx-text-fill: " + zone.getPerformanceColor() + "; " +
                            "-fx-background-color: " + zone.getPerformanceColor() + "20; " +
                            "-fx-padding: 2 8; " +
                            "-fx-background-radius: 6;");

            Label nameLabel = new Label(zone.getZoneName());
            nameLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

            header.getChildren().addAll(rankLabel, nameLabel);

            // Revenus
            VBox revenueBox = new VBox(2);
            Label revenueTitle = new Label("Revenus générés");
            revenueTitle.setStyle("-fx-font-size: 11px; -fx-text-fill: #94a3b8; -fx-font-weight: 600;");

            Label revenueValue = new Label(String.format("%.0f GNF", zone.getDailyRevenue()));
            revenueValue.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

            revenueBox.getChildren().addAll(revenueTitle, revenueValue);

            // Métriques (Véhicules + Occupation)
            javafx.scene.layout.HBox statsRow = new javafx.scene.layout.HBox(15);
            statsRow.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

            // Colonne Véhicules
            VBox vehiclesBox = new VBox(2);
            Label vehiclesTitle = new Label("Véhicules");
            vehiclesTitle.setStyle("-fx-font-size: 11px; -fx-text-fill: #94a3b8;");
            Label vehiclesValue = new Label(zone.getDailyVehicles() + " vh.");
            vehiclesValue.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #475569;");
            vehiclesBox.getChildren().addAll(vehiclesTitle, vehiclesValue);

            // Colonne Taux
            VBox occupationBox = new VBox(2);
            Label occupationTitle = new Label("Occupation");
            occupationTitle.setStyle("-fx-font-size: 11px; -fx-text-fill: #94a3b8;");
            Label occupationValue = new Label(String.format("%.1f%%", zone.getOccupationRate()));
            String rateColor = zone.getOccupationRate() > 80 ? "#ef4444"
                    : zone.getOccupationRate() > 50 ? "#f59e0b" : "#10b981";
            occupationValue.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + rateColor + ";");
            occupationBox.getChildren().addAll(occupationTitle, occupationValue);

            statsRow.getChildren().addAll(vehiclesBox, occupationBox);

            // Barre de progression
            VBox progressBox = new VBox(4);
            ProgressBar progressBar = new ProgressBar(zone.getOccupationRate() / 100.0);
            progressBar.setMaxWidth(Double.MAX_VALUE);
            progressBar.setPrefHeight(6);
            progressBar.setStyle("-fx-accent: " + zone.getPerformanceColor()
                    + "; -fx-control-inner-background: #f1f5f9; -fx-background-insets: 0;");
            progressBox.getChildren().add(progressBar);

            // Badge de performance
            javafx.scene.layout.HBox footer = new javafx.scene.layout.HBox();
            footer.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
            Label badgeLabel = new Label(zone.getPerformanceBadge());
            badgeLabel.setStyle(
                    "-fx-font-size: 10px; " +
                            "-fx-text-fill: white; " +
                            "-fx-font-weight: bold; " +
                            "-fx-background-color: " + zone.getPerformanceColor() + "; " +
                            "-fx-padding: 3 8; " +
                            "-fx-background-radius: 10;");
            footer.getChildren().add(badgeLabel);

            // Assemblage
            zoneCard.getChildren().addAll(header, revenueBox, statsRow, progressBox, footer);

            // Interaction
            AnimationUtils.scaleOnHover(zoneCard);

            topZonesGrid.add(zoneCard, i, 0);
        }
    }

    /**
     * Export PDF
     */
    @FXML
    public void handleExportPDF() {
        try {
            javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
            fileChooser.setTitle("Enregistrer le rapport PDF");
            fileChooser.setInitialFileName("Rapport_Dashboard_" + LocalDate.now() + ".pdf");
            fileChooser.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
            java.io.File file = fileChooser.showSaveDialog(freeSpotsLabel.getScene().getWindow());

            if (file != null) {
                PeriodStats stats = dashboardService.getPeriodStats(currentStartDate, currentEndDate);
                reportService.generateDashboardReport(file, stats, currentStartDate, currentEndDate);
                showInfo("✅ Rapport PDF enregistré : " + file.getName());
            }
        } catch (Exception e) {
            showAlert("Erreur", "Impossible d'exporter le PDF: " + e.getMessage());
        }
    }

    /**
     * Export Excel
     */
    @FXML
    public void handleExportExcel() {
        try {
            javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
            fileChooser.setTitle("Enregistrer le rapport Excel");
            fileChooser.setInitialFileName("Rapport_Dashboard_" + LocalDate.now() + ".xlsx");
            fileChooser.getExtensionFilters()
                    .add(new javafx.stage.FileChooser.ExtensionFilter("Excel Files", "*.xlsx"));
            java.io.File file = fileChooser.showSaveDialog(freeSpotsLabel.getScene().getWindow());

            if (file != null) {
                List<RevenueDataPoint> data = dashboardService.getRevenueByDay(currentStartDate, currentEndDate);

                List<Object[]> excelData = new java.util.ArrayList<>();
                for (RevenueDataPoint point : data) {
                    excelData.add(new Object[] { point.getDate(), point.getVehicleCount(), point.getRevenue() });
                }

                String[] headers = { "Date", "Véhicules", "Revenus (GNF)" };
                reportService.exportToExcelGeneric(headers, excelData, file);
                showInfo("✅ Rapport Excel enregistré : " + file.getName());
            }
        } catch (Exception e) {
            showAlert("Erreur", "Impossible d'exporter Excel: " + e.getMessage());
        }
    }

    /**
     * Mode plein écran
     */
    @FXML
    public void handleFullscreen() {
        showInfo("💡 Utilisez F11 pour activer/désactiver le mode plein écran");
    }

    // ==================== Méthodes utilitaires ====================

    private void updateLastUpdateLabel() {
        if (lastUpdateLabel != null) {
            String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            lastUpdateLabel.setText("• Dernière mise à jour: " + time);
        }
    }

    private void showDatePickers() {
        if (startDatePicker != null && endDatePicker != null) {
            startDatePicker.setVisible(true);
            startDatePicker.setManaged(true);
            endDatePicker.setVisible(true);
            endDatePicker.setManaged(true);

            startDatePicker.setValue(LocalDate.now().minusDays(7));
            endDatePicker.setValue(LocalDate.now());
        }
    }

    private void hideDatePickers() {
        if (startDatePicker != null && endDatePicker != null) {
            startDatePicker.setVisible(false);
            startDatePicker.setManaged(false);
            endDatePicker.setVisible(false);
            endDatePicker.setManaged(false);
        }
    }

    private String formatTrend(double changePercent, PeriodStats.TrendDirection trend) {
        String symbol = trend == PeriodStats.TrendDirection.UP ? "↑"
                : trend == PeriodStats.TrendDirection.DOWN ? "↓" : "→";
        return String.format("%s %.1f%%", symbol, Math.abs(changePercent));
    }

    private String formatVehiclesTrend(int change, PeriodStats.TrendDirection trend) {
        String symbol = trend == PeriodStats.TrendDirection.UP ? "↑"
                : trend == PeriodStats.TrendDirection.DOWN ? "↓" : "→";
        return String.format("%s %d véhicules", symbol, Math.abs(change));
    }

    private double parseCurrentValue(String text) {
        try {
            return Double.parseDouble(text.replaceAll("[^0-9.]", ""));
        } catch (Exception e) {
            return 0;
        }
    }

    private double parseCurrentCurrencyValue(String text) {
        try {
            return Double.parseDouble(text.replaceAll("[^0-9.]", ""));
        } catch (Exception e) {
            return 0;
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String message) {
        if (infoLabel != null) {
            infoLabel.setText(message);

            new Thread(() -> {
                try {
                    Thread.sleep(5000);
                    javafx.application.Platform.runLater(
                            () -> infoLabel.setText(
                                    "💡 Les données se rafraîchissent automatiquement toutes les 30 secondes"));
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();
        }
    }

    /**
     * Nettoyage lors de la fermeture
     */
    public void shutdown() {
        if (autoRefreshTimeline != null) {
            autoRefreshTimeline.stop();
        }
    }
}