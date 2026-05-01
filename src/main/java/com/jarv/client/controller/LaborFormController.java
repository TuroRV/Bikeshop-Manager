package com.jarv.client.controller;

import com.jarv.client.AppShell;
import com.jarv.client.util.AlertManager;
import com.jarv.client.util.Validator;
import com.jarv.domain.Labor;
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

import java.math.BigDecimal;

public class LaborFormController {

    @FXML
    public Label formTitle;
    @FXML
    public TextField nameField;
    @FXML
    public TextArea descriptionField;
    @FXML
    public TextField priceField;
    @FXML
    public TextField timeField;
    @FXML
    public Label errorLabel;
    @FXML
    public Button saveButton;

    private Labor laborToEdit;
    private boolean viewOnly;
    private Runnable onSuccess;

    public void handleClose(ActionEvent actionEvent) {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) formTitle.getScene().getWindow();
        stage.close();
    }

    public void handleSave(ActionEvent actionEvent) {
        if (!validateFields()) {
            return;
        }
        Operation operation;
        Labor labor;

        if (laborToEdit != null) {
            labor = laborToEdit;
            operation = Operation.UPDATE_LABOR;
        } else {
            labor = new Labor();
            operation = Operation.INSERT_LABOR;
        }
        labor.setName(nameField.getText());
        labor.setDescription(descriptionField.getText());
        labor.setPrice(new BigDecimal(priceField.getText()));
        labor.setStandardTime(Integer.parseInt(timeField.getText().trim()));

        Request request = new Request(operation, labor);
        Response response = AppShell.getInstance().getServerConnection().sendRequest(request);

        if (response != null && response.isSuccess()) {
            if (onSuccess != null) {
                onSuccess.run();
            }
            String message = laborToEdit != null ? "Prestación actualizada correctamente" : "Prestación creada correctamente";
            AlertManager.showInfo("Éxito", "Operación completada", message);
            closeWindow();
        } else {
            errorLabel.setText("Error al guardar la prestación.");
        }
    }


    public void setLaborToView(Labor labor) {
        this.laborToEdit = labor;
        this.viewOnly = true;
        formTitle.setText("Detalle Prestación");
        populateFields(labor);
        nameField.setEditable(false);
        descriptionField.setEditable(false);
        priceField.setEditable(false);
        timeField.setEditable(false);
        saveButton.setVisible(false);
        saveButton.setManaged(false);
    }

    public void setLaborToEdit(Labor laborToEdit) {
        this.laborToEdit = laborToEdit;
        this.viewOnly = false;
        formTitle.setText("Editar Prestación");
        populateFields(laborToEdit);

        saveButton.setDisable(true);

        String originalName = laborToEdit.getName();
        String originalDescription = laborToEdit.getDescription();
        String originalPrice = String.valueOf(laborToEdit.getPrice());
        String originalTime = String.valueOf(laborToEdit.getStandardTime());

        ChangeListener<String> changeListener = (obs, oldVal, newVal) -> {
            boolean changed = !nameField.getText().equals(originalName)
                    || !descriptionField.getText().equals(originalDescription)
                    || !priceField.getText().equals(originalPrice)
                    || !timeField.getText().equals(originalTime);
            saveButton.setDisable(!changed);
        };

        nameField.textProperty().addListener(changeListener);
        descriptionField.textProperty().addListener(changeListener);
        priceField.textProperty().addListener(changeListener);
        timeField.textProperty().addListener(changeListener);
    }

    public void setOnSuccess(Runnable onSuccess) {
        this.onSuccess = onSuccess;
    }

    private void populateFields(Labor labor) {
        nameField.setText(labor.getName());
        descriptionField.setText(labor.getDescription());
        priceField.setText(String.valueOf(labor.getPrice()));
        timeField.setText(String.valueOf(labor.getStandardTime()));
    }

    public boolean validateFields() {
        errorLabel.setText("");
        if (Validator.isEmpty(nameField.getText())) {
            errorLabel.setText("El nombre es obligatorio.");
            return false;
        }
        if (Validator.isEmpty(priceField.getText())) {
            errorLabel.setText("El precio es obligatorio.");
            return false;
        }
        try {
            new BigDecimal(priceField.getText().trim());
        } catch (NumberFormatException e) {
            errorLabel.setText("El precio debe ser un número válido.");
            return false;
        }
        if (Validator.isEmpty(timeField.getText())) {
            errorLabel.setText("El tiempo de tratamiento es obligatorio.");
            return false;
        }
        try {
            Integer.parseInt(timeField.getText().trim());
        } catch (NumberFormatException e) {
            errorLabel.setText("El tiempo de tratamiento debe ser un número entero.");
            return false;
        }
        return true;
    }
}
