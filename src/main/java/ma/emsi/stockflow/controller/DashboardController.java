package ma.emsi.stockflow.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.chart.PieChart;
import javafx.scene.layout.*;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.TilePane;
import ma.emsi.stockflow.model.DashboardData;
import ma.emsi.stockflow.service.DashboardService;
import javafx.geometry.Pos;
import java.time.format.DateTimeFormatter;
import java.text.NumberFormat;
import java.util.Locale;

public final class DashboardController {
    @FXML private TilePane metrics;
    @FXML private FlowPane chartRow;
    @FXML private VBox movementCard, categoryCard;
    @FXML private Label productCount;
    @FXML private Label totalUnits;
    @FXML private Label stockValue;
    @FXML private Label alertCount;
    @FXML private MovementChart movementsChart;
    @FXML private PieChart categoryChart;
    @FXML private VBox alertsList;
    @FXML private VBox recentList;

    @FXML private VBox stockCard, recentCard, legend;
    @FXML private StackPane ring;
    @FXML private HBox breakdown;
    @FXML private ToggleButton measure;
    private DashboardData snapshot;
    private java.util.function.Consumer<String> navigate = page -> {};
    void setNavigation(java.util.function.Consumer<String> navigate) { this.navigate = navigate; }
    @FXML private void openAlerts() { navigate.accept("Alertes"); }
    @FXML private void openMovements() { navigate.accept("Mouvements"); }

    @FXML private void initialize() {
        metrics.widthProperty().addListener((o, old, width) -> {
            double w = width.doubleValue();
            int columns = w >= 720 ? 4 : 2;
            metrics.setPrefColumns(columns);
            metrics.setPrefTileWidth(Math.max(0, Math.floor((w - (columns - 1) * metrics.getHgap() - 2) / columns)));
            metrics.getStyleClass().remove("compact");
            if (w < 1000) metrics.getStyleClass().add("compact");
        });
        chartRow.widthProperty().addListener((o, old, width) -> {
            double w = width.doubleValue();
            boolean stacked = w < 900;
            double available = w - chartRow.getHgap() - 2;
            double left = stacked ? w : Math.floor(available * .61);
            double right = stacked ? w : Math.floor(available - left);
            movementCard.setPrefWidth(left);
            movementCard.setMaxWidth(left);
            categoryCard.setPrefWidth(right);
            categoryCard.setMaxWidth(right);
            stockCard.setPrefWidth(left);
            stockCard.setMaxWidth(left);
            recentCard.setPrefWidth(right);
            recentCard.setMaxWidth(right);
        });
        breakdown.widthProperty().addListener((o, old, width) -> {
            double size = Math.clamp(width.doubleValue() * .44, 100, 180);
            ring.setPrefSize(size, size);
            ring.setMaxSize(size, size);
            measure.setPrefSize(size * .64, size * .64);
        });
    }

    void resize(double height) {
        double chartHeight = Math.clamp((height - 210) * .43, 240, 330);
        double listHeight = Math.clamp(height - chartHeight - 200, 190, 230);
        movementCard.setPrefHeight(chartHeight);
        categoryCard.setPrefHeight(chartHeight);
        stockCard.setPrefHeight(listHeight);
        recentCard.setPrefHeight(listHeight);
    }

