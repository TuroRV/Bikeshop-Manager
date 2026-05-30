package com.jarv.client.controller;

import com.jarv.client.AppShell;
import com.jarv.client.View;
import com.jarv.client.util.AlertManager;
import com.jarv.domain.*;
import com.jarv.protocol.Operation;
import com.jarv.protocol.Request;
import com.jarv.protocol.Response;
import com.jarv.util.PdfService;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class WorkOrderDetailController implements Initializable {

    @FXML
    public Label titleLabel;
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
    @FXML
    public Label statusLabel;
    @FXML
    public Button advanceStatusButton;
    @FXML
    public Button addPieceButton;
    @FXML
    public Button addLaborButton;
    @FXML
    public Button newBicycleButton;
    public Button exportPdfButton;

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
            Request refreshRequest = new Request(Operation.GET_WORKORDER_BY_ID, workOrder.getId());
            Response refreshResponse = AppShell.getInstance().getServerConnection().sendRequest(refreshRequest);
            if (refreshResponse != null && refreshResponse.isSuccess()) {
                workOrder = (WorkOrder) refreshResponse.getData();
                AppShell.getInstance().setSelectedWorkOrder(workOrder);
            }
            AlertManager.showInfo("Éxito", "Guardado", "Los cambios se han guardado con éxito");
            saveDataButton.setDisable(true);
        } else {
            AlertManager.showError("Conflicto", "Error al guardar", response != null ? response.getErrorMessage() : "Error al guardar");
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
                            if (workOrder.getStatus() != Status.FINISHED) {
                                saveDataButton.setDisable(false);
                            }
                        });
                    } else {
                        Platform.runLater(() -> AlertManager.showError("Sin stock", "No se puede añadir",
                                response != null ? response.getErrorMessage() : "Error al añadir la pieza."));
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
                if (result instanceof Labor labor) {
                    WorkOrderLine line = new WorkOrderLine(workOrder, labor, 1);
                    Request request = new Request(Operation.ADD_LINE, new Object[]{workOrder, line});
                    Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
                    if (response != null && response.isSuccess()) {
                        Platform.runLater(() -> {
                            System.out.println("Platform.runLater ejecutado");
                            loadLines();
                            if (workOrder.getStatus() != Status.FINISHED) {
                                saveDataButton.setDisable(false);
                            }
                        });
                    } else {
                        Platform.runLater(() -> AlertManager.showError("Error", "No se puede añadir",
                                response != null ? response.getErrorMessage() : "Error al añadir la prestación."));
                    }
                }
            });
            Stage stage = new Stage();
            stage.setTitle("Añadir Prestación");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        workOrder = AppShell.getInstance().getSelectedWorkOrder();

        if (workOrder == null) {
            AlertManager.showError("Error", "Encargo no encontrado", "No se ha podido recuperar la información del encargo.");
            AppShell.getInstance().goBack();
            return;
        }

        Request refreshRequest = new Request(Operation.GET_WORKORDER_BY_ID, workOrder.getId());
        Response refreshResponse = AppShell.getInstance().getServerConnection().sendRequest(refreshRequest);
        if (refreshResponse != null && refreshResponse.isSuccess()) {
            workOrder = (WorkOrder) refreshResponse.getData();
            AppShell.getInstance().setSelectedWorkOrder(workOrder);
        } else {
            AlertManager.showError("Error", "Encargo no encontrado", "Este encargo ya no existe.");
            AppShell.getInstance().goBack();
            return;
        }

        refreshUI();

        updateStatusUI();

        estimatedDatePicker.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (workOrder.getStatus() != Status.FINISHED) saveDataButton.setDisable(false);
        });
        commentsField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (workOrder.getStatus() != Status.FINISHED) saveDataButton.setDisable(false);
        });
        bicycleCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (workOrder.getStatus() != Status.FINISHED) saveDataButton.setDisable(false);
        });

        titleLabel.setText("Encargo #" + workOrder.getId());
        customerLabel.setText(workOrder.getCustomer().getName() + " " + workOrder.getCustomer().getFirstSurname());
        estimatedDatePicker.setValue(workOrder.getEstimatedDate());
        commentsField.setText(workOrder.getComments());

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

        reloadBicycleCombo();

        loadLines();

        customerLabel.setOnMouseClicked(e-> {
            AppShell.getInstance().setSelectedCustomer(workOrder.getCustomer());
            AppShell.getInstance().loadContent(View.CUSTOMER_DETAIL);
        });
        customerLabel.setStyle("-fx-cursor: hand; -fx-underline: true;");

    }

    private void loadLines() {
        Request request = new Request(Operation.GET_WORKORDERLINES_BY_WORKORDER, workOrder);
        Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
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
            } else {
                AlertManager.showError("Error", "No se puede añadir",
                        response != null ? response.getErrorMessage() : "Error al modificar la cantidad.");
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
            } else {
                line.setQuantity(line.getQuantity() - 1);
                AlertManager.showError("Sin stock", "No se puede aumentar",
                        response != null ? response.getErrorMessage() : "Error al modificar la cantidad.");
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
                } else {
                    AlertManager.showError("Error", "No se puede añadir",
                            response != null ? response.getErrorMessage() : "Error al eliminar.");
                }
            }
        });

        card.getChildren().addAll(typeLabel, nameLabel, priceLabel,
                btnMinus, quantityLabel, btnPlus, timeLabel, subtotalLabel, btnDelete);

        if (workOrder.getStatus() == Status.FINISHED) {
            btnMinus.setDisable(true);
            btnPlus.setDisable(true);
            btnDelete.setDisable(true);
        }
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


    public void handleAdvanceStatus(ActionEvent actionEvent) {
        Status nextStatus = workOrder.getStatus() == Status.CREATED ? Status.IN_REPAIR : Status.FINISHED;
        String message = nextStatus == Status.IN_REPAIR
                ? "El encargo pasará a estado 'En reparación'. Esta acción no se puede deshacer."
                : "El encargo pasará a estado 'Terminado', y el cliente recibirá el aviso de recogida. Esta acción no se puede deshacer.";

        if (!AlertManager.showConfirmation("Cambiar estado", "¿Está seguro?", message)) return;

        Request request = new Request(Operation.CHANGE_STATUS, new Object[]{workOrder, nextStatus});
        Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
        if (response != null && response.isSuccess()) {
            workOrder.setStatus(nextStatus);
            updateStatusUI();
            loadLines();
        } else {
            AlertManager.showError("Conflicto", "Error al cambiar estado",
                    response != null ? response.getErrorMessage() : "No se pudo cambiar el estado.");
        }
    }

    private void updateStatusUI() {
        Status status = workOrder.getStatus();
        statusLabel.setText(status.getDisplayName());

        boolean isFinished = status == Status.FINISHED;
        boolean isAdmin = AppShell.getInstance().getLoggedUser().getRole().equals(Role.ADMIN);

        if (!isAdmin && status != Status.CREATED) {
            deleteWorkOrderButton.setVisible(false);
            deleteWorkOrderButton.setDisable(true);
            deleteWorkOrderButton.setManaged(false);
        }

        estimatedDatePicker.setDisable(isFinished);
        commentsField.setEditable(!isFinished);
        bicycleCombo.setDisable(isFinished);
        if (isFinished) {
            saveDataButton.setDisable(true);
        }
        newBicycleButton.setDisable(isFinished);
        addPieceButton.setDisable(isFinished);
        addLaborButton.setDisable(isFinished);

        switch (status) {
            case CREATED -> {
                advanceStatusButton.setText("Poner en reparación");
                advanceStatusButton.setVisible(true);
                advanceStatusButton.setManaged(true);
            }
            case IN_REPAIR -> {
                advanceStatusButton.setText("Terminar encargo");
                advanceStatusButton.setVisible(true);
                advanceStatusButton.setManaged(true);
            }
            case FINISHED -> {
                advanceStatusButton.setVisible(false);
                advanceStatusButton.setManaged(false);
            }
        }
    }

    public void handleRefresh(ActionEvent actionEvent) {
        Request refreshRequest = new Request(Operation.GET_WORKORDER_BY_ID, workOrder.getId());
        Response refreshResponse = AppShell.getInstance().getServerConnection().sendRequest(refreshRequest);

        if (refreshResponse != null && refreshResponse.isSuccess()) {
            workOrder = (WorkOrder) refreshResponse.getData();
            AppShell.getInstance().setSelectedWorkOrder(workOrder);

            refreshUI();

            AlertManager.showInfo("Actualizado", "Datos actualizados", "Se han cargado los últimos cambios del servidor.");
        } else {
            AlertManager.showError("Error", "No se pudo actualizar", "El encargo ya no existe o ha sido borrado.");
            AppShell.getInstance().goBack();
        }
    }

    private void refreshUI() {
        titleLabel.setText("Encargo #" + workOrder.getId());
        if (workOrder.getCustomer() != null) {
            customerLabel.setText(workOrder.getCustomer().getName() + " " + workOrder.getCustomer().getFirstSurname());
        } else {
            customerLabel.setText("Sin cliente.");
        }
        estimatedDatePicker.setValue(workOrder.getEstimatedDate());
        commentsField.setText(workOrder.getComments());

        updateStatusUI();
        reloadBicycleCombo();
        loadLines();
    }

    public void handleExportPdf(ActionEvent actionEvent) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Guardar PDF");
        fileChooser.setInitialFileName("encargo_" + workOrder.getId() + ".pdf");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF", "*.pdf"));
        File file = fileChooser.showSaveDialog(exportPdfButton.getScene().getWindow());
        if (file != null) {
            try {
                PdfService.exportWorkOrder(workOrder, file.getAbsolutePath());
                AlertManager.showInfo("Éxito", "PDF Generado", "El PDF se ha exportado correctamente");
            } catch (Exception e) {
                AlertManager.showError("Error", "Error al generar el PDF", "No se ha podido generar el PDF");
                e.printStackTrace();
            }
        }
    }
}

