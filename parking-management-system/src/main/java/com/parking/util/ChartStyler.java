package com.parking.util;

import javafx.scene.chart.*;
import javafx.scene.control.Tooltip;
import javafx.scene.Node;
import javafx.util.Duration;

/**
 * Utilitaires pour styliser les graphiques JavaFX
 * Applique des styles premium et des interactions avancées
 */
public class ChartStyler {

    // Palette de couleurs premium
    private static final String[] PREMIUM_COLORS = {
            "#667eea", // Violet
            "#10b981", // Vert
            "#f59e0b", // Orange
            "#ef4444", // Rouge
            "#3b82f6", // Bleu
            "#8b5cf6", // Violet foncé
            "#ec4899", // Rose
            "#14b8a6" // Teal
    };

    /**
     * Applique un style premium à un LineChart
     */
    public static void styleLineChart(LineChart<String, Number> chart) {
        chart.setStyle("-fx-background-color: transparent;");
        chart.setLegendVisible(false);
        chart.setAnimated(true);
        chart.setCreateSymbols(true);

        // Style des axes
        styleAxis(chart.getXAxis());
        styleAxis(chart.getYAxis());
    }

    /**
     * Applique un style premium à un BarChart
     */
    public static void styleBarChart(BarChart<String, Number> chart) {
        chart.setStyle("-fx-background-color: transparent;");
        chart.setAnimated(true);
        chart.setBarGap(5);
        chart.setCategoryGap(15);

        // Style des axes
        styleAxis(chart.getXAxis());
        styleAxis(chart.getYAxis());
    }

    /**
     * Applique un style premium à un PieChart
     */
    public static void stylePieChart(PieChart chart) {
        chart.setStyle("-fx-background-color: transparent;");
        chart.setAnimated(true);
        chart.setStartAngle(90);
        chart.setLabelsVisible(true);
        chart.setLabelLineLength(10);
    }

    /**
     * Applique un style premium à un AreaChart
     */
    public static void styleAreaChart(AreaChart<String, Number> chart) {
        chart.setStyle("-fx-background-color: transparent;");
        chart.setAnimated(true);
        chart.setCreateSymbols(false);

        // Style des axes
        styleAxis(chart.getXAxis());
        styleAxis(chart.getYAxis());
    }

    /**
     * Style un axe de graphique
     */
    private static void styleAxis(Axis<?> axis) {
        axis.setStyle(
                "-fx-tick-label-fill: #64748b; " +
                        "-fx-font-size: 12px; " +
                        "-fx-font-family: 'Inter', 'Roboto', sans-serif;");
    }

    /**
     * Applique des couleurs premium aux séries d'un graphique
     */
    public static void applyPremiumColors(XYChart<?, ?> chart) {
        int colorIndex = 0;
        for (XYChart.Series<?, ?> series : chart.getData()) {
            String color = PREMIUM_COLORS[colorIndex % PREMIUM_COLORS.length];

            for (XYChart.Data<?, ?> data : series.getData()) {
                Node node = data.getNode();
                if (node != null) {
                    node.setStyle("-fx-background-color: " + color + ";");
                }
            }

            colorIndex++;
        }
    }

    /**
     * Applique des couleurs premium à un PieChart
     */
    public static void applyPremiumColorsToPie(PieChart chart) {
        int colorIndex = 0;
        for (PieChart.Data data : chart.getData()) {
            String color = PREMIUM_COLORS[colorIndex % PREMIUM_COLORS.length];
            data.getNode().setStyle("-fx-pie-color: " + color + ";");
            colorIndex++;
        }
    }

    /**
     * Ajoute des tooltips enrichis aux données d'un graphique
     */
    public static void addRichTooltips(XYChart<String, Number> chart) {
        for (XYChart.Series<String, Number> series : chart.getData()) {
            for (XYChart.Data<String, Number> data : series.getData()) {
                Node node = data.getNode();
                if (node != null) {
                    Tooltip tooltip = new Tooltip(
                            data.getXValue() + "\n" +
                                    String.format("%,.0f GNF", data.getYValue().doubleValue()));
                    tooltip.setStyle(
                            "-fx-background-color: rgba(0, 0, 0, 0.9); " +
                                    "-fx-text-fill: white; " +
                                    "-fx-font-size: 13px; " +
                                    "-fx-padding: 8px 12px; " +
                                    "-fx-background-radius: 6px;");
                    tooltip.setShowDelay(Duration.millis(100));
                    Tooltip.install(node, tooltip);

                    // Animation au survol
                    node.setOnMouseEntered(e -> {
                        node.setStyle(
                                node.getStyle() + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0, 0, 3);");
                    });
                    node.setOnMouseExited(e -> {
                        node.setStyle(node.getStyle()
                                .replace("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0, 0, 3);", ""));
                    });
                }
            }
        }
    }

    /**
     * Ajoute des tooltips enrichis à un PieChart
     */
    public static void addRichTooltipsToPie(PieChart chart) {
        double total = chart.getData().stream()
                .mapToDouble(PieChart.Data::getPieValue)
                .sum();

        for (PieChart.Data data : chart.getData()) {
            Node node = data.getNode();
            if (node != null) {
                double percentage = (data.getPieValue() / total) * 100;
                Tooltip tooltip = new Tooltip(
                        data.getName() + "\n" +
                                String.format("%.0f véhicules (%.1f%%)", data.getPieValue(), percentage));
                tooltip.setStyle(
                        "-fx-background-color: rgba(0, 0, 0, 0.9); " +
                                "-fx-text-fill: white; " +
                                "-fx-font-size: 13px; " +
                                "-fx-padding: 8px 12px; " +
                                "-fx-background-radius: 6px;");
                tooltip.setShowDelay(Duration.millis(100));
                Tooltip.install(node, tooltip);
            }
        }
    }

    /**
     * Applique un gradient à une série de LineChart
     */
    public static void applyGradientToLine(XYChart.Series<String, Number> series, String startColor, String endColor) {
        for (XYChart.Data<String, Number> data : series.getData()) {
            Node node = data.getNode();
            if (node != null) {
                node.setStyle(
                        "-fx-background-color: linear-gradient(to bottom, " + startColor + ", " + endColor + ");");
            }
        }
    }

    /**
     * Retourne une couleur premium par index
     */
    public static String getPremiumColor(int index) {
        return PREMIUM_COLORS[index % PREMIUM_COLORS.length];
    }

    /**
     * Retourne toutes les couleurs premium
     */
    public static String[] getAllPremiumColors() {
        return PREMIUM_COLORS.clone();
    }
}
