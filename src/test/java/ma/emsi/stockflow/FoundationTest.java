package ma.emsi.stockflow;

import org.junit.jupiter.api.Test;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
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
    void welcomeScreenLoadsAndResponds() throws Exception {
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException alreadyStarted) {
            // Toolkit already initialized.
        }
        FutureTask<Void> task = new FutureTask<>(() -> {
            Parent root = FXMLLoader.load(StockFlowApp.class.getResource("/fxml/home.fxml"));
            Scene scene = new Scene(root);
            scene.getStylesheets().add(StockFlowApp.class.getResource("/css/app.css").toExternalForm());
            root.applyCss();
            Button button = (Button) root.lookup(".primary-button");
            Label status = (Label) root.lookup("#statusLabel");
            assertNotNull(button);
            assertNotNull(status);
            button.fire();
            assertTrue(status.getText().startsWith("Interface opérationnelle"));
            return null;
        });
        Platform.runLater(task);
        task.get(15, TimeUnit.SECONDS);
    }
}
