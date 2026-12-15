package ma.emsi.stockflow.controller;

import javafx.fxml.FXML;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import ma.emsi.stockflow.model.DashboardData.Product;
import ma.emsi.stockflow.service.CatalogService;
import java.math.BigDecimal;
import java.util.function.Function;

public final class CatalogController {
    @FXML private VBox productPanel;
    @FXML private VBox categoryPanel;
    @FXML private TableView<Product> productTable;
    @FXML private TableView<String> categoryTable;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> categoryFilter;
    @FXML private ComboBox<String> categoryField;
    @FXML private TextField referenceField, nameField, quantityField, thresholdField, priceField, categoryName;
    @FXML private Label productMessage, categoryMessage, resultCount;
    private CatalogService service;
    private Product editing;
    private String editingCategory;

    @FXML private void initialize() {
        column("Référence", Product::reference, 100);
        column("Produit", Product::name, 160);
        column("Catégorie", Product::category, 115);
        column("Stock", p -> String.valueOf(p.quantity()), 65);
        column("Seuil", p -> String.valueOf(p.threshold()), 65);
        column("Prix (DH)", p -> p.unitPrice().toPlainString(), 90);
        TableColumn<String, String> name = new TableColumn<>("Catégorie");
        name.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue()));
        TableColumn<String, String> count = new TableColumn<>("Produits");
        count.setCellValueFactory(c -> new ReadOnlyStringWrapper(String.valueOf(
                service.products().stream().filter(p -> p.category().equals(c.getValue())).count())));
        categoryTable.getColumns().add(name);
        categoryTable.getColumns().add(count);
        searchField.textProperty().addListener((o,a,b) -> refreshProducts());
        categoryFilter.valueProperty().addListener((o,a,b) -> refreshProducts());
    }

    private void column(String title, Function<Product,String> value, double width) {
        TableColumn<Product,String> col = new TableColumn<>(title);
        col.setCellValueFactory(c -> new ReadOnlyStringWrapper(value.apply(c.getValue())));
        col.setPrefWidth(width);
        productTable.getColumns().add(col);
    }

    public void configure(CatalogService service) {
        this.service = service;
        refresh();
    }
    public void showCategories(boolean category) {
        categoryPanel.setVisible(category); categoryPanel.setManaged(category);
        productPanel.setVisible(!category); productPanel.setManaged(!category);
        if (editing != null && !service.products().contains(editing)) newProduct();
        refresh();
    }
    private void refresh() {
        if (service == null) return;
        String filter = categoryFilter.getValue(), selected = categoryField.getValue();
        categoryFilter.setItems(FXCollections.observableArrayList(service.categories()));
        categoryFilter.setValue(filter != null && service.categories().contains(filter) ? filter : null);
        categoryField.setItems(FXCollections.observableArrayList(service.categories()));
        categoryField.setValue(selected != null && service.categories().contains(selected) ? selected : null);
        categoryTable.setItems(FXCollections.observableArrayList(service.categories()));
        categoryTable.refresh();
        refreshProducts();
    }
    private void refreshProducts() {
        if (service == null) return;
        var results = service.search(searchField.getText(), categoryFilter.getValue());
        productTable.setItems(FXCollections.observableArrayList(results));
        resultCount.setText(results.size() + " produit(s)");
    }
    @FXML private void clearFilter() { searchField.clear(); categoryFilter.setValue(null); }
    @FXML private void newProduct() {
        editing = null; referenceField.clear(); nameField.clear(); categoryField.setValue(null);
        quantityField.setText("0"); thresholdField.setText("0"); priceField.clear(); productMessage.setText("");
        productTable.getSelectionModel().clearSelection();
    }
    @FXML private void editProduct() {
        Product p = productTable.getSelectionModel().getSelectedItem();
        if (p == null) { productMessage.setText("Sélectionnez un produit."); return; }
        editing = p; referenceField.setText(p.reference()); nameField.setText(p.name()); categoryField.setValue(p.category());
        quantityField.setText(String.valueOf(p.quantity())); thresholdField.setText(String.valueOf(p.threshold()));
        priceField.setText(p.unitPrice().toPlainString()); productMessage.setText("");
    }
    @FXML private void saveProduct() {
        try {
            if (categoryField.getValue() == null) throw new IllegalArgumentException("Sélectionnez une catégorie.");
            service.save(editing, new Product(referenceField.getText().strip(), nameField.getText().strip(),
                    categoryField.getValue(), Integer.parseInt(quantityField.getText().strip()),
                    Integer.parseInt(thresholdField.getText().strip()), new BigDecimal(priceField.getText().strip().replace(',', '.'))));
            newProduct(); refresh(); productMessage.setText("Produit enregistré.");
        } catch (NumberFormatException ex) { productMessage.setText("Vérifiez les quantités et le prix."); }
        catch (IllegalArgumentException ex) { productMessage.setText(ex.getMessage()); }
    }
    @FXML private void deleteProduct() {
        Product p = productTable.getSelectionModel().getSelectedItem();
        if (p == null) { productMessage.setText("Sélectionnez un produit."); return; }
        if (!confirm("Supprimer " + p.name() + " ?")) return;
        service.delete(p); newProduct(); refresh(); productMessage.setText("Produit supprimé.");
    }
    @FXML private void newCategory() {
        editingCategory = null; categoryName.clear(); categoryMessage.setText("");
        categoryTable.getSelectionModel().clearSelection();
    }
    @FXML private void editCategory() {
        editingCategory = categoryTable.getSelectionModel().getSelectedItem();
        if (editingCategory == null) { categoryMessage.setText("Sélectionnez une catégorie."); return; }
        categoryName.setText(editingCategory); categoryMessage.setText("");
    }
    @FXML private void saveCategory() {
        try { service.saveCategory(editingCategory, categoryName.getText()); newCategory(); newProduct(); refresh(); categoryMessage.setText("Catégorie enregistrée."); }
        catch (IllegalArgumentException ex) { categoryMessage.setText(ex.getMessage()); }
    }
    @FXML private void deleteCategory() {
        String selected = categoryTable.getSelectionModel().getSelectedItem();
        if (selected == null) { categoryMessage.setText("Sélectionnez une catégorie."); return; }
        if (!confirm("Supprimer " + selected + " ?")) return;
        try { service.deleteCategory(selected); newCategory(); newProduct(); refresh(); categoryMessage.setText("Catégorie supprimée."); }
        catch (IllegalArgumentException ex) { categoryMessage.setText(ex.getMessage()); }
    }
    private boolean confirm(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.CANCEL, ButtonType.OK);
        alert.setTitle("Confirmation"); alert.setHeaderText(null);
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }
}
