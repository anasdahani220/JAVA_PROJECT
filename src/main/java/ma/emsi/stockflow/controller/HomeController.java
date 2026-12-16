package ma.emsi.stockflow.controller;

import javafx.fxml.FXML;
import ma.emsi.stockflow.service.CatalogService;
import java.io.IOException;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

public final class HomeController {
    @FunctionalInterface
    public interface LogoutAction { void run() throws IOException; }

    @FXML private Label sessionLabel;
    @FXML private Label sessionError;
    private LogoutAction onLogout;

    public void configureSession(String name, LogoutAction action) {
        sessionLabel.setTooltip(new javafx.scene.control.Tooltip(name + " · Démo"));
        this.onLogout = action;
    }

    @FXML
    private void logout() {
        if (onLogout == null) return;
        try { onLogout.run(); }
        catch (IOException ex) { sessionError.setText("Déconnexion indisponible."); }
    }

    @FXML private BorderPane root;
    @FXML private ScrollPane workspaceScroll;
    @FXML private ToggleGroup navigation;
    @FXML private ToggleButton dashboardButton;
    @FXML private ToggleButton themeButton;
    @FXML private Label dateLabel;
    @FXML private Label pageTitle;

    private final CatalogService catalog = CatalogService.demo();
    @FXML private DashboardController dashboardViewController;
    @FXML private CatalogController catalogViewController;
    @FXML private VBox reportsView;
    @FXML private ReportsController reportsViewController;
    @FXML private VBox movementsView;
    @FXML private MovementController movementsViewController;
    @FXML private VBox suppliersView;
    @FXML private SupplierController suppliersViewController;
    @FXML private VBox catalogView;
    @FXML private VBox dashboardView;
    @FXML private VBox placeholderView;
    @FXML private Label contentTitle;
    @FXML private Label contentDescription;

    @FXML
    private void initialize() {
        root.widthProperty().addListener((obs, old, width) ->
                root.pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("wide"), width.doubleValue() >= 1300));
        root.heightProperty().addListener((obs, old, height) -> {
            dashboardViewController.resize(height.doubleValue());
            root.pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("short"), height.doubleValue() < 780);
        });
        dateLabel.visibleProperty().bind(root.widthProperty().greaterThan(870));
        dateLabel.managedProperty().bind(dateLabel.visibleProperty());
        sessionError.managedProperty().bind(sessionError.textProperty().isNotEmpty());
        themeButton.setTooltip(new javafx.scene.control.Tooltip());
        themeButton.getTooltip().textProperty().bind(themeButton.textProperty());
        dashboardViewController.setNavigation(page -> navigation.getToggles().stream()
                .filter(toggle -> toggle instanceof ToggleButton button && page.equals(button.getText()))
                .findFirst().ifPresent(navigation::selectToggle));
        catalogViewController.configure(catalog);
        suppliersViewController.configure(catalog);
        movementsViewController.configure(catalog);
        reportsViewController.configure(catalog);
        navigation.selectedToggleProperty().addListener((observable, previous, selected) -> {
            if (selected == null) {
                if (previous != null) navigation.selectToggle(previous);
                return;
            }
            showPage(((ToggleButton) selected).getText());
        });
        themeButton.setAccessibleText("Changer de thème");
        navigation.selectToggle(dashboardButton);
        showPage(dashboardButton.getText());
    }

    private void showPage(String page) {
        boolean dashboard = page.equals("Tableau de bord");
        dashboardView.setVisible(dashboard);
        dashboardView.setManaged(dashboard);
        boolean catalogPage = page.equals("Produits") || page.equals("Catégories");
        catalogView.setVisible(catalogPage);
        catalogView.setManaged(catalogPage);
        boolean suppliersPage = page.equals("Fournisseurs");
        suppliersView.setVisible(suppliersPage);
        suppliersView.setManaged(suppliersPage);
        if (suppliersPage) suppliersViewController.refresh();
        boolean movementsPage = page.equals("Mouvements");
        movementsView.setVisible(movementsPage);
        movementsView.setManaged(movementsPage);
        if (movementsPage) movementsViewController.refresh();
        boolean reportsPage = page.equals("Alertes") || page.equals("Rapports");
        reportsView.setVisible(reportsPage);
        reportsView.setManaged(reportsPage);
        if (reportsPage) reportsViewController.showAlerts(page.equals("Alertes"));
        placeholderView.setVisible(!dashboard && !catalogPage && !suppliersPage && !movementsPage && !reportsPage);
        placeholderView.setManaged(!dashboard && !catalogPage && !suppliersPage && !movementsPage && !reportsPage);
        if (dashboard) dashboardViewController.refresh(catalog.snapshot());
        if (catalogPage) catalogViewController.showCategories(page.equals("Catégories"));
        workspaceScroll.setVvalue(0);
        pageTitle.setText(page);
        dateLabel.setText(java.time.LocalDate.now().format(
                java.time.format.DateTimeFormatter.ofPattern("d MMMM yyyy", java.util.Locale.FRANCE)));
        contentTitle.setText(page);
        contentDescription.setText("Ce module sera disponible lors d’une prochaine étape.");
    }

    public void setDark(boolean dark) {
        themeButton.setSelected(dark);
        changeTheme();
    }

    @FXML
    private void changeTheme() {
        boolean dark = themeButton.isSelected();
        root.getStyleClass().remove("dark");
        if (dark) root.getStyleClass().add("dark");
        themeButton.setText(dark ? "Mode clair" : "Mode sombre");
    }
}
