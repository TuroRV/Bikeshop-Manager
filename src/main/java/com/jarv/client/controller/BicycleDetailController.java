package com.jarv.client.controller;

import com.jarv.client.AppShell;
import com.jarv.client.View;
import com.jarv.client.util.AlertManager;
import com.jarv.domain.Bicycle;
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
import java.util.List;
import java.util.ResourceBundle;

public class BicycleDetailController implements Initializable {

    @FXML
    public Label titleLabel;
    @FXML
    public Label brandLabel;
    @FXML
    public Label modelLabel;
    @FXML
    public Label serialLabel;
    @FXML
    public Label customerLabel;
    @FXML
    public Label descriptionLabel;
    @FXML
    public Button deleteButton;
    @FXML
    public Button viewWorkOrderButton;
    @FXML
    public TableView<WorkOrder> workOrderTable;
    @FXML
    public TableColumn<WorkOrder, String> dateCol;
    @FXML
    public TableColumn<WorkOrder, String> statusCol;
    @FXML
    public TableColumn<WorkOrder, String> estimatedDateCol;
    @FXML
    public TableColumn<WorkOrder, String> totalPriceCol;
    @FXML
    public TableColumn<WorkOrder, String> commentsCol;

    private Bicycle bicycle;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        bicycle = AppShell.getInstance().getSelectedBicycle();

        if (!AppShell.getInstance().getLoggedUser().getRole().equals(Role.ADMIN)) {
            deleteButton.setVisible(false);
            deleteButton.setManaged(false);
        }

        titleLabel.setText(bicycle.getBrand() + " " + bicycle.getModel());
        brandLabel.setText(bicycle.getBrand());
        modelLabel.setText(bicycle.getModel());
        serialLabel.setText(bicycle.getSerialNumber());
        if (bicycle.getCustomer() != null) {
            customerLabel.setText(bicycle.getCustomer().getName() + " " + bicycle.getCustomer().getFirstSurname());
        } else {
            customerLabel.setText("Sin cliente");
        }
        if (bicycle.getDescription() != null) {
            descriptionLabel.setText(bicycle.getDescription());
        } else {
            descriptionLabel.setText("");
        }

        workOrderTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        workOrderTable.setPlaceholder(new Label("No hay encargos para esta bicicleta"));

        dateCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getCreationTime() != null
                        ? data.getValue().getCreationTime().toLocalDate().toString() : ""));
        statusCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getStatus().getDisplayName()));
        estimatedDateCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getEstimatedDate() != null
                        ? data.getValue().getEstimatedDate().toString() : ""));
        totalPriceCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getTotalPrice() != null
                        ? data.getValue().getTotalPrice().toString() + " €" : ""));
        commentsCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getComments()));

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
        Request request = new Request(Operation.GET_WORKORDERS_BY_BICYCLE, bicycle);
        Response response = AppShell.getInstance().getServerConnection().sendRequest(request);

        if (response != null && response.isSuccess()) {
            List<WorkOrder> workOrders = (List<WorkOrder>) response.getData();
            workOrderTable.setItems(FXCollections.observableArrayList(workOrders));
        } else {
            workOrderTable.setItems(FXCollections.emptyObservableList());
        }
    }

    @FXML
    public void handleBack(ActionEvent actionEvent) {
        AppShell.getInstance().goBack();
    }

    @FXML
    public void handleEdit(ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/jarv/client/views/bicycle-form.fxml"));
            VBox root = loader.load();
            BicycleFormController controller = loader.getController();
            controller.setBicycleToEdit(bicycle);
            controller.setOnSuccess(() -> {
                bicycle = AppShell.getInstance().getSelectedBicycle();
                initialize(null, null);
            });
            Stage stage = new Stage();
            stage.setTitle("Editar Bicicleta");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleDelete(ActionEvent actionEvent) {
        boolean confirmed = AlertManager.showConfirmation("Eliminar Bicicleta", "¿Está seguro?",
                "Se eliminará la bicicleta " + bicycle.getBrand() + " " + bicycle.getModel() + " permanentemente.");
        if (confirmed) {
            Request request = new Request(Operation.DELETE_BICYCLE, bicycle);
            Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
            if (response != null && response.isSuccess()) {
                AlertManager.showInfo("Éxito", "Bicicleta eliminada", "La bicicleta ha sido eliminada correctamente.");
                AppShell.getInstance().loadContent(View.BICYCLES);
            } else {
                AlertManager.showError("Error", "Error al eliminar", "No se pudo eliminar la bicicleta.");
            }
        }
    }

    @FXML
    public void handleViewWorkOrder(ActionEvent actionEvent) {
        WorkOrder selected = workOrderTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            AppShell.getInstance().setSelectedWorkOrder(selected);
            AppShell.getInstance().loadContent(View.WORKORDER_DETAIL);
        }
    }
}