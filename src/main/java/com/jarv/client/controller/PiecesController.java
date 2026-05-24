package com.jarv.client.controller;

import com.jarv.client.AppShell;
import com.jarv.client.util.AlertManager;
import com.jarv.domain.Piece;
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

public class PiecesController implements Initializable {
    @FXML
    public TableView<Piece> piecesTable;
    @FXML
    public TableColumn<Piece, String> pieceReferenceCol;
    @FXML
    public TableColumn<Piece, String> pieceNameCol;
    @FXML
    public TableColumn<Piece, String> pieceDescriptionCol;
    @FXML
    public TableColumn<Piece, String> piecePriceCol;
    @FXML
    public TableColumn<Piece, String> pieceStockCol;
    @FXML
    public Button viewPieceDetailButton;
    @FXML
    public Button editPieceButton;
    @FXML
    public Button deletePieceButton;
    @FXML
    public ComboBox<String> searchTypeCombo;
    @FXML
    public TextField searchField;

    private PauseTransition debounce = new PauseTransition(Duration.millis(400));

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        piecesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        pieceReferenceCol.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getId())));
        pieceNameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
        pieceDescriptionCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDescription()));
        piecePriceCol.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getPrice() + " €")));
        pieceStockCol.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getStock())));

        piecesTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            boolean selected = newValue != null;
            viewPieceDetailButton.setDisable(!selected);
            editPieceButton.setDisable(!selected);
            deletePieceButton.setDisable(!selected);
        });

        loadPieces();

        piecesTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && piecesTable.getSelectionModel().getSelectedItem() != null) {
                openPieceForm(piecesTable.getSelectionModel().getSelectedItem(), true);
            }
        });

        searchTypeCombo.getItems().addAll("Nombre", "Referencia");
        searchTypeCombo.getSelectionModel().selectFirst();

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.trim().isEmpty()) {
                loadPieces();
                debounce.stop();
            } else {
                debounce.setOnFinished(e -> performSearch());
                debounce.playFromStart();
            }
        });


    }

    private void performSearch() {
        String searchText = searchField.getText().trim();
        String searchType = searchTypeCombo.getSelectionModel().getSelectedItem();

        List<Piece> allPieces = getAllPieces();
        if (allPieces == null) return;

        List<Piece> filtered = allPieces.stream()
                .filter(p -> {
                    if (searchType.equals("Referencia")) {
                        return String.valueOf(p.getId()).contains(searchText);
                    } else {
                        return p.getName().toLowerCase().contains(searchText.toLowerCase());
                    }
                })
                .toList();

        piecesTable.setItems(FXCollections.observableArrayList(filtered));
    }

    private List<Piece> getAllPieces() {
        Request request = new Request(Operation.GET_ALL_PIECES, null);
        Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
        if (response != null && response.isSuccess()) {
            return (List<Piece>) response.getData();
        }
        return null;
    }

    private void loadPieces() {
        List<Piece> pieces = getAllPieces();
        if (pieces != null) {
            piecesTable.setItems(FXCollections.observableArrayList(pieces));
        }
    }

    @FXML
    public void handleViewPieceDetail(ActionEvent actionEvent) {
        Piece selected = piecesTable.getSelectionModel().getSelectedItem();
        if (selected != null) openPieceForm(selected, true);
    }

    @FXML
    public void handleEditPiece(ActionEvent actionEvent) {
        Piece selected = piecesTable.getSelectionModel().getSelectedItem();
        if (selected != null) openPieceForm(selected, false);
    }

    @FXML
    public void handleDeletePiece(ActionEvent actionEvent) {
        Piece selected = piecesTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            boolean confirmed = AlertManager.showConfirmation("Eliminar Pieza",
                    "¿Está seguro?",
                    "Se eliminará la pieza " + selected.getName() + " permanentemente.");
            if (confirmed) {
                Request request = new Request(Operation.DELETE_PIECE, selected);
                Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
                if (response != null && response.isSuccess()) {
                    AlertManager.showInfo("Éxito", "Pieza eliminada", "La pieza ha sido eliminada correctamente.");
                    loadPieces();
                } else {
                    AlertManager.showError("Error", "Error al eliminar", "No se pudo eliminar la pieza.");
                }
            }
        }
    }

    @FXML
    public void handleNewPiece(ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/jarv/client/views/piece-form.fxml"));
            VBox root = loader.load();
            PieceFormController controller = loader.getController();
            controller.setOnSuccess(this::loadPieces);
            Stage stage = new Stage();
            stage.setTitle("Nueva Pieza");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setWidth(480);
            stage.setResizable(false);
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void openPieceForm(Piece piece, boolean viewOnly) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/jarv/client/views/piece-form.fxml"));
            VBox root = loader.load();
            PieceFormController controller = loader.getController();
            if (viewOnly) {
                controller.setPieceToView(piece);
            } else {
                controller.setPieceToEdit(piece);
                controller.setOnSuccess(this::loadPieces);
            }
            Stage stage = new Stage();
            stage.setTitle(viewOnly ? "Detalle Pieza" : "Editar Pieza");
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
