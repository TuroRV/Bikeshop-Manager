package com.jarv.client.controller;

import com.jarv.client.AppShell;
import com.jarv.domain.Labor;
import com.jarv.domain.Piece;
import com.jarv.protocol.Operation;
import com.jarv.protocol.Request;
import com.jarv.protocol.Response;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.function.Consumer;

public class SearchDialogController implements Initializable {

    @FXML
    public Label titleLabel;
    @FXML
    public ComboBox<String> searchTypeCombo;
    @FXML
    public TextField searchField;
    @FXML
    public TableView<Object> resultsTable;
    @FXML
    public TableColumn<Object, String> idCol;
    @FXML
    public TableColumn<Object, String> nameCol;
    @FXML
    public TableColumn<Object, String> priceCol;
    @FXML
    public Button selectButton;

    private Consumer<Object> onSelect;
    private boolean isPiece;
    private final PauseTransition debounce = new PauseTransition(Duration.millis(400));

    public void handleCancel(ActionEvent actionEvent) {
        Stage stage = (Stage) resultsTable.getScene().getWindow();
        stage.close();
    }

    public void handleSelect(ActionEvent actionEvent) {
        Object selected = resultsTable.getSelectionModel().getSelectedItem();
        if (selected != null && onSelect != null) {
            onSelect.accept(selected);
            Stage stage = (Stage) resultsTable.getScene().getWindow();
            stage.close();
        }
    }

    @FXML
    public void handleSearch(ActionEvent actionEvent) {
        performSearch();
    }

    public void setOnSelect(Consumer<Object> onSelect) {
        this.onSelect = onSelect;
    }

    public void setType(boolean isPiece) {
        this.isPiece = isPiece;
        titleLabel.setText(isPiece ? "Añadir pieza:" : "Añadir prestación:");
        searchTypeCombo.getItems().addAll("Nombre", "Referencia");
        searchTypeCombo.getSelectionModel().selectFirst();
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        resultsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        resultsTable.setPlaceholder(new Label("Busca por nombre o referencia"));

        idCol.setCellValueFactory(data -> {
            if (data.getValue() instanceof Piece p) return new SimpleStringProperty(String.valueOf(p.getId()));
            if (data.getValue() instanceof Labor l) return new SimpleStringProperty(String.valueOf(l.getId()));
            return new SimpleStringProperty("");
        });
        nameCol.setCellValueFactory(data -> {
            if (data.getValue() instanceof Piece p) return new SimpleStringProperty(p.getName());
            if (data.getValue() instanceof Labor l) return new SimpleStringProperty(l.getName());
            return new SimpleStringProperty("");
        });
        priceCol.setCellValueFactory(data -> {
            if (data.getValue() instanceof Piece p) return new SimpleStringProperty(p.getPrice() + " €");
            if (data.getValue() instanceof Labor l) return new SimpleStringProperty(l.getPrice() + " €");
            return new SimpleStringProperty("");
        });

        resultsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) ->
                selectButton.setDisable(newVal == null));

        searchField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                performSearch();
            }
        });

        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.trim().isEmpty()) {
                resultsTable.setItems(FXCollections.emptyObservableList());
                debounce.stop();
            } else {
                debounce.setOnFinished(e -> new Thread(this::performSearch).start());
                debounce.playFromStart();
            }
        });
    }

    private void performSearch() {
        String text = searchField.getText().trim();
        if (text.isEmpty()) return;

        String type = searchTypeCombo.getSelectionModel().getSelectedItem();
        Request request;

        if (isPiece) {
            if ("Referencia".equals(type)) {
                try {
                    request = new Request(Operation.GET_PIECE_BY_ID, Long.parseLong(text));
                } catch (NumberFormatException e) {
                    return;
                }
            } else {
                request = new Request(Operation.GET_PIECE_BY_NAME, text);
            }
        } else {
            if ("Referencia".equals(type)) {
                try {
                    request = new Request(Operation.GET_LABOR_BY_ID, Long.parseLong(text));
                } catch (NumberFormatException e) {
                    return;
                }
            } else {
                request = new Request(Operation.GET_LABOR_BY_NAME, text);
            }
        }

        Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
        if (response != null && response.isSuccess()) {
            Object data = response.getData();
            if (data instanceof List<?> list) {
                Platform.runLater(() ->
                        resultsTable.setItems(FXCollections.observableArrayList((List<Object>) list)));
            } else {
                Platform.runLater(() ->
                        resultsTable.setItems(FXCollections.observableArrayList(data)));
            }
        }
    }
}