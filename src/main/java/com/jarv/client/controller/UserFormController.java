package com.jarv.client.controller;

import com.jarv.client.AppShell;
import com.jarv.client.util.AlertManager;
import com.jarv.client.util.Validator;
import com.jarv.domain.Role;
import com.jarv.domain.User;
import com.jarv.protocol.Operation;
import com.jarv.protocol.Request;
import com.jarv.protocol.Response;
import com.jarv.util.PasswordUtils;
import javafx.beans.value.ChangeListener;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

public class UserFormController implements Initializable {

    @FXML
    public Label formTitle;
    @FXML
    public TextField nameField;
    @FXML
    public TextField firstSurnameField;
    @FXML
    public TextField secondSurnameField;
    @FXML
    public TextField usernameField;
    @FXML
    public PasswordField passwordField;
    @FXML
    public ComboBox<Role> roleCombo;
    @FXML
    public Label errorLabel;
    @FXML
    public Button saveButton;

    private User userToEdit;
    private Runnable onSuccess;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        roleCombo.getItems().addAll(Role.values());
        roleCombo.getSelectionModel().selectFirst();
    }

    public void setUserToEdit(User user) {
        this.userToEdit = user;
        formTitle.setText("Editar Usuario");
        nameField.setText(user.getName());
        firstSurnameField.setText(user.getFirstSurname());
        secondSurnameField.setText(user.getSecondSurname());
        usernameField.setText(user.getUsername());
        roleCombo.getSelectionModel().select(user.getRole());
        passwordField.setPromptText("Dejar vacío para no cambiar");

        saveButton.setDisable(true);

        String originalName = user.getName();
        String originalFirstSurname = user.getFirstSurname();
        String originalSecondSurname = user.getSecondSurname();
        String originalUsername = user.getUsername();
        Role originalRole = user.getRole();

        ChangeListener<Object> changeListener = (obs, oldVal, newVal) -> {
            boolean changed = !nameField.getText().equals(originalName)
                    || !firstSurnameField.getText().equals(originalFirstSurname)
                    || !secondSurnameField.getText().equals(originalSecondSurname)
                    || !usernameField.getText().equals(originalUsername)
                    || !roleCombo.getSelectionModel().getSelectedItem().equals(originalRole)
                    || !passwordField.getText().isEmpty();
            saveButton.setDisable(!changed);
        };

        nameField.textProperty().addListener(changeListener);
        firstSurnameField.textProperty().addListener(changeListener);
        secondSurnameField.textProperty().addListener(changeListener);
        usernameField.textProperty().addListener(changeListener);
        passwordField.textProperty().addListener(changeListener);
        roleCombo.getSelectionModel().selectedItemProperty().addListener(changeListener);
    }

    public void setOnSuccess(Runnable onSuccess) {
        this.onSuccess = onSuccess;
    }

    @FXML
    public void handleSave(ActionEvent actionEvent) {
        if (!validateFields()) return;

        Operation operation;
        User user;

        if (userToEdit != null) {
            user = userToEdit;
            operation = Operation.UPDATE_USER;
        } else {
            user = new User();
            operation = Operation.INSERT_USER;
        }

        user.setName(nameField.getText().trim());
        user.setFirstSurname(firstSurnameField.getText().trim());
        user.setSecondSurname(secondSurnameField.getText().trim());
        user.setUsername(usernameField.getText().trim());
        user.setRole(roleCombo.getSelectionModel().getSelectedItem());

        if (!passwordField.getText().isEmpty()) {
            user.setHashedPassword(PasswordUtils.hashPassword(passwordField.getText()));
        }

        Request request = new Request(operation, user);
        Response response = AppShell.getInstance().getServerConnection().sendRequest(request);

        if (response != null && response.isSuccess()) {
            if (onSuccess != null) onSuccess.run();
            String message = userToEdit != null ? "Usuario actualizado correctamente." : "Usuario creado correctamente.";
            AlertManager.showInfo("Éxito", "Operación completada", message);
            closeWindow();
        } else {
            errorLabel.setText("Error al guardar el usuario.");
        }
    }

    @FXML
    public void handleCancel(ActionEvent actionEvent) {
        closeWindow();
    }

    private boolean validateFields() {
        errorLabel.setText("");

        if (Validator.isEmpty(nameField.getText())) {
            errorLabel.setText("El nombre es obligatorio.");
            return false;
        }
        if (!Validator.isValidName(nameField.getText())) {
            errorLabel.setText("El nombre solo puede contener letras.");
            return false;
        }
        if (Validator.isEmpty(firstSurnameField.getText())) {
            errorLabel.setText("El primer apellido es obligatorio.");
            return false;
        }
        if (!Validator.isValidName(firstSurnameField.getText())) {
            errorLabel.setText("El primer apellido solo puede contener letras.");
            return false;
        }
        if (Validator.isEmpty(usernameField.getText())) {
            errorLabel.setText("El nombre de usuario es obligatorio.");
            return false;
        }
        if (userToEdit == null && Validator.isEmpty(passwordField.getText())) {
            errorLabel.setText("La contraseña es obligatoria al crear un usuario.");
            return false;
        }
        if (!passwordField.getText().isEmpty() && passwordField.getText().length() < 6) {
            errorLabel.setText("La contraseña debe tener al menos 6 caracteres.");
            return false;
        }
        if (roleCombo.getSelectionModel().getSelectedItem() == null) {
            errorLabel.setText("Selecciona un rol.");
            return false;
        }
        return true;
    }

    private void closeWindow() {
        Stage stage = (Stage) nameField.getScene().getWindow();
        stage.close();
    }
}