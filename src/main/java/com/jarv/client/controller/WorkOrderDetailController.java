package com.jarv.client.controller;

import com.jarv.client.AppShell;
import com.jarv.client.util.AlertManager;
import com.jarv.domain.*;
import com.jarv.protocol.Operation;
import com.jarv.protocol.Request;
import com.jarv.protocol.Response;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.math.BigDecimal;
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
    @FXML
    public Button deleteWorkOrderButton;

    private WorkOrder workOrder;

    public void handleBack(ActionEvent actionEvent) {
        AppShell.getInstance().goBack();
    }

    public void handleSaveData(ActionEvent actionEvent) {
        Bicycle selected = bicycleCombo.getSelectionModel().getSelectedItem();
        workOrder.setBicycle(selected != null && selected.getId() != null ? selected : null);
        workOrder.setEstimatedDate(estimatedDatePicker.getValue());
        workOrder.setComments(commentsField.getText().trim());
        Request request = new Request(Operation.UPDATE_WORKORDER, workOrder);
        Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
        if (response != null && response.isSuccess()) {
            // Recargar el workOrder desde el servidor
            Request refreshRequest = new Request(Operation.GET_WORKORDER_BY_ID, workOrder.getId());
            Response refreshResponse = AppShell.getInstance().getServerConnection().sendRequest(refreshRequest);
            if (refreshResponse != null && refreshResponse.isSuccess()) {
                workOrder = (WorkOrder) refreshResponse.getData();
                AppShell.getInstance().setSelectedWorkOrder(workOrder);
            }
            AlertManager.showInfo("Éxito", "Guardado", "Los cambios se han guardado con éxito");
            saveDataButton.setDisable(true);
        }
    }

    public void handleAddPiece(ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/jarv/client/views/search-dialog.fxml"));
            VBox root = loader.load();
            SearchDialogController controller = loader.getController();
            controller.setType(true);
            controller.setOnSelect(result -> {
                System.out.println("onSelect llamado con: " + result);

                if (result instanceof Piece piece) {
                    WorkOrderLine line = new WorkOrderLine(workOrder, piece, 1);
                    Request request = new Request(Operation.ADD_LINE, new Object[]{workOrder, line});
                    Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
                    if (response != null && response.isSuccess()) {
                        Platform.runLater(() -> {
                            System.out.println("Platform.runLater ejecutado");
                            loadLines();
                        });
                    }
                }
            });
            Stage stage = new Stage();
            stage.setTitle("Añadir Pieza");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void handleAddLabor(ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/jarv/client/views/search-dialog.fxml"));
            VBox root = loader.load();
            SearchDialogController controller = loader.getController();
            controller.setType(false);
            controller.setOnSelect(result -> {
                System.out.println("onSelect llamado con: " + result);

                if (result instanceof Labor labor) {
                    WorkOrderLine line = new WorkOrderLine(workOrder, labor, 1);
                    Request request = new Request(Operation.ADD_LINE, new Object[]{workOrder, line});
                    Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
                    if (response != null && response.isSuccess()) {
                        Platform.runLater(() -> {
                            System.out.println("Platform.runLater ejecutado");
                            loadLines();
                        });
                    }
                }
            });
            Stage stage = new Stage();
            stage.setTitle("Añadir Pieza");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        if (!AppShell.getInstance().getLoggedUser().getRole().equals(Role.ADMIN)){
            deleteWorkOrderButton.setVisible(false);
            deleteWorkOrderButton.setDisable(true);
            deleteWorkOrderButton.setManaged(false);
        }

        workOrder = AppShell.getInstance().getSelectedWorkOrder();

        estimatedDatePicker.valueProperty().addListener((obs, oldVal, newVal) -> saveDataButton.setDisable(false));
        commentsField.textProperty().addListener((obs, oldVal, newVal) -> saveDataButton.setDisable(false));
        bicycleCombo.valueProperty().addListener((obs, oldVal, newVal) -> saveDataButton.setDisable(false));

        titleLabel.setText("Encargo #" + workOrder.getId());
        customerLabel.setText(workOrder.getCustomer().getName() + " " + workOrder.getCustomer().getFirstSurname());
        estimatedDatePicker.setValue(workOrder.getEstimatedDate());
        commentsField.setText(workOrder.getComments());
        statusCombo.getItems().addAll(Status.values());
        statusCombo.setValue(workOrder.getStatus());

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

        statusCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && oldVal != null && !newVal.equals(oldVal)) {
                Request request = new Request(Operation.CHANGE_STATUS, new Object[]{workOrder, newVal});
                Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
                if (response != null && response.isSuccess()) {
                    workOrder.setStatus(newVal);
                } else {
                    statusCombo.setValue(oldVal);
                    AlertManager.showError("Error", "Error al cambiar estado", "No se pudo cambiar el estado del encargo.");
                }
            }
        });

        reloadBicycleCombo();

        loadLines();
    }

    private void loadLines() {
        System.out.println("loadLines ejecutado");
        Request request = new Request(Operation.GET_WORKORDERLINES_BY_WORKORDER, workOrder);
        Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
        System.out.println("loadLines response null: " + (response == null));
        if (response != null && response.isSuccess()) {
            List<WorkOrderLine> lines = (List<WorkOrderLine>) response.getData();
            System.out.println("loadLines líneas: " + lines.size());
            System.out.println("loadLines workOrder id: " + workOrder.getId());
            linesContainer.getChildren().clear();
            for (WorkOrderLine line : lines) {
                linesContainer.getChildren().add(createLineCard(line));
            }
            BigDecimal total = lines.stream()
                    .map(WorkOrderLine::getSubtotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            int time = lines.stream()
                    .mapToInt(l -> l.getTime() * l.getQuantity())
                    .sum();

            workOrder.setTotalPrice(total);
            workOrder.setEstimatedTime(time);
            
            totalPriceLabel.setText(total + " €");
            totalTimeLabel.setText(time + " min");
        }
    }

    private HBox createLineCard(WorkOrderLine line) {
        HBox card = new HBox();
        card.getStyleClass().add("card");
        card.setSpacing(16);
        card.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        String type = line.getPiece() != null ? "Pieza" : "Prestación";
        Label typeLabel = new Label(type);
        typeLabel.getStyleClass().add("label-field");
        typeLabel.setPrefWidth(80);

        String name = line.getPiece() != null ? line.getPiece().getName() : line.getLabor().getName();
        Label nameLabel = new Label(name);
        nameLabel.getStyleClass().add("label-value");
        HBox.setHgrow(nameLabel, javafx.scene.layout.Priority.ALWAYS);

        Label priceLabel = new Label(line.getUnitPrice() + " €");
        priceLabel.getStyleClass().add("label-field");
        priceLabel.setPrefWidth(80);

        Label quantityLabel = new Label(String.valueOf(line.getQuantity()));
        quantityLabel.setPrefWidth(30);
        quantityLabel.setAlignment(javafx.geometry.Pos.CENTER);

        Label timeLabel = new Label(line.getTime() + " min");
        timeLabel.getStyleClass().add("label-field");
        timeLabel.setPrefWidth(70);

        Label subtotalLabel = new Label(line.getSubtotal() + " €");
        subtotalLabel.getStyleClass().add("label-value");
        subtotalLabel.setPrefWidth(80);

        Button btnMinus = new Button("-");
        btnMinus.getStyleClass().add("btn-secondary");
        btnMinus.setOnAction(event -> {
            if (line.getQuantity() <= 1) {
                return;
            }
            line.setQuantity(line.getQuantity() - 1);
            Request request = new Request(Operation.UPDATE_WORKORDERLINE, line);
            Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
            if (response != null && response.isSuccess()) {
                quantityLabel.setText(String.valueOf(line.getQuantity()));
                subtotalLabel.setText(line.getSubtotal() + " €");
                loadLines();
            }

        });

        Button btnPlus = new Button("+");
        btnPlus.getStyleClass().add("btn-secondary");
        btnPlus.setOnAction(event -> {
            line.setQuantity(line.getQuantity() + 1);
            Request request = new Request(Operation.UPDATE_WORKORDERLINE, line);
            Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
            if (response != null && response.isSuccess()) {
                quantityLabel.setText(String.valueOf(line.getQuantity()));
                subtotalLabel.setText(line.getSubtotal() + " €");
                loadLines();
            }
        });


        Button btnDelete = new Button("✕");
        btnDelete.getStyleClass().add("btn-danger");
        btnDelete.setOnAction(event -> {
            if (AlertManager.showConfirmation("Confirmar borrado", "Borrar Línea", "¿Deseas borrar esta pieza/prestación?")) {
                Request request = new Request(Operation.REMOVE_LINE, new Object[]{workOrder, line});
                Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
                if (response != null && response.isSuccess()) {
                    loadLines();
                }
            }
        });

        card.getChildren().addAll(typeLabel, nameLabel, priceLabel,
                btnMinus, quantityLabel, btnPlus, timeLabel, subtotalLabel, btnDelete);

        return card;
    }


    public void handleNewBicycle(ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/jarv/client/views/bicycle-form.fxml"));
            VBox root = loader.load();
            BicycleFormController controller = loader.getController();
            controller.setCustomer(workOrder.getCustomer());
            controller.setOnSuccess(() -> reloadBicycleCombo());
            Stage stage = new Stage();
            stage.setTitle("Nueva Bicicleta");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void reloadBicycleCombo() {
        bicycleCombo.getItems().clear();

        Bicycle noBicycle = new Bicycle();
        noBicycle.setBrand("Sin bicicleta");
        noBicycle.setModel("");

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

    public void handleDeleteWorkOrder(ActionEvent actionEvent) {
        if (AlertManager.showConfirmation("Confirmar borrado", "Borrar Encargo", "¿Deseas borrar este encargo? La acción no se puede deshacer")) {
            Request request = new Request(Operation.DELETE_WORKORDER, workOrder);
            Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
            if (response != null && response.isSuccess()) {
                AlertManager.showInfo("Éxito", "Borrado", "El encargo se ha borrado correctamente");
                AppShell.getInstance().goBack();
            } else {
                AlertManager.showError("Error", "Error al borrar", "No se pudo borrar el encargo");
            }
        }
    }
}

