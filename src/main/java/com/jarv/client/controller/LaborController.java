package com.jarv.client.controller;

import com.jarv.client.AppShell;
import com.jarv.client.util.AlertManager;
import com.jarv.domain.Labor;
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

public class LaborController implements Initializable {

    @FXML
    public TextField searchField;
    @FXML
    public TableView<Labor> laborTable;
    @FXML
    public TableColumn<Labor, String> laborNameCol;
    @FXML
    public TableColumn<Labor, String> laborDescriptionCol;
    @FXML
    public TableColumn<Labor, String> laborPriceCol;
    @FXML
    public TableColumn<Labor, String> laborTimeCol;
    @FXML
    public Button viewLaborDetailButton;
    @FXML
    public Button editLaborButton;
    @FXML
    public Button deleteLaborButton;
    @FXML
    public Button newLaborButton;

    private PauseTransition debounce = new PauseTransition(Duration.millis(400));

    @FXML
    public void handleNewLabor(ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/jarv/client/views/labor-form.fxml"));
            VBox root = loader.load();
            LaborFormController controller = loader.getController();
            controller.setOnSuccess(this::loadLabors);
            Stage stage = new Stage();
            stage.setTitle("Nueva Prestación");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void handleViewLaborDetail(ActionEvent actionEvent) {
        Labor selectedLabor = laborTable.getSelectionModel().getSelectedItem();
        if (selectedLabor != null) {
            openLaborForm(selectedLabor, true);
        }
    }

    public void handleEditLabor(ActionEvent actionEvent) {
        Labor selectedLabor = laborTable.getSelectionModel().getSelectedItem();
        if (selectedLabor != null) {
            openLaborForm(selectedLabor, false);
        }
    }

    public void handleDeleteLabor(ActionEvent actionEvent) {
        Labor selected = laborTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            boolean confirmed = AlertManager.showConfirmation("Eliminar Prestación",
                    "¿Está seguro?",
                    "Se eliminará la prestación " + selected.getName() + " permanentemente.");
            if (confirmed) {
                Request request = new Request(Operation.DELETE_LABOR, selected);
                Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
                if (response != null && response.isSuccess()) {
                    AlertManager.showInfo("Éxito", "Prestación eliminada", "La prestación ha sido eliminada correctamente.");
                    loadLabors();
                } else {
                    AlertManager.showError("Error", "Error al eliminar", "No se pudo eliminar la prestación.");
                }
            }
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        if (!AppShell.getInstance().getLoggedUser().getRole().equals(Role.ADMIN)) {
            editLaborButton.setVisible(false);
            editLaborButton.setManaged(false);
            deleteLaborButton.setVisible(false);
            deleteLaborButton.setManaged(false);
            newLaborButton.setVisible(false);
            newLaborButton.setManaged(false);

        }

        laborTable.setPlaceholder(new Label("No hay prestaciones registradas"));

        laborTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        laborNameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
        laborDescriptionCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDescription()));
        laborPriceCol.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getPrice() + " €")));
        laborTimeCol.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getStandardTime() + " min")));

        laborTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            boolean selected = newValue != null;
            viewLaborDetailButton.setDisable(!selected);
            editLaborButton.setDisable(!selected);
            deleteLaborButton.setDisable(!selected);
        });

        loadLabors();

        laborTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && laborTable.getSelectionModel().getSelectedItem() != null) {
                openLaborForm(laborTable.getSelectionModel().getSelectedItem(), true);
            }
        });

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.trim().isEmpty()) {
                loadLabors();
                debounce.stop();
            } else {
                debounce.setOnFinished(e -> performSearch());
                debounce.playFromStart();
            }
        });

    }

    private void performSearch() {
        String searchText = searchField.getText().trim();

        List<Labor> allLabors = getAllLabors();
        if (allLabors == null) return;

        List<Labor> filtered = allLabors.stream()
                .filter(l -> l.getName().toLowerCase().contains(searchText.toLowerCase()))
                .toList();

        laborTable.setItems(FXCollections.observableArrayList(filtered));
    }

    private void loadLabors() {
        List<Labor> labors = getAllLabors();
        if (labors != null) {
            laborTable.setItems(FXCollections.observableArrayList(labors));
        }
    }

    private List<Labor> getAllLabors() {
        Request request = new Request(Operation.GET_ALL_LABORS, null);
        Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
        if (response != null && response.isSuccess()) {
            return (List<Labor>) response.getData();
        }
        return null;
    }

    private void openLaborForm(Labor labor, boolean viewOnly) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/jarv/client/views/labor-form.fxml"));
            VBox root = loader.load();
            LaborFormController controller = loader.getController();
            if (viewOnly) {
                controller.setLaborToView(labor);
            } else {
                controller.setLaborToEdit(labor);
                controller.setOnSuccess(this::loadLabors);
            }
            Stage stage = new Stage();
            stage.setTitle(viewOnly ? "Detalle Prestación" : "Editar Prestación");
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
