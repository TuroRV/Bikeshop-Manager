package com.jarv.client.controller;

import com.jarv.client.AppShell;
import com.jarv.domain.Bicycle;
import com.jarv.domain.Status;
import com.jarv.domain.WorkOrder;
import com.jarv.protocol.Operation;
import com.jarv.protocol.Request;
import com.jarv.protocol.Response;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class WorkOrderDetailController implements Initializable {

    @FXML
    public Label titleLabel;
    @FXML
    public ComboBox<Status> statusCombo;
    @FXML
    public Label customerLabel;
    @FXML
    public ComboBox<Bicycle> bicycleCombo;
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
    public VBox linesContainer;

    public void handleBack(ActionEvent actionEvent) {
    }

    public void handleSaveData(ActionEvent actionEvent) {
    }

    public void handleAddPiece(ActionEvent actionEvent) {
    }

    public void handleAddLabor(ActionEvent actionEvent) {
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        WorkOrder workOrder = AppShell.getInstance().getSelectedWorkOrder();


        titleLabel.setText("Encargo #" + workOrder.getId());
        customerLabel.setText(workOrder.getCustomer().getName() + " " + workOrder.getCustomer().getFirstSurname());
        estimatedDatePicker.setValue(workOrder.getEstimatedDate());
        commentsField.setText(workOrder.getComments());
        statusCombo.getItems().addAll(Status.values());
        statusCombo.setValue(workOrder.getStatus());

        Bicycle noBicycle = new Bicycle();
        noBicycle.setBrand("Sin bicicleta");
        noBicycle.setModel("");

        bicycleCombo.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Bicycle bicycle, boolean empty) {
                super.updateItem(bicycle, empty);
                setText(empty ? null : bicycle == null ? "Sin bicicleta" :
                        bicycle.getId() == null ? "Sin bicicleta" :
                                bicycle.getBrand() + " " + bicycle.getModel());
            }
        });

        bicycleCombo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Bicycle bicycle, boolean empty) {
                super.updateItem(bicycle, empty);
                setText(empty ? null : bicycle == null ? "Sin bicicleta" :
                        bicycle.getId() == null ? "Sin bicicleta" :
                                bicycle.getBrand() + " " + bicycle.getModel());
            }
        });

        Request request = new Request(Operation.GET_BICYCLES_BY_CUSTOMER, workOrder.getCustomer());
        Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
        if (response != null && response.isSuccess()) {
            List<Bicycle> bicycles = (List<Bicycle>) response.getData();
            bicycleCombo.getItems().add(noBicycle);
            bicycleCombo.getItems().addAll(bicycles);
            if (workOrder.getBicycle() != null) {
                bicycles.stream()
                        .filter(b -> b.getId().equals(workOrder.getBicycle().getId()))
                        .findFirst()
                        .ifPresent(bicycleCombo::setValue);
            } else {
                bicycleCombo.getSelectionModel().select(0);
            }
        }

    }

}

