package ma.emsi.stockflow.controller;

import javafx.fxml.FXML;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import ma.emsi.stockflow.model.DashboardData;
import ma.emsi.stockflow.model.DashboardData.Product;
import ma.emsi.stockflow.service.*;
import java.io.File;
import java.time.LocalDate;
import java.util.function.Function;

public final class ReportsController {
    @FXML private VBox alertsPanel, reportsPanel;
    @FXML private TableView<Product> alertsTable;
    @FXML private Label alertSummary, reportSummary, exportStatus;
    @FXML private ComboBox<String> alertFilter;
    @FXML private Button inventoryExport, alertsExport, movementsExport;
    private CatalogService catalog;
    private boolean exporting;

    @FXML private void initialize() {
        column("Référence", Product::reference, 105);
        column("Produit", Product::name, 165);
        column("Catégorie", Product::category, 120);
        column("Stock", p -> Integer.toString(p.quantity()), 75);
        column("Seuil", p -> Integer.toString(p.threshold()), 75);
        column("État", p -> p.quantity() == 0 ? "Rupture" : "Stock faible", 110);
        alertFilter.setItems(FXCollections.observableArrayList("Toutes", "Ruptures", "Stock faible"));
        alertFilter.setValue("Toutes");
        alertFilter.valueProperty().addListener((o,a,b) -> refresh());
    }

    private void column(String name, Function<Product,String> value, double width) {
        TableColumn<Product,String> col = new TableColumn<>(name);
        col.setCellValueFactory(c -> new ReadOnlyStringWrapper(value.apply(c.getValue())));
        col.setPrefWidth(width);
        if (name.equals("Stock") || name.equals("Seuil")) col.setStyle("-fx-alignment: CENTER_RIGHT;");
        if (name.equals("État")) col.setCellFactory(column -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(null); setGraphic(null);
                if (!empty && item != null) {
                    Label badge = new Label(item);
                    badge.getStyleClass().add("Rupture".equals(item) ? "critical" : "low");
                    setGraphic(badge);
                }
            }
        });
        alertsTable.getColumns().add(col);
    }

    public void configure(CatalogService catalog) { this.catalog = catalog; refresh(); }

    public void showAlerts(boolean alerts) {
        alertsPanel.setVisible(alerts); alertsPanel.setManaged(alerts);
        reportsPanel.setVisible(!alerts); reportsPanel.setManaged(!alerts);
        refresh();
    }

    public void refresh() {
        if (catalog == null) return;
        DashboardData snapshot = catalog.snapshot();
        var service = new DashboardService(snapshot);
        var alerts = service.lowStock();
        long empty = alerts.stream().filter(p -> p.quantity() == 0).count();
        String filter = alertFilter.getValue();
        var rows = alerts.stream().filter(p -> "Ruptures".equals(filter) ? p.quantity() == 0
                : !"Stock faible".equals(filter) || p.quantity() > 0).toList();
        alertsTable.setItems(FXCollections.observableArrayList(rows));
        alertsTable.refresh();
        alertSummary.setText(alerts.size() + " alerte(s) · " + empty + " rupture(s)");
        reportSummary.setText(service.productCount() + " référence(s) · " + snapshot.movements().size()
                + " mouvement(s) · " + alerts.size() + " alerte(s)");
    }

    @FXML private void exportInventory() { export(ReportService.Type.INVENTORY); }
    @FXML private void exportAlerts() { export(ReportService.Type.ALERTS); }
    @FXML private void exportMovements() { export(ReportService.Type.MOVEMENTS); }

    private void export(ReportService.Type type) {
        if (exporting || catalog == null) return;
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Exporter le rapport CSV");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichier CSV", "*.csv"));
        chooser.setInitialFileName("stockflow-" + type.name().toLowerCase(java.util.Locale.ROOT) + "-" + LocalDate.now() + ".csv");
        File file = chooser.showSaveDialog(reportsPanel.getScene().getWindow());
        if (file == null) return;
        DashboardData snapshot = catalog.snapshot();
        Task<Void> task = new Task<>() {
            @Override protected Void call() throws Exception {
                new ReportService().export(file.toPath(), snapshot, type);
                return null;
            }
        };
        setBusy(true);
        exportStatus.setText("Export en cours…");
        task.setOnSucceeded(e -> { setBusy(false); exportStatus.setText("Rapport enregistré : " + file.getName()); });
        task.setOnFailed(e -> { setBusy(false); exportStatus.setText("Échec de l’export. Vérifiez le fichier et les permissions."); });
        Thread worker = new Thread(task, "stockflow-csv-export");
        worker.setDaemon(true);
        worker.start();
    }

    private void setBusy(boolean value) {
        exporting = value;
        inventoryExport.setDisable(value); alertsExport.setDisable(value); movementsExport.setDisable(value);
    }
}
