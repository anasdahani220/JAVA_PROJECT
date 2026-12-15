package ma.emsi.stockflow;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import ma.emsi.stockflow.controller.LoginController;
import org.junit.jupiter.api.Test;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;

class LoginTest {
    @Test
    void demoLoginValidatesName() throws Exception {
        try { Platform.startup(() -> {}); }
        catch (IllegalStateException alreadyStarted) { }
        FutureTask<Void> task = new FutureTask<>(() -> {
            FXMLLoader loader = new FXMLLoader(StockFlowApp.class.getResource("/fxml/login.fxml"));
            Parent root = loader.load();
            LoginController controller = loader.getController();
            AtomicReference<String> session = new AtomicReference<>();
            controller.setOnLogin(session::set);
            Button login = (Button) root.lookup("#loginButton");
            TextField name = (TextField) root.lookup("#nameField");
            Label error = (Label) root.lookup("#errorLabel");
            login.fire();
            assertNull(session.get());
            assertFalse(error.getText().isBlank());
            name.setText("  Anas  ");
            login.fire();
            assertEquals("Anas", session.get());
            return null;
        });
        Platform.runLater(task);
        task.get(15, TimeUnit.SECONDS);
    }
}
