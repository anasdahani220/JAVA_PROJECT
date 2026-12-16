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
        sessionLabel.setText(name + " · Démo");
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
    @FXML private Label sectionLabel;
    @FXML private Label pageTitle;
    @FXML private Label pageDescription;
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
        sectionLabel.setText(page.equals("Tableau de bord") ? "Inventaire" : page);
        String description = switch (page) {
            case "Tableau de bord" -> "Vue globale de votre inventaire";
            case "Produits" -> "Consulter et gérer le catalogue";
            case "Catégories" -> "Organiser les familles de produits";
            case "Fournisseurs" -> "Gérer les partenaires et leurs coordonnées";
            case "Mouvements" -> "Suivre les entrées et sorties de stock";
            case "Alertes" -> "Identifier les stocks à réapprovisionner";
            case "Rapports" -> "Consulter et exporter les données";
            default -> "Gérer les comptes et les accès";
        };
        pageDescription.setText(description);
        contentTitle.setText(page.equals("Tableau de bord") ? "Bienvenue dans StockFlow" : page);
        contentDescription.setText(page.equals("Tableau de bord")
                ? "Sélectionnez un module dans le menu pour découvrir votre espace de travail."
                : "Ce module sera disponible lors d’une prochaine étape.");
    }

    @FXML private void openProducts() { selectPage("Produits"); }
    @FXML private void openMovements() { selectPage("Mouvements"); }
    @FXML private void openAlerts() { selectPage("Alertes"); }
    private void selectPage(String page) {
        navigation.getToggles().stream().filter(t -> ((ToggleButton)t).getText().equals(page))
                .findFirst().ifPresent(navigation::selectToggle);
    }

    @FXML
    private void changeTheme() {
        boolean dark = themeButton.isSelected();
        root.getStyleClass().remove("dark");
        if (dark) root.getStyleClass().add("dark");
        themeButton.setText(dark ? "Mode clair" : "Mode sombre");
    }
}
