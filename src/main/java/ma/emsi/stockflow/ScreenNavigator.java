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
    private boolean dark = true;

    public ScreenNavigator(Stage stage) {
        this.stage = Objects.requireNonNull(stage);
    }

    public void showLogin() throws IOException {
        FXMLLoader loader = loader("login");
        Parent root = loader.load();
        LoginController controller = loader.getController();
        javafx.scene.control.ToggleButton theme = (javafx.scene.control.ToggleButton) loader.getNamespace().get("themeButton");
        theme.setSelected(dark);
        if (dark) root.getStyleClass().add("dark");
        theme.selectedProperty().addListener((obs, old, selected) -> {
            dark = selected;
            if (selected) root.getStyleClass().add("dark");
            else root.getStyleClass().remove("dark");
        });
        controller.setOnLogin(this::showHome);
        display(root);
    }

    private void showHome(String name) throws IOException {
        FXMLLoader loader = loader("home");
        Parent root = loader.load();
        HomeController controller = loader.getController();
        controller.setDark(dark);
        controller.configureSession(name, () -> {
            dark = root.getStyleClass().contains("dark");
            showLogin();
        });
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
