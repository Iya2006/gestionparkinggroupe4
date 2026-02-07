package com.parking.controller;

import com.parking.dao.impl.ActivityLogDAOImpl;
import com.parking.model.ActivityLog;
import com.parking.service.ReportService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import javafx.concurrent.Task;
import javafx.scene.layout.VBox;
import javafx.scene.layout.GridPane;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Contrôleur amélioré pour l'historique des activités
 */
public class ActivityLogController {

    // ==================== Tableau ====================
    @FXML
    private TableView<ActivityLog> logTable;
    @FXML
    private TableColumn<ActivityLog, String> colDate;
    @FXML
    private TableColumn<ActivityLog, String> colId;
    @FXML
    private TableColumn<ActivityLog, String> colUser;
    @FXML
    private TableColumn<ActivityLog, String> colAction;
    @FXML
    private TableColumn<ActivityLog, String> colModule;
    @FXML
    private TableColumn<ActivityLog, String> colDescription;
    @FXML
    private TableColumn<ActivityLog, String> colIp;

    // ==================== Filtres ====================
    @FXML
    private TextField searchField;
    @FXML
    private ComboBox<String> periodFilter;
    @FXML
    private ComboBox<String> moduleFilter;
    @FXML
    private ComboBox<String> actionFilter;
    @FXML
    private ComboBox<String> userFilter;
    @FXML
    private DatePicker startDatePicker;
    @FXML
    private DatePicker endDatePicker;

    // ==================== Labels ====================
    @FXML
    private Label totalActivitiesLabel;
    @FXML
    private Label todayActivitiesLabel;
    @FXML
    private Label weekActivitiesLabel;
    @FXML
    private Label activeUsersLabel;
    @FXML
    private Label resultCountLabel;
    @FXML
    private Label infoLabel;
    @FXML
    private VBox loadingPane;

    private static final Logger logger = LoggerFactory.getLogger(ActivityLogController.class);
    private final ActivityLogDAOImpl logDAO = new ActivityLogDAOImpl();
    private final ReportService reportService = new ReportService();
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private List<ActivityLog> allLogs = new ArrayList<>();
    private List<ActivityLog> filteredLogs = new ArrayList<>();

    private LocalDateTime filterStartDate;
    private LocalDateTime filterEndDate;

    @FXML
    public void initialize() {
        setupColumns();
        setupFilters();

        // Add listeners for automatic filtering
        if (searchField != null) {
            searchField.textProperty().addListener((observable, oldValue, newValue) -> applyFilters());
        }

        if (moduleFilter != null) {
            moduleFilter.valueProperty().addListener((observable, oldValue, newValue) -> applyFilters());
        }

        if (actionFilter != null) {
            actionFilter.valueProperty().addListener((observable, oldValue, newValue) -> applyFilters());
        }

        loadLogs();
        updateStatistics();

        // Custom placeholder for empty table
        Label placeholder = new Label("Aucune activité trouvée");
        placeholder.setStyle("-fx-text-fill: #858796; -fx-font-size: 16px; -fx-font-style: italic;");
        logTable.setPlaceholder(placeholder);
    }

