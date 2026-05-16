package com.jarv.client.controller;

import com.jarv.client.AppShell;
import com.jarv.client.View;
import com.jarv.client.util.AlertManager;
import com.jarv.domain.Customer;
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

public class CustomersController implements Initializable {

    @FXML
    public Button editCustomerButton;
    @FXML
    public Button deleteCustomerButton;
    @FXML
    public TableView<Customer> customerTable;
    @FXML
    public Button newCustomerButton;
    @FXML
    public ComboBox<String> searchTypeCombo;
    @FXML
    public TextField searchField;
    @FXML
    public TableColumn<Customer, String> nameCol;
    @FXML
    public TableColumn<Customer, String> firstSurnameCol;
    @FXML
    public TableColumn<Customer, String> secondSurnameCol;
    @FXML
    public TableColumn<Customer, String> phoneCol;
    @FXML
    public TableColumn<Customer, String> emailCol;
    @FXML
    public TableColumn<Customer, String> addressCol;
    @FXML
    public Button viewDetailButton;

    private PauseTransition debounce = new PauseTransition(Duration.millis(400));

    public void handleNewCustomer(ActionEvent actionEvent) {
        openCustomerForm(null);
    }

    public void handleEditCustomer(ActionEvent actionEvent) {
        Customer selectedCustomer = customerTable.getSelectionModel().getSelectedItem();
        if (selectedCustomer != null) {
            openCustomerForm(selectedCustomer);
        }
    }

    public void handleDeleteCustomer(ActionEvent actionEvent) {
        Customer selectedCustomer = customerTable.getSelectionModel().getSelectedItem();
        if (selectedCustomer != null) {
            boolean confirmed = AlertManager.showConfirmation("Eliminar Cliente", "¿Está seguro? Esta acción no se puede deshacer", "Se eliminará a " + selectedCustomer.getName() + " " + selectedCustomer.getFirstSurname() + ", sus bicicletas, y encargos asociados permanentemente.");
            if (confirmed) {
                Request request = new Request(Operation.DELETE_CUSTOMER, selectedCustomer);
                Response response = AppShell.getInstance().getServerConnection().sendRequest(request);

                if (response != null && response.isSuccess()) {
                    AlertManager.showInfo("Éxito", "Cliente eliminado", "El cliente ha sido eliminado correctamente.");
                    performSearch();
                } else {
                    AlertManager.showError("Error", "Error al eliminar", "No se pudo eliminar al cliente.");
                }
            }
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        if (!AppShell.getInstance().getLoggedUser().getRole().equals(Role.ADMIN)) {
            deleteCustomerButton.setDisable(true);
            deleteCustomerButton.setManaged(false);
        }

        customerTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        customerTable.setPlaceholder(new Label("Escriba en la barra superior para buscar clientes"));

        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
        firstSurnameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFirstSurname()));
        secondSurnameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSecondSurname()));
        phoneCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPhoneNumber()));
        emailCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEmail()));
        addressCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getAddress()));

        searchTypeCombo.getItems().addAll("Nombre", "Email", "Teléfono");
        searchTypeCombo.getSelectionModel().selectFirst();

        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            debounce.setOnFinished(e -> performSearch());
            debounce.playFromStart();
        });

        customerTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            boolean selected = newValue != null;
            viewDetailButton.setDisable(!selected);
            editCustomerButton.setDisable(!selected);
            deleteCustomerButton.setDisable(!selected);
        });

        customerTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && customerTable.getSelectionModel().getSelectedItem() != null) {
                openCustomerDetail(customerTable.getSelectionModel().getSelectedItem());
            }
        });

        if (!AppShell.getInstance().getLoggedUser().getRole().equals(Role.ADMIN)) {
            deleteCustomerButton.setVisible(false);
        }

        performSearch();
    }

    private void openCustomerDetail(Customer selectedCustomer) {
        AppShell.getInstance().setSelectedCustomer(selectedCustomer);
        AppShell.getInstance().loadContent(View.CUSTOMER_DETAIL);
    }

    private void performSearch() {
        String searchText = searchField.getText().trim();
        String searchType = searchTypeCombo.getSelectionModel().getSelectedItem();
        Request request;

        if (searchText.isEmpty()) {
            request = new Request(Operation.GET_ALL_CUSTOMERS, null);
        } else {
            Operation operation;
            switch (searchType) {
                case "Email" -> operation = Operation.GET_CUSTOMER_BY_EMAIL;
                case "Teléfono" -> operation = Operation.GET_CUSTOMER_BY_PHONE;
                default -> operation = Operation.GET_CUSTOMER_BY_NAME;
            }
            request = new Request(operation, searchText);
        }

        Response response = AppShell.getInstance().getServerConnection().sendRequest(request);
        if (response != null && response.isSuccess()) {
            List<Customer> customers = (List<Customer>) response.getData();
            customerTable.setItems(FXCollections.observableArrayList(customers));
        } else {
            customerTable.setItems(FXCollections.emptyObservableList());
        }
    }

    private void openCustomerForm(Customer customer) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/jarv/client/views/customer-form.fxml"));
            VBox root = loader.load();
            CustomerFormController controller = loader.getController();
            if (customer != null) {
                controller.setCustomerToEdit(customer);
            }
            controller.setOnSuccess(() -> performSearch());
            Stage stage = new Stage();
            stage.setTitle(customer != null ? "Editar Cliente" : "Nuevo Cliente");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setWidth(480);
            stage.setResizable(false);
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void handleViewDetail(ActionEvent actionEvent) {
        Customer selectedCustomer = customerTable.getSelectionModel().getSelectedItem();
        if (selectedCustomer != null) {
            openCustomerDetail(selectedCustomer);
        }

    }
}
