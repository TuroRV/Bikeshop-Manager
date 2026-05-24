package com.jarv.client.controller;

import com.jarv.client.AppShell;
import com.jarv.client.View;
import com.jarv.client.util.AlertManager;
import com.jarv.domain.Bicycle;
import com.jarv.domain.Customer;
import com.jarv.domain.Role;
import com.jarv.domain.WorkOrder;
import com.jarv.protocol.Operation;
import com.jarv.protocol.Request;
import com.jarv.protocol.Response;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

public class CustomerDetailController implements Initializable {

    @FXML
    public Label customerNameLabel;
    @FXML
    public Label phoneLabel;
    @FXML
    public Label emailLabel;
    @FXML
    public Label addressLabel;
    @FXML
    public Button deleteButton;

    @FXML
    public TableView<Bicycle> bicycleTable;
    @FXML
    public TableColumn<Bicycle, String> brandCol;
    @FXML
    public TableColumn<Bicycle, String> modelCol;
    @FXML
    public TableColumn<Bicycle, String> serialCol;
    @FXML
    public TableColumn<Bicycle, String> descriptionCol;
    @FXML
    public Button viewBicycleDetailButton;
    @FXML
    public Button editBicycleButton;
    @FXML
    public Button deleteBicycleButton;

    @FXML
    public TableView<WorkOrder> workOrderTable;
    @FXML
    public TableColumn<WorkOrder, String> referenceCol;
    @FXML
    public TableColumn<WorkOrder, String> dateCol;
    @FXML
    public TableColumn<WorkOrder, String> bicycleCol;
    @FXML
    public TableColumn<WorkOrder, String> statusCol;
    @FXML
    public TableColumn<WorkOrder, String> timeCol;
    @FXML
    public TableColumn<WorkOrder, String> priceCol;
    @FXML
    public Button viewWorkOrderButton;
    @FXML
    public Button filterByBicycleButton;
    @FXML
    public Button forceDeleteBicycleButton;


    private Customer customer;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        if (!AppShell.getInstance().getLoggedUser().getRole().equals(Role.ADMIN)) {
            deleteButton.setVisible(false);
            deleteButton.setManaged(false);
            deleteBicycleButton.setVisible(false);
            deleteBicycleButton.setManaged(false);
            forceDeleteBicycleButton.setVisible(false);
            forceDeleteBicycleButton.setManaged(false);
        }

        customer = AppShell.getInstance().getSelectedCustomer();

        customerNameLabel.setText(customer.getName() + " " + customer.getFirstSurname()
                + " " + (customer.getSecondSurname() != null ? customer.getSecondSurname() : ""));
        phoneLabel.setText(customer.getPhoneNumber());
        emailLabel.setText(customer.getEmail());
        addressLabel.setText(customer.getAddress());

        bicycleTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        brandCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getBrand()));
        modelCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getModel()));
        serialCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSerialNumber()));
        descriptionCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDescription()));

        bicycleTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean selected = newVal != null;
            filterByBicycleButton.setDisable(!selected);
            viewBicycleDetailButton.setDisable(!selected);
            editBicycleButton.setDisable(!selected);
            deleteBicycleButton.setDisable(!selected);
            forceDeleteBicycleButton.setDisable(!selected);
        });

        bicycleTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && bicycleTable.getSelectionModel().getSelectedItem() != null) {
                openBicycleDetail(bicycleTable.getSelectionModel().getSelectedItem());
            }
        });

        workOrderTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        referenceCol.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getId())));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        dateCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getEstimatedDate().format(formatter)));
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

        workOrderTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) ->
                viewWorkOrderButton.setDisable(newVal == null));

        loadBicycles();
        loadWorkOrders();

        workOrderTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && workOrderTable.getSelectionModel().getSelectedItem() != null) {
                AppShell.getInstance().setSelectedWorkOrder(workOrderTable.getSelectionModel().getSelectedItem());
                AppShell.getInstance().loadContent(View.WORKORDER_DETAIL);
            }
        });
    }

    private void loadBicycles() {
        Request request = new Request(Operation.GET_BICYCLES_BY_CUSTOMER, customer);
        Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
        if (response != null && response.isSuccess()) {
            List<Bicycle> bicycles = (List<Bicycle>) response.getData();
            bicycleTable.setItems(FXCollections.observableArrayList(bicycles));
        }
    }

    private void loadWorkOrders() {
        Request request = new Request(Operation.GET_WORKORDERS_BY_CUSTOMER, customer);
        Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
        if (response != null && response.isSuccess()) {
            List<WorkOrder> workOrders = (List<WorkOrder>) response.getData();
            workOrderTable.setItems(FXCollections.observableArrayList(workOrders));
        }
    }

    @FXML
    public void handleBack(ActionEvent actionEvent) {
        AppShell.getInstance().goBack();
    }

    @FXML
    public void handleEdit(ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/jarv/client/views/customer-form.fxml"));
            VBox root = loader.load();
            CustomerFormController controller = loader.getController();
            controller.setCustomerToEdit(customer);
            controller.setOnSuccess(() -> {
                customer = AppShell.getInstance().getSelectedCustomer();
                initialize(null, null);
            });
            Stage stage = new Stage();
            stage.setTitle("Editar Cliente");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleDelete(ActionEvent actionEvent) {
        boolean confirmed = AlertManager.showConfirmation("Eliminar Cliente",
                "¿Está seguro? Esta acción no se puede deshacer",
                "Se eliminará a " + customer.getName() + " permanentemente.");
        if (confirmed) {
            Request request = new Request(Operation.DELETE_CUSTOMER, customer);
            Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
            if (response != null && response.isSuccess()) {
                AlertManager.showInfo("Éxito", "Cliente eliminado", "El cliente ha sido eliminado correctamente.");
                AppShell.getInstance().loadContent(View.CUSTOMERS);
            } else {
                AlertManager.showError("Error", "Error al eliminar", "No se pudo eliminar al cliente.");
            }
        }
    }

    @FXML
    public void handleNewBicycle(ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/jarv/client/views/bicycle-form.fxml"));
            VBox root = loader.load();
            BicycleFormController controller = loader.getController();
            controller.setCustomer(customer);
            controller.setOnSuccess(this::loadBicycles);
            Stage stage = new Stage();
            stage.setTitle("Nueva Bicicleta");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setWidth(480);
            stage.setResizable(false);
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleViewBicycleDetail(ActionEvent actionEvent) {
        Bicycle selected = bicycleTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            openBicycleDetail(selected);
        }
    }

    @FXML
    public void handleEditBicycle(ActionEvent actionEvent) {
        Bicycle selected = bicycleTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/jarv/client/views/bicycle-form.fxml"));
                VBox root = loader.load();
                BicycleFormController controller = loader.getController();
                controller.setBicycleToEdit(selected);
                controller.setOnSuccess(this::loadBicycles);
                Stage stage = new Stage();
                stage.setTitle("Editar Bicicleta");
                stage.setScene(new Scene(root));
                stage.initModality(Modality.APPLICATION_MODAL);
                stage.setWidth(480);
                stage.setResizable(false);
                stage.showAndWait();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    public void handleDeleteBicycle(ActionEvent actionEvent) {
        Bicycle selected = bicycleTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            boolean confirmed = AlertManager.showConfirmation("Eliminar Bicicleta",
                    "¿Está seguro?",
                    "Se eliminará la bicicleta " + selected.getBrand() + " " + selected.getModel() + " permanentemente.");
            if (confirmed) {
                Request request = new Request(Operation.DELETE_BICYCLE, selected);
                Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
                if (response != null && response.isSuccess()) {
                    AlertManager.showInfo("Éxito", "Bicicleta eliminada", "La bicicleta ha sido eliminada correctamente.");
                    loadBicycles();
                } else {
                    AlertManager.showError("Error", "Error al eliminar", "No se pudo eliminar la bicicleta.");
                }
            }
        }
    }

    @FXML
    public void handleForceDeleteBicycle(ActionEvent actionEvent) {
        Bicycle selected = bicycleTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            boolean confirmed = AlertManager.showConfirmation("Eliminado Total de Bicicleta",
                    "¿Está seguro?",
                    "Se eliminará la bicicleta " + selected.getBrand() + " " + selected.getModel() + " permanentemente, y se perderá su información de todos los encargos.");
            if (confirmed) {
                Request request = new Request(Operation.FORCE_DELETE_BICYCLE, selected);
                Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
                if (response != null && response.isSuccess()) {
                    AlertManager.showInfo("Éxito", "Bicicleta eliminada", "La bicicleta ha sido eliminada correctamente.");
                    loadBicycles();
                } else {
                    AlertManager.showError("Error", "Error al eliminar", "No se pudo eliminar la bicicleta.");
                }
            }
        }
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

    private void openBicycleDetail(Bicycle bicycle) {
        AppShell.getInstance().setSelectedBicycle(bicycle);
        AppShell.getInstance().loadContent(View.BICYCLE_DETAIL);
    }

    public void handleFilterByBicycle(ActionEvent actionEvent) {
        Bicycle selectedBicycle = bicycleTable.getSelectionModel().getSelectedItem();
        if (selectedBicycle != null) {
            Request request = new Request(Operation.GET_WORKORDERS_BY_BICYCLE, selectedBicycle);
            Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
            if (response != null && response.isSuccess()) {
                List<WorkOrder> workOrders = (List<WorkOrder>) response.getData();
                workOrderTable.setItems(FXCollections.observableArrayList(workOrders));
            }
        }
    }

    @FXML
    public void handleRemoveFilters(ActionEvent actionEvent) {
        loadWorkOrders();
    }

    public void handleViewAllWorkOrders(ActionEvent actionEvent) {
        AppShell.getInstance().setSelectedCustomer(customer);
        AppShell.getInstance().loadContent(View.CUSTOMER_WORKORDERS);
    }


}