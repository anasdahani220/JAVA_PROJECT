package ma.emsi.stockflow.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import java.io.IOException;

public final class LoginController {
    @FunctionalInterface
    public interface LoginAction {
        void open(String name) throws IOException;
    }

    @FXML private TextField nameField;
    @FXML private Label errorLabel;
    private LoginAction onLogin;

    public void setOnLogin(LoginAction action) {
        this.onLogin = action;
    }

    @FXML
    private void openDemo() {
        String name = nameField.getText().strip();
        if (name.isEmpty() || name.length() > 60) {
            errorLabel.setText("Saisissez un nom de 1 à 60 caractères.");
            nameField.requestFocus();
            return;
        }
        if (onLogin == null) {
            errorLabel.setText("L’espace de travail est indisponible.");
            return;
        }
        try {
            onLogin.open(name);
        } catch (IOException ex) {
            errorLabel.setText("Impossible d’ouvrir l’espace de travail.");
        }
    }
}
