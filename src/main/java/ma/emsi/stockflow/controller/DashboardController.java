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

    @FXML private void initialize() {
        metrics.widthProperty().addListener((o, old, width) -> {
            double w = width.doubleValue();
            int columns = w >= 720 ? 4 : 2;
            metrics.setPrefTileWidth(Math.max(130, Math.floor((w - (columns - 1) * metrics.getHgap()) / columns)));
            metrics.getStyleClass().remove("compact");
            if (w < 1000) metrics.getStyleClass().add("compact");
        });
        chartRow.widthProperty().addListener((o, old, width) -> {
            double w = width.doubleValue();
            boolean stacked = w < 900;
            double available = w - chartRow.getHgap();
            double left = stacked ? w : Math.floor(available * .61);
            double right = stacked ? w : Math.floor(available - left);
            movementCard.setPrefWidth(left);
            categoryCard.setPrefWidth(right);
            stockCard.setPrefWidth(left);
            recentCard.setPrefWidth(right);
        });
        breakdown.widthProperty().addListener((o, old, width) -> {
            double size = Math.clamp(width.doubleValue() * .48, 120, 210);
            ring.setPrefSize(size, size);
            ring.setMaxSize(size, size);
            measure.setPrefSize(size * .64, size * .64);
        });
    }

    void resize(double height) {
        double chartHeight = Math.clamp((height - 275) * .55, 265, 490);
        double listHeight = Math.clamp(height - chartHeight - 275, 245, 380);
        movementCard.setPrefHeight(chartHeight);
        categoryCard.setMinHeight(chartHeight);
        stockCard.setMinHeight(listHeight);
        recentCard.setMinHeight(listHeight);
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
            arrow.getStyleClass().add(m.entry() ? "incoming" : "outgoing");
            Label date = new Label(m.date().format(dayFormat));
            date.getStyleClass().add("muted");
            recentList.getChildren().add(row(arrow, flexible(m.product()), date,
                    new Label((m.entry() ? "+" : "−") + m.quantity())));
        });
        if (recentList.getChildren().isEmpty()) recentList.getChildren().add(new Label("Aucun mouvement"));
    }

    @FXML private void updateCategories() {
        var service = new DashboardService(snapshot);
        var counts = new java.util.TreeMap<String, Integer>();
        if (measure.isSelected()) counts.putAll(service.unitsByCategory());
        else snapshot.products().forEach(p -> counts.merge(p.category(), 1, Integer::sum));
        measure.setText(measure.isSelected() ? service.totalUnits() + "\nunités" : service.productCount() + "\nréférences");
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
        HBox row = row(flexible(name), column(reference, 80), column(stock, 56), column(threshold, 52), badge);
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
