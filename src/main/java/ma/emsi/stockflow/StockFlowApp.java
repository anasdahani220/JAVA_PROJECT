package ma.emsi.stockflow;

import javafx.application.Application;
import javafx.stage.Stage;

public final class StockFlowApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        stage.setTitle("StockFlow — Gestion de stock");
        stage.setMinWidth(760);
        stage.setMinHeight(520);
        new ScreenNavigator(stage).showLogin();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
