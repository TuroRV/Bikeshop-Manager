package com.jarv.client.controller;

import com.jarv.client.AppShell;
import com.jarv.client.util.AlertManager;
import com.jarv.client.util.Validator;
import com.jarv.domain.Bicycle;
import com.jarv.domain.Customer;
import com.jarv.protocol.Operation;
import com.jarv.protocol.Request;
import com.jarv.protocol.Response;
import javafx.beans.value.ChangeListener;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class BicycleFormController {

    @FXML public Label formTitle;
    @FXML public TextField brandField;
    @FXML public TextField modelField;
    @FXML public TextField serialNumberField;
    @FXML public TextArea descriptionField;
    @FXML public Label errorLabel;
    @FXML public Button saveButton;

    private Bicycle bicycleToEdit;
    private Customer customer;
    private Runnable onSuccess;

    public void setCustomer(Customer customer) {
        this.customer = customer;
        formTitle.setText("Nueva Bicicleta");
    }

    public void setBicycleToEdit(Bicycle bicycle) {
        this.bicycleToEdit = bicycle;
        this.customer = bicycle.getCustomer();
        formTitle.setText("Editar Bicicleta");
        brandField.setText(bicycle.getBrand());
        modelField.setText(bicycle.getModel());
        serialNumberField.setText(bicycle.getSerialNumber());
        descriptionField.setText(bicycle.getDescription());

        saveButton.setDisable(true);

        String originalBrand = bicycle.getBrand();
        String originalModel = bicycle.getModel();
        String originalSerial = bicycle.getSerialNumber();
        String originalDesc = bicycle.getDescription();

        ChangeListener<String> changeListener = (obs, oldVal, newVal) -> {
            boolean changed = !brandField.getText().equals(originalBrand)
                    || !modelField.getText().equals(originalModel)
                    || !serialNumberField.getText().equals(originalSerial)
                    || !descriptionField.getText().equals(originalDesc);
            saveButton.setDisable(!changed);
        };

        brandField.textProperty().addListener(changeListener);
        modelField.textProperty().addListener(changeListener);
        serialNumberField.textProperty().addListener(changeListener);
        descriptionField.textProperty().addListener(changeListener);
    }

    public void setViewOnly(Bicycle bicycle) {
        formTitle.setText("Detalle Bicicleta");
        brandField.setText(bicycle.getBrand());
        modelField.setText(bicycle.getModel());
        serialNumberField.setText(bicycle.getSerialNumber());
        descriptionField.setText(bicycle.getDescription());
        brandField.setEditable(false);
        modelField.setEditable(false);
        serialNumberField.setEditable(false);
        descriptionField.setEditable(false);
        saveButton.setVisible(false);
        saveButton.setManaged(false);
    }

    public void setOnSuccess(Runnable onSuccess) {
        this.onSuccess = onSuccess;
    }

    @FXML
    public void handleSave(ActionEvent actionEvent) {
        if (!validateFields()) return;

        Bicycle bicycle;
        Operation operation;

        if (bicycleToEdit != null) {
            bicycle = bicycleToEdit;
            operation = Operation.UPDATE_BICYCLE;
        } else {
            bicycle = new Bicycle();
            bicycle.setCustomer(customer);
            operation = Operation.INSERT_BICYCLE;
        }

        bicycle.setBrand(brandField.getText().trim());
        bicycle.setModel(modelField.getText().trim());
        bicycle.setSerialNumber(serialNumberField.getText().trim());
        bicycle.setDescription(descriptionField.getText().trim());

        Request request = new Request(operation, bicycle);
        Response response = AppShell.getInstance().getServerConnection().sendRequest(request);

        if (response != null && response.isSuccess()) {
            if (onSuccess != null) onSuccess.run();
            String msg = bicycleToEdit != null ? "Bicicleta actualizada correctamente." : "Bicicleta creada correctamente.";
            AlertManager.showInfo("Éxito", "Operación completada", msg);
            closeWindow();
        } else {
            errorLabel.setText(response!= null ? response.getErrorMessage() : "Error al guardar la bicicleta");
        }
    }

    @FXML
    public void handleClose(ActionEvent actionEvent) {
        closeWindow();
    }

    private boolean validateFields() {
        errorLabel.setText("");
        if (Validator.isEmpty(brandField.getText())) {
            errorLabel.setText("La marca es obligatoria.");
            return false;
        }
        if (Validator.isEmpty(modelField.getText())) {
            errorLabel.setText("El modelo es obligatorio.");
            return false;
        }
        if (Validator.isEmpty(serialNumberField.getText())) {
            errorLabel.setText("El número de serie es obligatorio.");
            return false;
        }
        return true;
    }

    private void closeWindow() {
        Stage stage = (Stage) brandField.getScene().getWindow();
        stage.close();
    }
}