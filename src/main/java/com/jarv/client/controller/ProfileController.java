package com.jarv.client.controller;

import com.jarv.client.AppShell;
import com.jarv.client.util.AlertManager;
import com.jarv.client.util.Validator;
import com.jarv.domain.User;
import com.jarv.protocol.Operation;
import com.jarv.protocol.Request;
import com.jarv.protocol.Response;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

public class ProfileController implements Initializable {

    @FXML
    public Label nameLabel;
    @FXML
    public Label surnameLabel;
    @FXML
    public Label usernameLabel;
    @FXML
    public Label roleLabel;
    @FXML
    public PasswordField currentPasswordField;
    @FXML
    public PasswordField newPasswordField;
    @FXML
    public PasswordField confirmPasswordField;
    @FXML
    public Label errorLabel;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        User user = AppShell.getInstance().getLoggedUser();
        nameLabel.setText(user.getName());
        surnameLabel.setText(user.getFirstSurname() + " " +
                (user.getSecondSurname() != null ? user.getSecondSurname() : ""));
        usernameLabel.setText(user.getUsername());
        roleLabel.setText(user.getRole().toString());
    }

    @FXML
    public void handleChangePassword(ActionEvent actionEvent) {
        String currentPassword = currentPasswordField.getText();
        String newPassword = newPasswordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (Validator.isEmpty(currentPassword)) {
            errorLabel.setText("Introduce tu contraseña actual.");
            return;
        }
        if (Validator.isEmpty(newPassword)) {
            errorLabel.setText("Introduce la nueva contraseña.");
            return;
        }
        if (newPassword.length() < 6) {
            errorLabel.setText("La contraseña debe tener al menos 6 caracteres.");
            return;
        }
        if (!newPassword.equals(confirmPassword)) {
            errorLabel.setText("Las contraseñas no coinciden.");
            return;
        }

        Object[] data = {AppShell.getInstance().getLoggedUser(), currentPassword, newPassword};
        Request request = new Request(Operation.CHANGE_PASSWORD, data);
        Response response = AppShell.getInstance().getServerConnection().sendRequest(request);

        if (response != null && response.isSuccess()) {
            AlertManager.showInfo("Éxito", "Contraseña cambiada", "Tu contraseña se ha actualizado correctamente.");
            closeWindow();
        } else {
            errorLabel.setText(response != null ? response.getErrorMessage() : "Error al cambiar la contraseña.");
        }
    }

    @FXML
    public void handleClose(ActionEvent actionEvent) {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) nameLabel.getScene().getWindow();
        stage.close();
    }
}