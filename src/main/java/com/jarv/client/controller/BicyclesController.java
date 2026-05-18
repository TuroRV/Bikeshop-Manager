package com.jarv.client.controller;

import com.jarv.client.AppShell;
import com.jarv.client.View;
import com.jarv.client.util.AlertManager;
import com.jarv.domain.Bicycle;
import com.jarv.domain.Role;
import com.jarv.protocol.Operation;
import com.jarv.protocol.Request;
import com.jarv.protocol.Response;
import javafx.animation.PauseTransition;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class BicyclesController implements Initializable {

    @FXML
    public Button newBicycleButton;
    @FXML
    public TextField searchField;
    @FXML
    public TableView<Bicycle> bicycleTable;
    @FXML
    public TableColumn<Bicycle, String> brandCol;
    @FXML
    public TableColumn<Bicycle, String> modelCol;
    @FXML
    public TableColumn<Bicycle, String> serialCol;
    @FXML
    public TableColumn<Bicycle, String> customerCol;
    @FXML
    public TableColumn<Bicycle, String> descriptionCol;
    @FXML
    public Button viewDetailButton;
    @FXML
    public Button editBicycleButton;
    @FXML
    public Button deleteBicycleButton;
    @FXML
    public Button forceDeleteBicycleButton;
    @FXML
    public CheckBox showInactiveCheckbox;
    @FXML
    public Button reactivateBicycleButton;

    private PauseTransition debounce = new PauseTransition(Duration.millis(400));


    public void handleViewDetail(ActionEvent actionEvent) {
        Bicycle selectedItem = bicycleTable.getSelectionModel().getSelectedItem();
        if (selectedItem != null) {
            openBicycleDetail(selectedItem);
        }
    }

    public void handleEditBicycle(ActionEvent actionEvent) {
        Bicycle selectedItem = bicycleTable.getSelectionModel().getSelectedItem();
        if (selectedItem != null) {
            openBicycleForm(selectedItem);
        }
    }

    public void handleDeleteBicycle(ActionEvent actionEvent) {
        Bicycle selectedItem = bicycleTable.getSelectionModel().getSelectedItem();
        if (selectedItem != null) {
            boolean confirmed = AlertManager.showConfirmation("Eliminar Bicicleta", "¿Está seguro?", "Se eliminará la bicicleta " + selectedItem.getBrand() + " " + selectedItem.getModel() + " permanentemente");
            if (confirmed) {
                Request request = new Request(Operation.DELETE_BICYCLE, selectedItem);
                Response response = AppShell.getInstance().getServerConnection().sendRequest(request);

                if (response != null && response.isSuccess()) {
                    AlertManager.showInfo("Éxito", "Bicicleta eliminada", "La bicicleta ha sido eliminada correctamente.");
                    performSearch();
                } else {
                    AlertManager.showError("Error", "Error al eliminar", "No se pudo eliminar la bicicleta");
                }
            }
        }
    }

    public void handleForceDeleteBicycle(ActionEvent actionEvent) {
        Bicycle selectedItem = bicycleTable.getSelectionModel().getSelectedItem();
        if (selectedItem != null) {
            boolean confirmed = AlertManager.showConfirmation("Eliminado Total de Bicicleta", "¿Está seguro?", "Se eliminará la bicicleta " + selectedItem.getBrand() + " " + selectedItem.getModel() + " permanentemente y se perderá de todos los encargos");
            if (confirmed) {
                Request request = new Request(Operation.FORCE_DELETE_BICYCLE, selectedItem);
                Response response = AppShell.getInstance().getServerConnection().sendRequest(request);

                if (response != null && response.isSuccess()) {
                    AlertManager.showInfo("Éxito", "Bicicleta eliminada", "Se ha eliminado la bicicleta correctamente");
                    performSearch();
                } else {
                    AlertManager.showError("Error", "Error al eliminar", "No se pudo eliminar la bicicleta");
                }
            }
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        if (!AppShell.getInstance().getLoggedUser().getRole().equals(Role.ADMIN)) {
            deleteBicycleButton.setDisable(true);
            deleteBicycleButton.setManaged(false);
            deleteBicycleButton.setVisible(false);
            forceDeleteBicycleButton.setVisible(false);
            forceDeleteBicycleButton.setManaged(false);
        }

        if (AppShell.getInstance().getLoggedUser().getRole().equals(Role.ADMIN)) {
            showInactiveCheckbox.setVisible(true);
            showInactiveCheckbox.setManaged(true);
            reactivateBicycleButton.setVisible(false);
            reactivateBicycleButton.setManaged(false);
        } else {
            showInactiveCheckbox.setVisible(false);
            showInactiveCheckbox.setManaged(false);
            reactivateBicycleButton.setVisible(false);
            reactivateBicycleButton.setManaged(false);
        }

        showInactiveCheckbox.selectedProperty().addListener((obs, oldVal, newVal) -> performSearch());

        newBicycleButton.setDisable(true);
        newBicycleButton.setManaged(false);
        newBicycleButton.setVisible(false);

        bicycleTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        bicycleTable.setPlaceholder(new Label("Escriba en la barra superior para buscar bicicletas por marca o modelo"));


        brandCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getBrand()));
        modelCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getModel()));
        serialCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSerialNumber()));
        customerCol.setCellValueFactory(data -> {
            Bicycle b = data.getValue();
            if (b != null && b.getCustomer() != null) {
                return new SimpleStringProperty(b.getCustomer().getName() + " " + b.getCustomer().getFirstSurname());
            }
            return new SimpleStringProperty("Sin cliente");
        });
        descriptionCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDescription()));

        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            debounce.setOnFinished(e -> performSearch());
            debounce.playFromStart();
        });

        bicycleTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            boolean selected = newValue != null;
            viewDetailButton.setDisable(!selected);
            editBicycleButton.setDisable(!selected);
            deleteBicycleButton.setDisable(!selected);
            forceDeleteBicycleButton.setDisable(!selected);
            if (selected && !newValue.isActive()) {
                reactivateBicycleButton.setVisible(true);
                reactivateBicycleButton.setManaged(true);
                reactivateBicycleButton.setDisable(false);
                deleteBicycleButton.setDisable(true);
                forceDeleteBicycleButton.setDisable(true);
            } else {
                reactivateBicycleButton.setVisible(false);
                reactivateBicycleButton.setManaged(false);
            }
        });

        bicycleTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && bicycleTable.getSelectionModel().getSelectedItem() != null) {
                openBicycleDetail(bicycleTable.getSelectionModel().getSelectedItem());
            }
        });

        performSearch();
    }

    public void handleReactivateBicycle(ActionEvent actionEvent) {
        Bicycle selected = bicycleTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Request request = new Request(Operation.REACTIVATE_BICYCLE, selected);
            Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
            if (response != null && response.isSuccess()) {
                AlertManager.showInfo("Éxito", "Bicicleta reactivada", "La bicicleta ha sido reactivada correctamente.");
                performSearch();
            } else {
                AlertManager.showError("Error", "Error al reactivar", "No se pudo reactivar la bicicleta.");
            }
        }
    }

    private void openBicycleForm(Bicycle bicycle) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/jarv/client/views/bicycle-form.fxml"));
            VBox root = loader.load();
            BicycleFormController controller = loader.getController();
            if (bicycle != null) {
                controller.setBicycleToEdit(bicycle);
            }
            controller.setOnSuccess(() -> performSearch());
            Stage stage = new Stage();
            stage.setTitle(bicycle != null ? "Editar Bicicleta" : "Nueva Bicicleta");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setWidth(480);
            stage.setResizable(false);
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void openBicycleDetail(Bicycle selectedItem) {
        AppShell.getInstance().setSelectedBicycle(selectedItem);
        AppShell.getInstance().loadContent(View.BICYCLE_DETAIL);
    }

    private void performSearch() {
        String searchText = searchField.getText().trim();
        boolean includeInactive = showInactiveCheckbox.isSelected();
        Operation operation;
        if (includeInactive) {
            operation = Operation.GET_ALL_BICYCLES_INCLUDING_INACTIVE;
        } else {
            operation = Operation.GET_ALL_BICYCLES;
        }
        Request request = new Request(operation, searchText);
        Response response = AppShell.getInstance().getServerConnection().sendRequest(request);

        if (response != null && response.isSuccess()) {
            List<Bicycle> bicycles = (List<Bicycle>) response.getData();
            List<Bicycle> filtered;
            if (searchText.isEmpty()) {
                filtered = bicycles;
            } else {
                String filter = searchText.toLowerCase();
                filtered = bicycles.stream()
                        .filter(b -> b.getBrand().toLowerCase().contains(filter) || b.getModel().toLowerCase().contains(filter))
                        .toList();
            }
            bicycleTable.setItems(FXCollections.observableArrayList(filtered));
        } else {
            bicycleTable.setItems(FXCollections.emptyObservableList());
        }
    }
}
