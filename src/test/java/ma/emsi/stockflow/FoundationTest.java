package ma.emsi.stockflow;

import org.junit.jupiter.api.Test;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.Label;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;

class FoundationTest {
    @Test
    void resourcesExist() {
        assertNotNull(StockFlowApp.class.getResource("/fxml/home.fxml"));
        assertNotNull(StockFlowApp.class.getResource("/css/app.css"));
    }

    @Test
    void navigationAndThemeWork() throws Exception {
        try { Platform.startup(() -> {}); }
        catch (IllegalStateException alreadyStarted) { }
        FutureTask<Void> task = new FutureTask<>(() -> {
            Parent root = FXMLLoader.load(StockFlowApp.class.getResource("/fxml/home.fxml"));
            Scene scene = new Scene(root);
            scene.getStylesheets().add(StockFlowApp.class.getResource("/css/app.css").toExternalForm());
            root.applyCss();
            Label title = (Label) root.lookup("#pageTitle");
            ToggleButton products = (ToggleButton) root.lookup("#productsButton");
            ToggleButton dashboard = (ToggleButton) root.lookup("#dashboardButton");
            ToggleButton theme = (ToggleButton) root.lookup("#themeButton");
            assertNotNull(dashboard.getGraphic());
            assertEquals("Tableau de bord", title.getText());
            assertEquals("7", ((Label) root.lookup("#productCount")).getText());
            assertEquals("253", ((Label) root.lookup("#totalUnits")).getText());
            ToggleButton measure = (ToggleButton) root.lookup("#measure");
            assertEquals("7\nréférences", measure.getText());
            measure.fire();
            assertEquals("253\nunités", measure.getText());
            measure.fire();
            assertEquals(4, root.lookupAll(".metric-card").size());
            assertEquals(8, dashboard.getToggleGroup().getToggles().size());
            products.fire();
            assertEquals("Produits", title.getText());
            products.fire();
            assertTrue(products.isSelected());
            dashboard.fire();
            assertEquals("Tableau de bord", title.getText());
            theme.fire();
            assertTrue(root.getStyleClass().contains("dark"));
            assertEquals("Mode clair", theme.getText());
            root.applyCss();
            theme.fire();
            assertFalse(root.getStyleClass().contains("dark"));
            assertEquals("Mode sombre", theme.getText());
            return null;
        });
        Platform.runLater(task);
        task.get(15, TimeUnit.SECONDS);
    }
}
