package com.jarv.client.controller;

import com.jarv.client.AppShell;
import com.jarv.client.View;
import com.jarv.domain.Bicycle;
import com.jarv.domain.Customer;
import com.jarv.domain.WorkOrder;
import com.jarv.protocol.Operation;
import com.jarv.protocol.Request;
import com.jarv.protocol.Response;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

public class WorkOrderFormController implements Initializable {

    @FXML
    public Label customerNameLabel;
    @FXML
    public Label customerPhoneLabel;
    @FXML
    public Label customerEmailLabel;
    @FXML
    public ComboBox<Bicycle> bicycleCombo;
    @FXML
    public DatePicker estimatedDatePicker;
    @FXML
    public TextArea commentsField;
    @FXML
    public Label errorLabel;

    private Customer customer;

    @FXML
    public void handleBack(ActionEvent actionEvent) {
        AppShell.getInstance().loadContent(View.CUSTOMER_DETAIL);
    }

    @FXML
    public void handleSave(ActionEvent actionEvent) {
        if (estimatedDatePicker.getValue() == null) {
            errorLabel.setText("La fecha estimada es obligatoria.");
            return;
        }

        Bicycle selected = bicycleCombo.getSelectionModel().getSelectedItem();
        Bicycle bicycle = selected != null && selected.getId() != null ? selected : null;

        WorkOrder workOrder = new WorkOrder(
                customer,
                bicycle,
                AppShell.getInstance().getLoggedUser(),
                estimatedDatePicker.getValue(),
                commentsField.getText().trim()
        );

        Request request = new Request(Operation.INSERT_WORKORDER, workOrder);
        Response response = AppShell.getInstance().getServerConnection().sendRequest(request);

        if (response != null && response.isSuccess()) {
            AppShell.getInstance().setSelectedWorkOrder((WorkOrder) response.getData());
            AppShell.getInstance().loadContent(View.WORKORDER_DETAIL);
        } else {
            errorLabel.setText("Error al crear el encargo.");
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        estimatedDatePicker.setValue(LocalDate.now());

        customer = AppShell.getInstance().getSelectedCustomer();

        customerNameLabel.setText(customer.getName() + " " + customer.getFirstSurname());
        customerPhoneLabel.setText(customer.getPhoneNumber());
        customerEmailLabel.setText(customer.getEmail());

        Bicycle noBicycle = new Bicycle();
        noBicycle.setBrand("Sin bicicleta");
        noBicycle.setModel("");

        Request request = new Request(Operation.GET_BICYCLES_BY_CUSTOMER, customer);
        Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
        if (response != null && response.isSuccess()) {
            List<Bicycle> bicycles = (List<Bicycle>) response.getData();
            bicycleCombo.getItems().add(noBicycle);
            bicycleCombo.getItems().addAll(bicycles);
            bicycleCombo.getSelectionModel().selectFirst();
        }

        bicycleCombo.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Bicycle bicycle, boolean empty) {
                super.updateItem(bicycle, empty);
                setText(empty || bicycle == null ? null :
                        bicycle.getId() == null ? "Sin bicicleta" :
                                bicycle.getBrand() + " " + bicycle.getModel());
            }
        });

        bicycleCombo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Bicycle bicycle, boolean empty) {
                super.updateItem(bicycle, empty);
                setText(empty || bicycle == null ? null :
                        bicycle.getId() == null ? "Sin bicicleta" :
                                bicycle.getBrand() + " " + bicycle.getModel());
            }
        });
    }
}