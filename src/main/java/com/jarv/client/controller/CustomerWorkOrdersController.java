package com.jarv.client.controller;

import com.jarv.client.AppShell;
import com.jarv.client.View;
import com.jarv.domain.Bicycle;
import com.jarv.domain.Customer;
import com.jarv.domain.Status;
import com.jarv.domain.WorkOrder;
import com.jarv.protocol.Operation;
import com.jarv.protocol.Request;
import com.jarv.protocol.Response;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class CustomerWorkOrdersController implements Initializable {

    @FXML
    public Label customerNameLabel;
    @FXML
    public Label phoneLabel;
    @FXML
    public Label emailLabel;
    @FXML
    public Label addressLabel;
    @FXML
    public ComboBox<String> statusFilterCombo;
    @FXML
    public TableView<WorkOrder> workOrderTable;
    @FXML
    public TableColumn<WorkOrder, String> dateCol;
    @FXML
    public TableColumn<WorkOrder, String> creationDateCol;
    @FXML
    public TableColumn<WorkOrder, String> bicycleCol;
    @FXML
    public TableColumn<WorkOrder, String> statusCol;
    @FXML
    public TableColumn<WorkOrder, String> timeCol;
    @FXML
    public TableColumn<WorkOrder, String> priceCol;
    @FXML
    public TableColumn<WorkOrder, String> commentsCol;
    @FXML
    public Button viewWorkOrderButton;

    private Customer customer;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        customer = AppShell.getInstance().getSelectedCustomer();

        customerNameLabel.setText(customer.getName() + " " + customer.getFirstSurname()
                + " " + (customer.getSecondSurname() != null ? customer.getSecondSurname() : ""));
        phoneLabel.setText(customer.getPhoneNumber());
        emailLabel.setText(customer.getEmail());
        addressLabel.setText(customer.getAddress());

        statusFilterCombo.getItems().add("Todos");
        for (Status status : Status.values()) {
            statusFilterCombo.getItems().add(status.getDisplayName());
        }
        statusFilterCombo.getSelectionModel().selectFirst();
        statusFilterCombo.setOnAction(e -> applyFilter());

        workOrderTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        workOrderTable.setPlaceholder(new Label("No hay encargos para este cliente"));

        dateCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getEstimatedDate().toString()));
        creationDateCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getCreationTime().toString()));
        bicycleCol.setCellValueFactory(data -> {
            Bicycle bicycle = data.getValue().getBicycle();
            if (bicycle == null) return new SimpleStringProperty("Sin bicicleta");
            return new SimpleStringProperty(bicycle.getBrand() + " " + bicycle.getModel());
        });
        statusCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getStatus().getDisplayName()));
        timeCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getEstimatedTime() + " min"));
        priceCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getTotalPrice() + " €"));
        commentsCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getComments()));

        workOrderTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) ->
                viewWorkOrderButton.setDisable(newVal == null));

        workOrderTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && workOrderTable.getSelectionModel().getSelectedItem() != null) {
                handleViewWorkOrder(null);
            }
        });

        loadWorkOrders();
    }

    private void loadWorkOrders() {
        Request request = new Request(Operation.GET_WORKORDERS_BY_CUSTOMER, customer);
        Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
        if (response != null && response.isSuccess()) {
            List<WorkOrder> workOrders = (List<WorkOrder>) response.getData();
            workOrderTable.setItems(FXCollections.observableArrayList(workOrders));
        }
    }

    private void applyFilter() {
        String selected = statusFilterCombo.getSelectionModel().getSelectedItem();
        if (selected == null || selected.equals("Todos")) {
            loadWorkOrders();
            return;
        }
        Status status = null;
        for (Status s : Status.values()) {
            if (s.getDisplayName().equals(selected)) {
                status = s;
                break;
            }
        }
        if (status != null) {
            final Status finalStatus = status;
            Request request = new Request(Operation.GET_WORKORDERS_BY_CUSTOMER, customer);
            Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
            if (response != null && response.isSuccess()) {
                List<WorkOrder> workOrders = (List<WorkOrder>) response.getData();
                workOrders = workOrders.stream()
                        .filter(wo -> wo.getStatus() == finalStatus)
                        .toList();
                workOrderTable.setItems(FXCollections.observableArrayList(workOrders));
            }
        }
    }

    @FXML
    public void handleBack(ActionEvent actionEvent) {
        AppShell.getInstance().goBack();
    }

    @FXML
    public void handleNewWorkOrder(ActionEvent actionEvent) {
        AppShell.getInstance().setSelectedCustomer(customer);
        AppShell.getInstance().loadContent(View.WORKORDER_FORM);
    }

    @FXML
    public void handleViewWorkOrder(ActionEvent actionEvent) {
        WorkOrder selected = workOrderTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            AppShell.getInstance().setSelectedWorkOrder(selected);
            AppShell.getInstance().loadContent(View.WORKORDER_DETAIL);
        }
    }

    @FXML
    public void handleRemoveFilter(ActionEvent actionEvent) {
        statusFilterCombo.getSelectionModel().selectFirst();
        loadWorkOrders();
    }
}