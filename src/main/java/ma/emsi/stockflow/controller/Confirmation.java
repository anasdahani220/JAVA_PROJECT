package ma.emsi.stockflow.controller;

import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;

final class Confirmation {
    private Confirmation() {}

    static boolean delete(Node owner, String message) {
        var scene = owner.getScene();
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.CANCEL, ButtonType.OK);
        alert.initOwner(scene.getWindow());
        alert.setTitle("Confirmation");
        alert.setHeaderText(null);
        var pane = alert.getDialogPane();
        pane.getStylesheets().addAll(scene.getStylesheets());
        pane.getStyleClass().add("app-root");
        if (scene.getRoot().getStyleClass().contains("dark")) pane.getStyleClass().add("dark");
        Button cancel = (Button) pane.lookupButton(ButtonType.CANCEL);
        cancel.setText("Annuler");
        cancel.getStyleClass().add("secondary-button");
        Button confirm = (Button) pane.lookupButton(ButtonType.OK);
        confirm.setText("Supprimer");
        confirm.getStyleClass().add("primary-button");
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }
}
