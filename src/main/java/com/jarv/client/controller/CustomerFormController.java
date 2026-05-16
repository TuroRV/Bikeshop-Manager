package com.jarv.client.controller;

import com.jarv.client.AppShell;
import com.jarv.client.util.AlertManager;
import com.jarv.client.util.Validator;
import com.jarv.domain.Customer;
import com.jarv.protocol.Operation;
import com.jarv.protocol.Request;
import com.jarv.protocol.Response;
import javafx.beans.value.ChangeListener;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;


public class CustomerFormController {
    @FXML
    public Label formTitle;
    @FXML
    public TextField nameField;
    @FXML
    public TextField firstSurnameField;
    @FXML
    public TextField secondSurnameField;
    @FXML
    public TextField phoneField;
    @FXML
    public TextField emailField;
    @FXML
    public TextField addressField;
    @FXML
    public Label errorLabel;
    @FXML
    public Button saveButton;

    private Customer customerToEdit;
    private Runnable onSuccess;

    public void setCustomerToEdit(Customer customer) {
        this.customerToEdit = customer;
        formTitle.setText("Editar cliente");
        nameField.setText(customer.getName());
        firstSurnameField.setText(customer.getFirstSurname());
        secondSurnameField.setText(customer.getSecondSurname());
        phoneField.setText(customer.getPhoneNumber());
        emailField.setText(customer.getEmail());
        addressField.setText(customer.getAddress());

        saveButton.setDisable(true);

        String originalName = customer.getName();
        String originalFirstSurname = customer.getFirstSurname();
        String originalSecondSurname = customer.getSecondSurname();
        String originalPhone = customer.getPhoneNumber();
        String originalEmail = customer.getEmail();
        String originalAddress = customer.getAddress();

        ChangeListener<String> changeListener = (obs, oldVal, newVal) -> {
            boolean changed = !nameField.getText().equals(originalName)
                    || !firstSurnameField.getText().equals(originalFirstSurname)
                    || !secondSurnameField.getText().equals(originalSecondSurname)
                    || !phoneField.getText().equals(originalPhone)
                    || !emailField.getText().equals(originalEmail)
                    || !addressField.getText().equals(originalAddress);
            saveButton.setDisable(!changed);

        };

        nameField.textProperty().addListener(changeListener);
        firstSurnameField.textProperty().addListener(changeListener);
        secondSurnameField.textProperty().addListener(changeListener);
        phoneField.textProperty().addListener(changeListener);
        emailField.textProperty().addListener(changeListener);
        addressField.textProperty().addListener(changeListener);


    }

    public void setOnSuccess(Runnable onSuccess) {
        this.onSuccess = onSuccess;
    }

    @FXML
    public void handleCancel(ActionEvent actionEvent) {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) nameField.getScene().getWindow();
        stage.close();
    }

    @FXML
    public void handleSave(ActionEvent actionEvent) {
        if (!validateFields()) {
            return;
        }

        Operation operation;
        Customer customer;

        if (customerToEdit != null) {
            customer = customerToEdit;
            operation = Operation.UPDATE_CUSTOMER;
        } else {
            customer = new Customer();
            operation = Operation.INSERT_CUSTOMER;
        }

        customer.setName(nameField.getText().trim());
        customer.setFirstSurname(firstSurnameField.getText().trim());
        customer.setSecondSurname(secondSurnameField.getText().trim());
        customer.setPhoneNumber(phoneField.getText().trim());
        customer.setEmail(emailField.getText().trim());
        customer.setAddress(addressField.getText().trim());

        Request request = new Request(operation, customer);
        Response response = AppShell.getInstance().getServerConnection().sendRequest(request);

        if (response != null && response.isSuccess()) {
            if (onSuccess != null) {
                onSuccess.run();
            }
            String message = customerToEdit != null ? "Cliente actualizado correctamente." : "Cliente creado correctamente.";
            AlertManager.showInfo("Éxito", "Operación completada", message);
            closeWindow();
        } else {
            errorLabel.setText(response != null ? response.getErrorMessage() : "Error al guardar el cliente.");
        }
    }


    public boolean validateFields() {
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
        if (!Validator.isEmpty(secondSurnameField.getText()) && !Validator.isValidName(secondSurnameField.getText())) {
            errorLabel.setText("El segundo apellido solo puede contener letras.");
            return false;
        }
        if (Validator.isEmpty(phoneField.getText())) {
            errorLabel.setText("El teléfono es obligatorio.");
            return false;
        }
        if (!Validator.isValidPhone(phoneField.getText())) {
            errorLabel.setText("El teléfono solo puede contener números (9-15 dígitos).");
            return false;
        }
        if (Validator.isEmpty(emailField.getText())) {
            errorLabel.setText("El email es obligatorio.");
            return false;
        }
        if (!Validator.isValidEmail(emailField.getText())) {
            errorLabel.setText("El formato del email no es válido.");
            return false;
        }
        return true;
    }
}
