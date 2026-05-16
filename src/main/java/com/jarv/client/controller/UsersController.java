package com.jarv.client.controller;

import com.jarv.client.AppShell;
import com.jarv.client.util.AlertManager;
import com.jarv.domain.User;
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

public class UsersController implements Initializable {

    @FXML
    public TableView<User> userTable;
    @FXML
    public TableColumn<User, String> nameCol;
    @FXML
    public TableColumn<User, String> firstSurnameCol;
    @FXML
    public TableColumn<User, String> secondSurnameCol;
    @FXML
    public TableColumn<User, String> usernameCol;
    @FXML
    public TableColumn<User, String> roleCol;
    @FXML
    public Button editUserButton;
    @FXML
    public Button deleteUserButton;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        userTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        userTable.setPlaceholder(new Label("No hay usuarios registrados"));

        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
        firstSurnameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFirstSurname()));
        secondSurnameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSecondSurname()));
        usernameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getUsername()));
        roleCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRole().toString()));

        userTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean selected = newVal != null;
            editUserButton.setDisable(!selected);
            deleteUserButton.setDisable(!selected);
        });

        loadUsers();
    }

    private void loadUsers() {
        Request request = new Request(Operation.GET_ALL_USERS, null);
        Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
        if (response != null && response.isSuccess()) {
            List<User> users = (List<User>) response.getData();
            userTable.setItems(FXCollections.observableArrayList(users));
        }
    }

    @FXML
    public void handleNewUser(ActionEvent actionEvent) {
        openUserForm(null);
    }

    @FXML
    public void handleEditUser(ActionEvent actionEvent) {
        User selected = userTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            openUserForm(selected);
        }
    }

    @FXML
    public void handleDeleteUser(ActionEvent actionEvent) {
        User selected = userTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            boolean confirmed = AlertManager.showConfirmation(
                    "Eliminar Usuario",
                    "¿Está seguro? Esta acción no se puede deshacer",
                    "Se eliminará al usuario " + selected.getUsername() + " permanentemente."
            );
            if (confirmed) {
                Request request = new Request(Operation.DELETE_USER, selected);
                Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
                if (response != null && response.isSuccess()) {
                    AlertManager.showInfo("Éxito", "Usuario eliminado", "El usuario ha sido eliminado correctamente.");
                    loadUsers();
                } else {
                    AlertManager.showError("Error", "Error al eliminar", "No se pudo eliminar el usuario.");
                }
            }
        }
    }

    private void openUserForm(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/jarv/client/views/user-form.fxml"));
            VBox root = loader.load();
            UserFormController controller = loader.getController();
            if (user != null) {
                controller.setUserToEdit(user);
            }
            controller.setOnSuccess(this::loadUsers);
            Stage stage = new Stage();
            stage.setTitle(user != null ? "Editar Usuario" : "Nuevo Usuario");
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