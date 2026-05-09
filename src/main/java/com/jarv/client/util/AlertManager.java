package com.jarv.client.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;

public class AlertManager {

    private static void applyStyle(Alert alert) {
        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.getStylesheets().add(AlertManager.class.getResource("/styles/global.css").toExternalForm());
        dialogPane.getStyleClass().add("card");
        dialogPane.setMinWidth(640);
        dialogPane.setMinHeight(200);
        alert.setResizable(true);
    }

    public static boolean showConfirmation(String title, String header, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(message);
        applyStyle(alert);
        alert.showAndWait();
        return alert.getResult() == ButtonType.OK;
    }

    public static void showError(String title, String header, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(message);
        applyStyle(alert);
        alert.showAndWait();
    }

    public static void showInfo(String title, String header, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(message);
        applyStyle(alert);
        alert.showAndWait();
    }
}