    private void setupColumns() {
        // Colonne ID
        colId.setCellValueFactory(
                cellData -> new SimpleStringProperty(String.valueOf(cellData.getValue().getIdLog())));

        // Colonne Date/Heure
        colDate.setCellValueFactory(
                cellData -> new SimpleStringProperty(cellData.getValue().getDateAction().format(formatter)));

        // Colonne Utilisateur
        colUser.setCellValueFactory(cellData -> {
            String id = cellData.getValue().getUserIdentifiant();
            return new SimpleStringProperty(id != null ? id : "Système");
        });

        // Colonne Action
        colAction.setCellValueFactory(
                cellData -> new SimpleStringProperty(formatAction(cellData.getValue().getAction())));

        colAction.setCellFactory(column -> new TableCell<ActivityLog, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    getStyleClass().removeAll("badge", "badge-success", "badge-warning", "badge-danger",
                            "badge-info", "badge-primary");
                } else {
                    setText(item);

                    // Nettoyage des styles précédents
                    getStyleClass().removeAll("badge", "badge-success", "badge-warning", "badge-danger",
                            "badge-info", "badge-primary");

                    // Application des classes CSS
                    getStyleClass().add("badge");

                    String styleCheck = item.toUpperCase();
                    if (styleCheck.contains("CONNEXION") || styleCheck.contains("LOGIN")
                            || styleCheck.contains("SUCCÈS") || styleCheck.contains("SUCCESS")) {
                        getStyleClass().add("badge-success");
                    } else if (styleCheck.contains("DÉCONNEXION") || styleCheck.contains("LOGOUT")) {
                        getStyleClass().add("badge-warning");
                    } else if (styleCheck.contains("ÉCHEC") || styleCheck.contains("FAILURE")
                            || styleCheck.contains("ERREUR") || styleCheck.contains("SUPPRESSION")
                            || styleCheck.contains("DELETE")) {
                        getStyleClass().add("badge-danger");
                    } else if (styleCheck.contains("CRÉATION") || styleCheck.contains("CREATE")
                            || styleCheck.contains("AJOUT")) {
                        getStyleClass().add("badge-primary");
                    } else if (styleCheck.contains("PAIEMENT") || styleCheck.contains("PAYMENT")) {
                        getStyleClass().add("badge-info");
                    } else {
                        // Style par défaut pour les autres actions
                        setStyle("-fx-text-fill: #5a5c69; -fx-font-weight: bold;");
                    }
                }
            }
        });

        // Colonne Table (Module)
        colModule.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getModule()));

        // Colonne Détails (Description)
        colDescription.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue().getDescription() != null ? cellData.getValue().getDescription() : "-"));

        colIp.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue().getIpAddress() != null ? cellData.getValue().getIpAddress() : "-"));
    }

    private void setupFilters() {
        // Filtre de période
        ObservableList<String> periods = FXCollections.observableArrayList(
                "Toutes les périodes",
                "Aujourd'hui",
                "Cette semaine",
                "Ce mois",
                "Cette année",
                "Personnalisé");
        periodFilter.setItems(periods);
        periodFilter.setValue("Toutes les périodes");

        // Filtre de module
        moduleFilter.setItems(FXCollections.observableArrayList(
                "Tous les modules", "AUTH", "PARKING", "PAYMENT", "ADMIN", "REPORT"));
        moduleFilter.setValue("Tous les modules");

        // Filtre d'action
        actionFilter.setItems(FXCollections.observableArrayList(
                "Toutes les actions", "LOGIN", "LOGOUT", "CREATE", "UPDATE", "DELETE", "EXPORT",
                "VEHICLE_ENTRY", "VEHICLE_EXIT", "PAYMENT"));
        actionFilter.setValue("Toutes les actions");

        // Filtre par utilisateur
        setupUserFilter();
    }

    private void setupUserFilter() {
        if (userFilter == null) {
            logger.warn("userFilter ComboBox is null in setupUserFilter");
            return;
        }

        try {
            // Charger tous les utilisateurs uniques depuis les logs
            List<String> users = new ArrayList<>();
            users.add("Tous les utilisateurs");

            // Obtenir les utilisateurs uniques depuis la base
            List<ActivityLog> tempLogs = new ArrayList<>();
            try {
                if (logDAO != null) {
                    tempLogs = logDAO.findAll();
                }
            } catch (Exception dbEx) {
                logger.error("Erreur DB dans setupUserFilter: {}", dbEx.getMessage());
                // Continue with empty list
            }

            if (tempLogs != null) {
                Set<String> uniqueUsers = tempLogs.stream()
                        .map(log -> log.getUserIdentifiant() != null ? log.getUserIdentifiant() : "Système")
                        .collect(java.util.stream.Collectors.toSet());

                users.addAll(uniqueUsers.stream().sorted().collect(java.util.stream.Collectors.toList()));
            }

            userFilter.setItems(FXCollections.observableArrayList(users));
            userFilter.setValue("Tous les utilisateurs");

            // Ajouter listener pour filtrage automatique
            userFilter.valueProperty().addListener((observable, oldValue, newValue) -> applyFilters());
        } catch (Exception e) {
            logger.error("Erreur lors du chargement des utilisateurs pour le filtre", e);
            if (userFilter != null) {
                userFilter.setItems(FXCollections.observableArrayList("Tous les utilisateurs"));
                userFilter.setValue("Tous les utilisateurs");
            }
        }
    }

    public void loadLogs() {
        // Afficher l'indicateur de chargement
        if (loadingPane != null)
            loadingPane.setVisible(true);
        showInfo("⏳ Chargement des activités en cours...");

        Task<List<ActivityLog>> task = new Task<>() {
            @Override
            protected List<ActivityLog> call() throws Exception {
                logger.info("Début du chargement asynchrone des logs");
                return logDAO.findAll();
            }
        };

        task.setOnSucceeded(e -> {
            allLogs = task.getValue();
            logger.info("Nombre de logs chargés: {}", allLogs.size());

            if (allLogs.isEmpty()) {
                showInfo("ℹ️ Aucune activité enregistrée pour le moment");
            } else {
                showInfo("✅ " + allLogs.size() + " activités chargées avec succès");
            }

            // Initialiser le filtre utilisateur si nécessaire (seulement au premier
            // chargement)
            if (userFilter != null && (userFilter.getItems() == null || userFilter.getItems().isEmpty())) {
                setupUserFilter();
            }

            applyFilters();
            if (loadingPane != null)
                loadingPane.setVisible(false);
        });

        task.setOnFailed(e -> {
            Throwable ex = task.getException();
            logger.error("Erreur lors du chargement des logs", ex);
            System.err.println("Erreur majeure: " + ex.getMessage());
            ex.printStackTrace();

            showAlert("Erreur de chargement",
                    "Impossible de charger les logs d'activité.\n\n" +
                            "Détails: " + ex.getMessage());

            allLogs = new ArrayList<>();
            filteredLogs = new ArrayList<>();
            logTable.setItems(FXCollections.observableArrayList());
            updateResultCount();

            if (loadingPane != null)
                loadingPane.setVisible(false);
        });

        new Thread(task).start();
    }

    @FXML
    private Pagination pagination;

    // Nombre d'éléments par page (demandé par l'utilisateur: voir de 1 à 100)
    private static final int ITEMS_PER_PAGE = 100;

    private void applyFilters() {
        filteredLogs = allLogs.stream()
                .filter(this::matchesSearchFilter)
                .filter(this::matchesPeriodFilter)
                .filter(this::matchesModuleFilter)
                .filter(this::matchesActionFilter)
                .filter(this::matchesUserFilter)
                .collect(Collectors.toList());

        // Trier par date décroissante (plus récent en premier)
        filteredLogs.sort((a, b) -> b.getDateAction().compareTo(a.getDateAction()));

        // Mise à jour de la pagination
        int pageCount = (int) Math.ceil((double) filteredLogs.size() / ITEMS_PER_PAGE);
        if (pageCount == 0)
            pageCount = 1;

        if (pagination != null) {
            pagination.setPageCount(pageCount);
            // Réinitialiser à la première page lors d'un filtrage
            pagination.setCurrentPageIndex(0);
            updateTablePage(0);

            // Listener pour le changement de page
            pagination.currentPageIndexProperty().addListener((obs, oldIndex, newIndex) -> {
                updateTablePage(newIndex.intValue());
            });
        } else {
            // Fallback si pas de pagination
            logTable.setItems(FXCollections.observableArrayList(filteredLogs));
        }

        updateResultCount();
    }

    private void updateTablePage(int pageIndex) {
        int fromIndex = pageIndex * ITEMS_PER_PAGE;
        int toIndex = Math.min(fromIndex + ITEMS_PER_PAGE, filteredLogs.size());

        if (fromIndex >= filteredLogs.size()) {
            logTable.setItems(FXCollections.observableArrayList());
        } else {
            List<ActivityLog> pageItems = filteredLogs.subList(fromIndex, toIndex);
            logTable.setItems(FXCollections.observableArrayList(pageItems));
        }
    }

    private boolean matchesSearchFilter(ActivityLog log) {
        if (searchField == null || searchField.getText() == null || searchField.getText().trim().isEmpty()) {
            return true;
        }
        String search = searchField.getText().trim().toLowerCase();

        String userId = log.getUserIdentifiant() != null ? log.getUserIdentifiant() : "système";

        return userId.toLowerCase().contains(search) ||
                (log.getAction() != null && log.getAction().toLowerCase().contains(search)) ||
                (log.getDescription() != null && log.getDescription().toLowerCase().contains(search)) ||
                (log.getModule() != null && log.getModule().toLowerCase().contains(search));
    }

    private boolean matchesPeriodFilter(ActivityLog log) {
        if (filterStartDate != null && log.getDateAction().isBefore(filterStartDate)) {
            return false;
        }
        if (filterEndDate != null && log.getDateAction().isAfter(filterEndDate)) {
            return false;
        }
        return true;
    }

    private boolean matchesModuleFilter(ActivityLog log) {
        if (moduleFilter == null || "Tous les modules".equals(moduleFilter.getValue())) {
            return true;
        }
        return log.getModule() != null && log.getModule().equalsIgnoreCase(moduleFilter.getValue());
    }

    private boolean matchesActionFilter(ActivityLog log) {
        if (actionFilter == null || "Toutes les actions".equals(actionFilter.getValue())) {
            return true;
        }
        return log.getAction() != null && log.getAction().toUpperCase().contains(actionFilter.getValue());
    }

    private boolean matchesUserFilter(ActivityLog log) {
        if (userFilter == null || "Tous les utilisateurs".equals(userFilter.getValue())) {
            return true;
        }
        String logUser = log.getUserIdentifiant() != null ? log.getUserIdentifiant() : "Système";
        return logUser.equals(userFilter.getValue());
    }

    @FXML
    public void handleSearch() {
        applyFilters();
    }

    @FXML
    public void handlePeriodChange() {
        String selected = periodFilter.getValue();
        if (selected == null)
            return;

        LocalDateTime now = LocalDateTime.now();

        switch (selected) {
            case "Aujourd'hui":
                filterStartDate = now.toLocalDate().atStartOfDay();
                filterEndDate = now;
                hideDatePickers();
                break;
            case "Cette semaine":
                filterStartDate = now.minusDays(now.getDayOfWeek().getValue() - 1).toLocalDate().atStartOfDay();
                filterEndDate = now;
                hideDatePickers();
                break;
            case "Ce mois":
                filterStartDate = now.withDayOfMonth(1).toLocalDate().atStartOfDay();
                filterEndDate = now;
                hideDatePickers();
                break;
            case "Cette année":
                filterStartDate = now.withDayOfYear(1).toLocalDate().atStartOfDay();
                filterEndDate = now;
                hideDatePickers();
                break;
            case "Personnalisé":
                showDatePickers();
                return;
            default:
                filterStartDate = null;
                filterEndDate = null;
                hideDatePickers();
                break;
        }
        applyFilters();
    }

    @FXML
    public void handleModuleChange() {
        applyFilters();
    }

    @FXML
    public void handleActionChange() {
        applyFilters();
    }

    @FXML
    public void handleCustomDateChange() {
        if (startDatePicker.getValue() != null && endDatePicker.getValue() != null) {
            filterStartDate = startDatePicker.getValue().atStartOfDay();
            filterEndDate = endDatePicker.getValue().atTime(23, 59, 59);
            applyFilters();
        }
    }

    @FXML
    public void handleResetFilters() {
        searchField.clear();
        periodFilter.setValue("Toutes les périodes");
        moduleFilter.setValue("Tous les modules");
        actionFilter.setValue("Toutes les actions");
        filterStartDate = null;
        filterEndDate = null;
        hideDatePickers();
        applyFilters();
        showInfo("✅ Filtres réinitialisés");
    }

    @FXML
    private GridPane statsGrid;
    @FXML
    private VBox filtersBox;
    @FXML
    private ToggleButton viewToggle;

    @FXML
    public void handleViewToggle() {
        boolean expanded = viewToggle.isSelected();

        // Cacher/Afficher les stats et filtres
        if (statsGrid != null) {
            statsGrid.setVisible(!expanded);
            statsGrid.setManaged(!expanded);
        }

        if (filtersBox != null) {
            filtersBox.setVisible(!expanded);
            filtersBox.setManaged(!expanded);
        }

        viewToggle.setText(expanded ? "⛶ Vue Normale" : "⛶ Vue Étendue");
    }

    @FXML
    public void handleRefresh() {
        loadLogs();
        updateStatistics();
        showInfo("✅ Données actualisées");
    }

    @FXML
    public void handleExportPDF() {
        try {
            javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
            fileChooser.setTitle("Enregistrer l'historique PDF");
            fileChooser.setInitialFileName("Historique_Activites_" + LocalDate.now() + ".pdf");
            fileChooser.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
            java.io.File file = fileChooser.showSaveDialog(logTable.getScene().getWindow());

            if (file != null) {
                // Conversion des logs en format adapté
                List<Object[]> reportData = new ArrayList<>();
                for (ActivityLog log : filteredLogs) {
                    reportData.add(new Object[] {
                            log.getDateAction().format(formatter),
                            log.getUserIdentifiant() != null ? log.getUserIdentifiant() : "Système",
                            log.getModule(),
                            formatAction(log.getAction()),
                            log.getDescription() != null ? log.getDescription() : "-"
                    });
                }

                reportService.generateActivityReport(file, reportData);
                showInfo("✅ Export PDF enregistré : " + file.getName());
            }
        } catch (Exception e) {
            showAlert("Erreur", "Impossible d'exporter le PDF: " + e.getMessage());
        }
    }

    @FXML
    public void handleExportExcel() {
        try {
            javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
            fileChooser.setTitle("Enregistrer l'historique Excel");
            fileChooser.setInitialFileName("Historique_Activites_" + LocalDate.now() + ".xlsx");
            fileChooser.getExtensionFilters()
                    .add(new javafx.stage.FileChooser.ExtensionFilter("Excel Files", "*.xlsx"));
            java.io.File file = fileChooser.showSaveDialog(logTable.getScene().getWindow());

            if (file != null) {
                List<Object[]> excelData = new ArrayList<>();
                for (ActivityLog log : filteredLogs) {
                    excelData.add(new Object[] {
                            log.getDateAction().format(formatter),
                            log.getUserIdentifiant() != null ? log.getUserIdentifiant() : "Système",
                            log.getModule(),
                            formatAction(log.getAction()),
                            log.getDescription() != null ? log.getDescription() : "-",
                            log.getIpAddress() != null ? log.getIpAddress() : "-"
                    });
                }

                String[] headers = { "Date & Heure", "Utilisateur", "Module", "Action", "Description", "Adresse IP" };

                reportService.exportToExcelGeneric(headers, excelData, file);
                showInfo("✅ Export Excel enregistré : " + file.getName());
            }
        } catch (Exception e) {
            showAlert("Erreur", "Impossible d'exporter Excel: " + e.getMessage());
        }
    }

    private void updateStatistics() {
        if (totalActivitiesLabel != null) {
            totalActivitiesLabel.setText(String.valueOf(allLogs.size()));
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime todayStart = now.toLocalDate().atStartOfDay();
        LocalDateTime weekStart = now.minusDays(now.getDayOfWeek().getValue() - 1).toLocalDate().atStartOfDay();

        long todayCount = allLogs.stream()
                .filter(log -> log.getDateAction().isAfter(todayStart))
                .count();

        long weekCount = allLogs.stream()
                .filter(log -> log.getDateAction().isAfter(weekStart))
                .count();

        long activeUsers = allLogs.stream()
                .filter(log -> log.getUserIdentifiant() != null)
                .map(ActivityLog::getUserIdentifiant)
                .distinct()
                .count();

        if (todayActivitiesLabel != null) {
            todayActivitiesLabel.setText(String.valueOf(todayCount));
        }
        if (weekActivitiesLabel != null) {
            weekActivitiesLabel.setText(String.valueOf(weekCount));
        }
        if (activeUsersLabel != null) {
            activeUsersLabel.setText(String.valueOf(activeUsers));
        }
    }

    private void updateResultCount() {
        if (resultCountLabel != null) {
            resultCountLabel.setText(filteredLogs.size() + " résultat" + (filteredLogs.size() > 1 ? "s" : ""));
        }
    }

    private String formatAction(String action) {
        if (action == null)
            return "-";

        String lower = action.replace("_", " ").toLowerCase();
        StringBuilder sb = new StringBuilder();
        boolean capitalizeNext = true;

        for (char c : lower.toCharArray()) {
            if (Character.isWhitespace(c)) {
                capitalizeNext = true;
                sb.append(c);
            } else if (capitalizeNext) {
                sb.append(Character.toUpperCase(c));
                capitalizeNext = false;
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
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
                    javafx.application.Platform
                            .runLater(() -> infoLabel.setText("💡 Utilisez les filtres pour affiner votre recherche"));
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();
        }
    }
}
