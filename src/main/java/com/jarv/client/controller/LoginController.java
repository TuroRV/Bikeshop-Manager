package com.jarv.client.controller;

import com.jarv.client.AppShell;
import com.jarv.client.View;
import com.jarv.domain.User;
import com.jarv.protocol.Operation;
import com.jarv.protocol.Request;
import com.jarv.protocol.Response;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

public class LoginController implements Initializable {

    @FXML
    public TextField usernameField;
    @FXML
    public PasswordField passwordField;
    @FXML
    public Label errorLabel;

    public void handleLogin(ActionEvent actionEvent) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Por favor, rellene todos los campos");
            return;
        }

        String[] credentials = {username, password};
        Request request = new Request(Operation.LOGIN_USER, credentials);
        Response response = AppShell.getInstance().getServerConnection().sendRequest(request);

        if (response != null && response.isSuccess()) {
            AppShell.getInstance().setLoggedUser((User) response.getData());
            AppShell.getInstance().loadView(View.MAIN);
        } else {
            errorLabel.setText("Usuario o contraseña incorrectos");
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        Stage stage = AppShell.getInstance().getStage();
        stage.setMaximized(false);
        stage.setWidth(380);
        stage.setHeight(500);
        stage.centerOnScreen();

        passwordField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                handleLogin(null);
            }
        });
    }
}
