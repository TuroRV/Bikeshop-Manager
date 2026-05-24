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
import javafx.animation.PauseTransition;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.util.Duration;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

public class WorkOrdersController implements Initializable {
    @FXML
    public ComboBox<String> customerSearchTypeCombo;
    @FXML
    public TextField customerSearchField;
    @FXML
    public TableView<Customer> customerTable;
    @FXML
    public TableColumn<Customer, String> customerNameCol;
    @FXML
    public TableColumn<Customer, String> customerFirstSurnameCol;
    @FXML
    public TableColumn<Customer, String> customerPhoneCol;
    @FXML
    public TableColumn<Customer, String> customerEmailCol;
    @FXML
    public Button goToCustomerButton;
    @FXML
    public TextField workOrderSearchField;
    @FXML
    public TableView<WorkOrder> workOrderTable;
    @FXML
    public TableColumn<WorkOrder, String> referenceCol;
    @FXML
    public TableColumn<WorkOrder, String> customerCol;
    @FXML
    public TableColumn<WorkOrder, String> bicycleCol;
    @FXML
    public TableColumn<WorkOrder, String> statusCol;
    @FXML
    public TableColumn<WorkOrder, String> dateCol;
    @FXML
    public TableColumn<WorkOrder, String> totalCol;
    @FXML
    public Button goToWorkOrderButton;
    @FXML
    public Button newWorkOrderButton;
    @FXML
    public Button viewAllButton;
    @FXML
    public Button viewPendingButton;

    private PauseTransition debounce = new PauseTransition(Duration.millis(400));

    public void handleGoToCustomer(ActionEvent actionEvent) {
        Customer selectedCustomer = customerTable.getSelectionModel().getSelectedItem();
        if (selectedCustomer != null) {
            openCustomerDetail(selectedCustomer);
        }
    }

    private void openCustomerDetail(Customer selectedCustomer) {
        AppShell.getInstance().setSelectedCustomer(selectedCustomer);
        AppShell.getInstance().loadContent(View.CUSTOMER_DETAIL);
    }

    public void handleGoToWorkOrder(ActionEvent actionEvent) {
        WorkOrder selected = workOrderTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            AppShell.getInstance().setSelectedWorkOrder(selected);
            AppShell.getInstance().loadContent(View.WORKORDER_DETAIL);
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        customerTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        customerTable.setPlaceholder(new Label("Busque al cliente en la barra de búsqueda"));

        customerNameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
        customerFirstSurnameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFirstSurname()));
        customerPhoneCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPhoneNumber()));
        customerEmailCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEmail()));

        customerTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && customerTable.getSelectionModel().getSelectedItem() != null) {
                openCustomerDetail(customerTable.getSelectionModel().getSelectedItem());
            }
        });

        customerSearchTypeCombo.getItems().addAll("Nombre", "Email", "Teléfono");
        customerSearchTypeCombo.getSelectionModel().selectFirst();

        customerSearchField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.trim().isEmpty()) {
                customerTable.setItems(FXCollections.emptyObservableList());
                debounce.stop();
            } else {
                debounce.setOnFinished(e -> performCustomerSearch());
                debounce.playFromStart();
            }
        });

        customerTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            boolean selected = (newValue != null);
            goToCustomerButton.setDisable(!selected);
            newWorkOrderButton.setDisable(!selected);
        });

        workOrderTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        workOrderTable.setPlaceholder(new Label("Busque un encargo en la barra de búsqueda"));

        referenceCol.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getId())));
        customerCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCustomer().getName()));

        bicycleCol.setCellValueFactory(data -> {
            Bicycle bicycle = data.getValue().getBicycle();
            return new SimpleStringProperty(bicycle != null ? bicycle.getBrand() + " " + bicycle.getModel() : "Sin bicicleta");
        });
        statusCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus().getDisplayName()));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        dateCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getCreationTime() != null ? data.getValue().getCreationTime().toLocalDate().format(formatter) : ""));
        totalCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getTotalPrice() != null ? data.getValue().getTotalPrice() + " €" : ""));

        workOrderTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) ->
                goToWorkOrderButton.setDisable(newVal == null));

        workOrderSearchField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.trim().isEmpty()) {
                workOrderTable.setItems(FXCollections.emptyObservableList());
                debounce.stop();
            } else {
                debounce.setOnFinished(e -> performWorkOrderSearch());
                debounce.playFromStart();
            }
        });

        workOrderTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && workOrderTable.getSelectionModel().getSelectedItem() != null) {
                AppShell.getInstance().setSelectedWorkOrder(workOrderTable.getSelectionModel().getSelectedItem());
                AppShell.getInstance().loadContent(View.WORKORDER_DETAIL);
            }
        });

    }

    private void performWorkOrderSearch() {
        String searchText = workOrderSearchField.getText().trim();
        try {
            Long id = Long.parseLong(searchText);
            Request request = new Request(Operation.GET_WORKORDER_BY_ID, id);
            Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
            if (response != null && response.isSuccess()) {
                WorkOrder workOrder = (WorkOrder) response.getData();
                workOrderTable.setItems(FXCollections.observableArrayList(workOrder));
            } else {
                workOrderTable.setItems(FXCollections.emptyObservableList());
            }
        } catch (NumberFormatException e) {
            workOrderTable.setItems(FXCollections.emptyObservableList());
        }
    }

    private void performCustomerSearch() {
        String searchText = customerSearchField.getText();
        String searchType = customerSearchTypeCombo.getSelectionModel().getSelectedItem();
        Operation operation;

        switch (searchType) {
            case "Email" -> operation = Operation.GET_CUSTOMER_BY_EMAIL;
            case "Teléfono" -> operation = Operation.GET_CUSTOMER_BY_PHONE;
            default -> operation = Operation.GET_CUSTOMER_BY_NAME;
        }

        Request request = new Request(operation, searchText);
        Response response = AppShell.getInstance().getServerConnection().sendRequest(request);

        if (response != null && response.isSuccess()) {
            List<Customer> customers = (List<Customer>) response.getData();
            customerTable.setItems(FXCollections.observableList(customers));
        } else {
            customerTable.setItems(FXCollections.emptyObservableList());
        }
    }

    public void handleNewWorkOrder(ActionEvent actionEvent) {
        Customer selected = customerTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            AppShell.getInstance().setSelectedCustomer(selected);
            AppShell.getInstance().loadContent(View.WORKORDER_FORM);
        }
    }

    public void handleViewAll(ActionEvent actionEvent) {
        Request request = new Request(Operation.GET_ALL_WORKORDERS, null);
        Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
        if (response != null && response.isSuccess()) {
            List<WorkOrder> workOrders = (List<WorkOrder>) response.getData();
            workOrderTable.setItems(FXCollections.observableArrayList(workOrders));
        }
    }

    public void handleViewPending(ActionEvent actionEvent) {
        Request request = new Request(Operation.GET_ALL_WORKORDERS, null);
        Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
        if (response != null && response.isSuccess()) {
            List<WorkOrder> workOrders = (List<WorkOrder>) response.getData();
            LocalDate threshold = LocalDate.now().minusDays(7);
            List<WorkOrder> pending = workOrders.stream()
                    .filter(wo -> wo.getStatus() != Status.FINISHED
                            && wo.getEstimatedDate() != null
                            && wo.getEstimatedDate().isBefore(threshold))
                    .toList();
            workOrderTable.setItems(FXCollections.observableArrayList(pending));
            workOrderTable.setPlaceholder(new Label("No hay encargos pendientes con más de 7 días de retraso"));
        }
    }
}
