package com.jarv.client.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class WorkOrderDetailController {

    @FXML
    public Label titleLabel;
    @FXML
    public ComboBox statusCombo;
    @FXML
    public Label customerLabel;
    @FXML
    public ComboBox bicycleCombo;
    @FXML
    public DatePicker estimatedDatePicker;
    @FXML
    public TextArea commentsField;
    @FXML
    public Button saveDataButton;
    @FXML
    public Label totalTimeLabel;
    @FXML
    public Label totalPriceLabel;
    @FXML
    public TableView linesTable;
    @FXML
    public TableColumn lineTypeCol;
    @FXML
    public TableColumn lineNameCol;
    @FXML
    public TableColumn lineUnitPriceCol;
    @FXML
    public TableColumn lineQuantityCol;
    @FXML
    public TableColumn lineTimeCol;
    @FXML
    public TableColumn lineSubtotalCol;
    @FXML
    public TableColumn lineActionsCol;
    public VBox linesContainer;

    public void handleBack(ActionEvent actionEvent) {
    }

    public void handleSaveData(ActionEvent actionEvent) {
    }

    public void handleAddPiece(ActionEvent actionEvent) {
    }

    public void handleAddLabor(ActionEvent actionEvent) {
    }
}