    public void refresh(DashboardData data) {
        snapshot = data;
        alertsList.getChildren().clear();
        recentList.getChildren().clear();

        DashboardService service = new DashboardService(data);
        NumberFormat format = NumberFormat.getNumberInstance(Locale.FRANCE);
        format.setMaximumFractionDigits(2);
        productCount.setText(String.valueOf(service.productCount()));
        totalUnits.setText(String.valueOf(service.totalUnits()));
        stockValue.setText(format.format(service.stockValue()) + " DH");
        alertCount.setText(String.valueOf(service.lowStock().size()));

        movementsChart.refresh(service);
        updateCategories();
        alertsList.getChildren().add(stockRow("Produit", "Réf.", "Stock", "Seuil", "Statut", "muted"));
        service.lowStock().forEach(p -> {
            boolean empty = p.quantity() == 0;
            alertsList.getChildren().add(stockRow(p.name(), p.reference(), String.valueOf(p.quantity()),
                    String.valueOf(p.threshold()), empty ? "Rupture" : "Faible", empty ? "critical" : "low"));
        });
        if (service.lowStock().isEmpty()) alertsList.getChildren().add(new Label("Aucune alerte"));
        DateTimeFormatter dayFormat = DateTimeFormatter.ofPattern("dd/MM");
        service.recentMovements().forEach(m -> {
            Label arrow = new Label(m.entry() ? "↑" : "↓");
            arrow.setAccessibleText(m.entry() ? "Entrée" : "Sortie");
            arrow.getStyleClass().add(m.entry() ? "incoming" : "outgoing");
            Label date = new Label(m.date().format(dayFormat));
            date.getStyleClass().add("muted");
            Label quantity = column((m.entry() ? "+" : "−") + m.quantity(), 52);
            quantity.setAlignment(Pos.CENTER_RIGHT);
            quantity.getStyleClass().add(m.entry() ? "incoming" : "outgoing");
            recentList.getChildren().add(row(arrow, flexible(m.product()), date, quantity));
        });
        if (recentList.getChildren().isEmpty()) recentList.getChildren().add(new Label("Aucun mouvement"));
    }

    @FXML private void updateCategories() {
        if (snapshot == null) return;
        var service = new DashboardService(snapshot);
        var counts = new java.util.TreeMap<String, Integer>();
        if (measure.isSelected()) counts.putAll(service.unitsByCategory());
        else snapshot.products().forEach(p -> counts.merge(p.category(), 1, Integer::sum));
        Label number = new Label(String.valueOf(measure.isSelected() ? service.totalUnits() : service.productCount()));
        number.getStyleClass().add("donut-number");
        Label unit = new Label(measure.isSelected() ? "unités" : "références");
        unit.getStyleClass().add("muted");
        VBox center = new VBox(2, number, unit);
        center.setAlignment(Pos.CENTER);
        measure.setText(number.getText() + "\n" + unit.getText());
        measure.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        measure.setGraphic(center);
        measure.setAccessibleText(number.getText() + " " + unit.getText() + " — changer la mesure");
        categoryChart.getData().clear();
        legend.getChildren().clear();
        counts.entrySet().stream().sorted(java.util.Map.Entry.<String,Integer>comparingByValue().reversed())
                .forEach(entry -> {
                    Label dot = new Label("●");
                    dot.getStyleClass().add("key" + categoryChart.getData().size() % 8);
                    categoryChart.getData().add(new PieChart.Data(entry.getKey(), entry.getValue()));
                    legend.getChildren().add(row(dot, flexible(entry.getKey()), new Label(entry.getValue().toString())));
                });
    }

    private Label flexible(String text) {
        Label label = new Label(text);
        label.setMaxWidth(Double.MAX_VALUE);
        label.setMinWidth(0);
        label.setTooltip(new Tooltip(text));
        HBox.setHgrow(label, Priority.ALWAYS);
        return label;
    }

    private Label column(String text, double width) {
        Label label = flexible(text);
        label.setMinWidth(width);
        label.setMaxWidth(width);
        return label;
    }

    private HBox stockRow(String name, String reference, String stock, String threshold, String status, String style) {
        Label badge = column(status, 76);
        badge.setAlignment(Pos.CENTER);
        badge.getStyleClass().add(style);
        Label stockCell = column(stock, 48);
        Label thresholdCell = column(threshold, 48);
        stockCell.setAlignment(Pos.CENTER_RIGHT);
        thresholdCell.setAlignment(Pos.CENTER_RIGHT);
        HBox row = row(flexible(name), column(reference, 76), stockCell, thresholdCell, badge);
        if (style.equals("muted")) row.getStyleClass().add("columns");
        return row;
    }

    private HBox row(Label... cells) {
        HBox row = new HBox(10, cells);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("data-row");
        return row;
    }
}
