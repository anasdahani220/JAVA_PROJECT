package ma.emsi.stockflow.controller;

import javafx.fxml.FXML;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.scene.control.*;
import javafx.util.StringConverter;
import ma.emsi.stockflow.model.DashboardData.Product;
import ma.emsi.stockflow.model.DashboardData.Movement;
import ma.emsi.stockflow.service.CatalogService;
import ma.emsi.stockflow.exception.StockInsuffisantException;
import java.util.Comparator;
import java.util.Locale;
import java.util.function.Function;

public final class MovementController {
    @FXML private ComboBox<Product> movementProduct;
    @FXML private ComboBox<String> movementType, historyType;
    @FXML private TextField movementQuantity, historySearch;
    @FXML private Label availableStock, movementMessage, historyCount;
    @FXML private TableView<Movement> movementTable;
    private CatalogService catalog;

    @FXML private void initialize() {
        movementType.setItems(FXCollections.observableArrayList("Entrée", "Sortie"));
        movementType.setValue("Entrée");
        historyType.setItems(FXCollections.observableArrayList("Tous", "Entrée", "Sortie"));
        historyType.setValue("Tous");
        movementProduct.setConverter(new StringConverter<>() {
            @Override public String toString(Product p) { return p == null ? "" : p.reference() + " — " + p.name(); }
            @Override public Product fromString(String text) { return null; }
        });
        column("Date", m -> m.date().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")), 115);
        column("Produit", Movement::product, 230);
        column("Type", m -> m.entry() ? "Entrée" : "Sortie", 100);
        column("Quantité", m -> (m.entry() ? "+" : "−") + m.quantity(), 100);
        movementProduct.valueProperty().addListener((o,a,b) -> showStock());
        historyType.valueProperty().addListener((o,a,b) -> refreshHistory());
        historySearch.textProperty().addListener((o,a,b) -> refreshHistory());
    }

    private void column(String title, Function<Movement,String> value, double width) {
        TableColumn<Movement,String> col = new TableColumn<>(title);
        col.setCellValueFactory(c -> new ReadOnlyStringWrapper(value.apply(c.getValue())));
        col.setPrefWidth(width);
        if (title.equals("Quantité")) col.setCellFactory(column -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("incoming-cell", "outgoing-cell");
                setText(empty ? null : item);
                setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
                if (!empty && item != null) getStyleClass().add(item.startsWith("+") ? "incoming-cell" : "outgoing-cell");
            }
        });
        movementTable.getColumns().add(col);
    }

    public void configure(CatalogService catalog) { this.catalog = catalog; refresh(); }

    public void refresh() {
        if (catalog == null) return;
        Product selected = movementProduct.getValue();
        movementProduct.setItems(FXCollections.observableArrayList(catalog.products()));
        movementProduct.setValue(selected == null ? null : catalog.products().stream()
                .filter(p -> p.reference().equals(selected.reference())).findFirst().orElse(null));
        showStock();
        refreshHistory();
    }

    private void showStock() {
        Product p = movementProduct.getValue();
        availableStock.setText(p == null ? "Sélectionnez un produit." : "Stock disponible : " + p.quantity() + " unité(s)");
    }

    private void refreshHistory() {
        if (catalog == null) return;
        String type = historyType.getValue();
        String query = historySearch.getText().strip().toLowerCase(Locale.ROOT);
        var rows = catalog.movements().stream()
                .filter(m -> type == null || type.equals("Tous") || m.entry() == type.equals("Entrée"))
                .filter(m -> m.product().toLowerCase(Locale.ROOT).contains(query))
                .sorted(Comparator.comparing(Movement::date).reversed()).toList();
        movementTable.setItems(FXCollections.observableArrayList(rows));
        movementTable.refresh();
        historyCount.setText(rows.size() + " mouvement(s)");
    }

    @FXML private void registerMovement() {
        try {
            Product p = movementProduct.getValue();
            if (p == null) throw new IllegalArgumentException("Sélectionnez un produit.");
            if (movementType.getValue() == null) throw new IllegalArgumentException("Sélectionnez un type.");
            int quantity = Integer.parseInt(movementQuantity.getText().strip());
            Product updated = catalog.recordMovement(p.reference(), movementType.getValue().equals("Entrée"), quantity);
            refresh();
            movementProduct.setValue(updated);
            movementQuantity.clear();
            movementMessage.setText("Mouvement enregistré. Nouveau stock : " + updated.quantity());
        } catch (NumberFormatException ex) {
            movementMessage.setText("Saisissez une quantité entière valide.");
        } catch (IllegalArgumentException | StockInsuffisantException ex) {
            movementMessage.setText(ex.getMessage());
        }
    }

    @FXML private void resetHistory() { historySearch.clear(); historyType.setValue("Tous"); }
}
