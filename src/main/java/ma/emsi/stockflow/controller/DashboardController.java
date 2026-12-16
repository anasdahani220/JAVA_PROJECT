package ma.emsi.stockflow.controller;

import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.TilePane;
import ma.emsi.stockflow.model.DashboardData;
import ma.emsi.stockflow.service.DashboardService;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.text.NumberFormat;
import java.util.Locale;

public final class DashboardController {
    @FXML private TilePane metrics;
    @FXML private FlowPane chartRow, activityRow;
    @FXML private VBox movementCard, categoryCard, alertCard, recentCard;
    @FXML private Label productCount;
    @FXML private Label totalUnits;
    @FXML private Label stockValue;
    @FXML private Label alertCount;
    @FXML private BarChart<String, Number> movementsChart;
    @FXML private PieChart categoryChart;
    @FXML private VBox alertsList;
    @FXML private VBox recentList;

    @FXML private void initialize() {
        metrics.widthProperty().addListener((o,a,b) -> {
            double w = b.doubleValue();
            if (w > 0) {
                int columns = w >= 640 ? 4 : 2;
                metrics.setPrefTileWidth(Math.max(130, Math.floor((w - (columns - 1) * 10) / columns)));
            }
        });
        chartRow.widthProperty().addListener((o,a,b) -> resizePair(b.doubleValue(), movementCard, categoryCard, 0.61));
        activityRow.widthProperty().addListener((o,a,b) -> resizePair(b.doubleValue(), alertCard, recentCard, 0.5));
    }

    private void resizePair(double width, VBox left, VBox right, double ratio) {
        if (width <= 0) return;
        if (width < 620) {
            left.setPrefWidth(width);
            right.setPrefWidth(width);
        } else {
            double available = width - 12;
            left.setPrefWidth(Math.floor(available * ratio));
            right.setPrefWidth(Math.floor(available * (1 - ratio)));
        }
    }

    public void refresh(DashboardData data) {
        movementsChart.getData().clear();
        categoryChart.getData().clear();
        alertsList.getChildren().clear();
        recentList.getChildren().clear();
        LocalDate today = LocalDate.now();
        DashboardService service = new DashboardService(data);
        NumberFormat format = NumberFormat.getNumberInstance(Locale.FRANCE);
        format.setMaximumFractionDigits(2);
        productCount.setText(String.valueOf(service.productCount()));
        totalUnits.setText(String.valueOf(service.totalUnits()));
        stockValue.setText(format.format(service.stockValue()) + " DH");
        alertCount.setText(String.valueOf(service.lowStock().size()));

        XYChart.Series<String, Number> entries = new XYChart.Series<>();
        entries.setName("Entrées");
        XYChart.Series<String, Number> exits = new XYChart.Series<>();
        exits.setName("Sorties");
        DateTimeFormatter dayFormat = DateTimeFormatter.ofPattern("dd/MM");
        for (int offset = 6; offset >= 0; offset--) {
            LocalDate date = today.minusDays(offset);
            String day = date.format(dayFormat);
            entries.getData().add(new XYChart.Data<>(day, service.movementsOn(date, true)));
            exits.getData().add(new XYChart.Data<>(day, service.movementsOn(date, false)));
        }
        movementsChart.getData().add(entries);
        movementsChart.getData().add(exits);
        service.unitsByCategory().forEach((category, count) ->
                categoryChart.getData().add(new PieChart.Data(category, count)));
        service.lowStock().forEach(p -> addLine(alertsList,
                p.name() + " · " + p.quantity() + " / seuil " + p.threshold(),
                "alert-line"));
        service.recentMovements().forEach(m -> addLine(recentList,
                m.date().format(dayFormat) + "   " + m.product() + "   "
                        + (m.entry() ? "+" : "−") + m.quantity(), "activity-line"));
    }

    private void addLine(VBox container, String text, String style) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setMaxWidth(Double.MAX_VALUE);
        label.getStyleClass().add(style);
        container.getChildren().add(label);
    }
}
