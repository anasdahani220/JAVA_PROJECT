package ma.emsi.stockflow.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public final class HomeController {
    @FXML private Label statusLabel;

    @FXML
    private void checkInterface() {
        statusLabel.setText("Interface opérationnelle — base de données non connectée.");
    }
}
