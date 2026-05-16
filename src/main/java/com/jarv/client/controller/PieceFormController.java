package com.jarv.client.controller;

import com.jarv.client.AppShell;
import com.jarv.client.util.AlertManager;
import com.jarv.client.util.Validator;
import com.jarv.domain.Piece;
import com.jarv.protocol.Operation;
import com.jarv.protocol.Request;
import com.jarv.protocol.Response;
import javafx.beans.value.ChangeListener;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.net.URL;
import java.util.ResourceBundle;

public class PieceFormController implements Initializable {

    @FXML
    public Label formTitle;
    @FXML
    public TextField referenceField;
    @FXML
    public TextField nameField;
    @FXML
    public TextArea descriptionField;
    @FXML
    public TextField priceField;
    @FXML
    public TextField stockField;
    @FXML
    public Label errorLabel;
    @FXML
    public Button saveButton;

    private Piece pieceToEdit;
    private boolean viewOnly;
    private Runnable onSuccess;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
    }

    public void setPieceToView(Piece piece) {
        this.pieceToEdit = piece;
        this.viewOnly = true;
        formTitle.setText("Detalle Pieza");
        populateFields(piece);
        referenceField.setEditable(false);
        nameField.setEditable(false);
        descriptionField.setEditable(false);
        priceField.setEditable(false);
        stockField.setEditable(false);
        saveButton.setVisible(false);
        saveButton.setManaged(false);
    }

    public void setPieceToEdit(Piece piece) {
        this.pieceToEdit = piece;
        this.viewOnly = false;
        formTitle.setText("Editar Pieza");
        populateFields(piece);
        referenceField.setEditable(false);

        saveButton.setDisable(true);

        String originalName = piece.getName();
        String originalDescription = piece.getDescription();
        String originalPrice = piece.getPrice().toString();
        String originalStock = String.valueOf(piece.getStock());

        ChangeListener<String> changeListener = (obs, oldVal, newVal) -> {
            boolean changed = !nameField.getText().equals(originalName)
                    || !descriptionField.getText().equals(originalDescription)
                    || !priceField.getText().equals(originalPrice)
                    || !stockField.getText().equals(originalStock);
            saveButton.setDisable(!changed);
        };

        nameField.textProperty().addListener(changeListener);
        descriptionField.textProperty().addListener(changeListener);
        priceField.textProperty().addListener(changeListener);
        stockField.textProperty().addListener(changeListener);
    }

    public void setOnSuccess(Runnable onSuccess) {
        this.onSuccess = onSuccess;
    }

    private void populateFields(Piece piece) {
        referenceField.setText(String.valueOf(piece.getId()));
        nameField.setText(piece.getName());
        descriptionField.setText(piece.getDescription());
        priceField.setText(piece.getPrice().toString());
        stockField.setText(String.valueOf(piece.getStock()));
    }

    @FXML
    public void handleSave(ActionEvent actionEvent) {
        if (!validateFields()) return;

        Operation operation;
        Piece piece;

        if (pieceToEdit != null) {
            piece = pieceToEdit;
            operation = Operation.UPDATE_PIECE;
        } else {
            piece = new Piece();
            operation = Operation.INSERT_PIECE;
            piece.setId(Long.parseLong(referenceField.getText().trim()));
        }

        piece.setName(nameField.getText().trim());
        piece.setDescription(descriptionField.getText().trim());
        piece.setPrice(new BigDecimal(priceField.getText().trim()));
        piece.setStock(Integer.parseInt(stockField.getText().trim()));

        Request request = new Request(operation, piece);
        Response response = AppShell.getInstance().getServerConnection().sendRequest(request);

        if (response != null && response.isSuccess()) {
            if (onSuccess != null) onSuccess.run();
            String message = pieceToEdit != null ? "Pieza actualizada correctamente." : "Pieza creada correctamente.";
            AlertManager.showInfo("Éxito", "Operación completada", message);
            closeWindow();
        } else {
            errorLabel.setText(response != null ? response.getErrorMessage() : "Error al guardar la pieza.");
        }
    }

    @FXML
    public void handleClose(ActionEvent actionEvent) {
        closeWindow();
    }

    private boolean validateFields() {

        if (pieceToEdit == null) {
            if (Validator.isEmpty(referenceField.getText())) {
                errorLabel.setText("La referencia es obligatoria.");
                return false;
            }
            try {
                Long.parseLong(referenceField.getText().trim());
            } catch (NumberFormatException e) {
                errorLabel.setText("La referencia debe ser un número.");
                return false;
            }
        }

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
        if (Validator.isEmpty(stockField.getText())) {
            errorLabel.setText("El stock es obligatorio.");
            return false;
        }
        try {
            Integer.parseInt(stockField.getText().trim());
        } catch (NumberFormatException e) {
            errorLabel.setText("El stock debe ser un número entero.");
            return false;
        }
        return true;
    }

    private void closeWindow() {
        Stage stage = (Stage) nameField.getScene().getWindow();
        stage.close();
    }
}