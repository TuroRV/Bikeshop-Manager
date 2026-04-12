package com.jarv.client.controller;

import com.jarv.client.AppShell;
import com.jarv.client.ServerConnection;
import com.jarv.client.View;
import com.jarv.domain.User;
import com.jarv.protocol.Operation;
import com.jarv.protocol.Request;
import com.jarv.protocol.Response;
import javafx.event.ActionEvent;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {


    public TextField usernameField;
    public PasswordField passwordField;
    public Label errorLabel;

    public void handleLogin(ActionEvent actionEvent) {
        String username = usernameField.getText();
        String password = passwordField.getText();
        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Por favor, rellene todos los campos");
            return;
        }

        String[] credentials = {username, password};
        Request request = new Request(Operation.LOGIN_USER, credentials);
        Response response = AppShell.getInstance().getServerConnection().sendRequest(request);

        if (response != null && response.isSuccess()){
            AppShell.getInstance().setLoggedUser((User) response.getData());
            AppShell.getInstance().loadView(View.MAIN);
        } else  {
            errorLabel.setText("Usuario o contraseña incorrectos");
        }
    }
}
