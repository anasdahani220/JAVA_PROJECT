package ma.emsi.stockflow.controller;

import javafx.fxml.FXML;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.scene.control.*;
import javafx.util.StringConverter;
import ma.emsi.stockflow.model.Supplier;
import ma.emsi.stockflow.model.DashboardData.Product;
import ma.emsi.stockflow.service.CatalogService;
import java.util.function.Function;

public final class SupplierController {
    @FXML private TableView<Supplier> supplierTable;
    @FXML private TextField searchField, supplierName, contactField, phoneField, emailField, cityField;
    @FXML private ComboBox<Product> productChoice;
    @FXML private Label message, associationLabel;
    private CatalogService catalog;
    private Supplier editing;

    @FXML private void initialize() {
        column("Fournisseur", Supplier::name, 150);
        column("Contact", Supplier::contact, 100);
        column("Téléphone", Supplier::phone, 110);
        column("E-mail", Supplier::email, 165);
        column("Ville", Supplier::city, 90);
        column("Produits", s -> String.valueOf(catalog.suppliers().count(s)), 65);
        productChoice.setConverter(new StringConverter<>() {
            @Override public String toString(Product p) { return p == null ? "" : p.reference()+" — "+p.name(); }
            @Override public Product fromString(String value) { return null; }
        });
        searchField.textProperty().addListener((o,a,b) -> refreshTable());
        productChoice.valueProperty().addListener((o,a,b) -> refreshAssociation());
    }
    private void column(String title, Function<Supplier,String> value, double width) {
        TableColumn<Supplier,String> col = new TableColumn<>(title);
        col.setCellValueFactory(c -> new ReadOnlyStringWrapper(value.apply(c.getValue())));
        col.setPrefWidth(width);
        supplierTable.getColumns().add(col);
    }
    public void configure(CatalogService catalog) { this.catalog = catalog; refresh(); }
    public void refresh() {
        if (catalog == null) return;
        Product old = productChoice.getValue();
        productChoice.setItems(FXCollections.observableArrayList(catalog.products()));
        productChoice.setValue(old == null ? null : catalog.products().stream()
                .filter(p -> p.reference().equals(old.reference())).findFirst().orElse(null));
        refreshTable(); refreshAssociation();
    }
    private void refreshTable() {
        if (catalog == null) return;
        Supplier selected = supplierTable.getSelectionModel().getSelectedItem();
        supplierTable.setItems(FXCollections.observableArrayList(catalog.suppliers().search(searchField.getText())));
        if (selected != null) supplierTable.getSelectionModel().select(selected);
        supplierTable.refresh();
    }
    private void refreshAssociation() {
        if (catalog == null) return;
        Product p = productChoice.getValue();
        associationLabel.setText(p == null ? "Sélectionnez un produit." :
                "Fournisseur actuel : " + catalog.suppliers().supplierFor(p.reference()).map(Supplier::name).orElse("Aucun"));
    }
    @FXML private void newSupplier() {
        editing = null;
        supplierName.clear(); contactField.clear(); phoneField.clear(); emailField.clear(); cityField.clear();
        supplierTable.getSelectionModel().clearSelection(); message.setText("");
    }
    @FXML private void editSupplier() {
        Supplier s = supplierTable.getSelectionModel().getSelectedItem();
        if (s == null) { message.setText("Sélectionnez un fournisseur."); return; }
        editing = s; supplierName.setText(s.name()); contactField.setText(s.contact());
        phoneField.setText(s.phone()); emailField.setText(s.email()); cityField.setText(s.city());
        message.setText("");
    }
    @FXML private void saveSupplier() {
        try {
            catalog.suppliers().save(editing, supplierName.getText(), contactField.getText(), phoneField.getText(), emailField.getText(), cityField.getText());
            newSupplier(); refresh(); message.setText("Fournisseur enregistré.");
        } catch (IllegalArgumentException ex) { message.setText(ex.getMessage()); }
    }
    @FXML private void deleteSupplier() {
        Supplier s = supplierTable.getSelectionModel().getSelectedItem();
        if (s == null) { message.setText("Sélectionnez un fournisseur."); return; }
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer "+s.name()+" ?", ButtonType.CANCEL, ButtonType.OK);
        alert.setHeaderText(null);
        if (alert.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        try { catalog.suppliers().delete(s); newSupplier(); refresh(); message.setText("Fournisseur supprimé."); }
        catch (IllegalArgumentException ex) { message.setText(ex.getMessage()); }
    }
    @FXML private void assignProduct() {
        Product p = productChoice.getValue(); Supplier s = supplierTable.getSelectionModel().getSelectedItem();
        if (p == null || s == null) { message.setText("Sélectionnez un produit et un fournisseur."); return; }
        catalog.suppliers().assign(p.reference(), s); refresh(); message.setText("Produit associé.");
    }
    @FXML private void unassignProduct() {
        Product p = productChoice.getValue();
        if (p == null) { message.setText("Sélectionnez un produit."); return; }
        catalog.suppliers().unassign(p.reference()); refresh(); message.setText("Association retirée.");
    }
}
