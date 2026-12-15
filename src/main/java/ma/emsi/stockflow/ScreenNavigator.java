package ma.emsi.stockflow;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ma.emsi.stockflow.controller.HomeController;
import ma.emsi.stockflow.controller.LoginController;
import java.io.IOException;
import java.util.Objects;

public final class ScreenNavigator {
    private final Stage stage;

    public ScreenNavigator(Stage stage) {
        this.stage = Objects.requireNonNull(stage);
    }

    public void showLogin() throws IOException {
        FXMLLoader loader = loader("login");
        Parent root = loader.load();
        LoginController controller = loader.getController();
        controller.setOnLogin(this::showHome);
        display(root);
    }

    private void showHome(String name) throws IOException {
        FXMLLoader loader = loader("home");
        Parent root = loader.load();
        HomeController controller = loader.getController();
        controller.configureSession(name, this::showLogin);
        display(root);
    }

    private FXMLLoader loader(String view) {
        return new FXMLLoader(Objects.requireNonNull(
                getClass().getResource("/fxml/" + view + ".fxml")));
    }

    private void display(Parent root) {
        if (stage.getScene() == null) {
            Scene scene = new Scene(root, 1100, 720);
            scene.getStylesheets().add(Objects.requireNonNull(
                    getClass().getResource("/css/app.css")).toExternalForm());
            stage.setScene(scene);
        } else {
            stage.getScene().setRoot(root);
        }
    }
}
