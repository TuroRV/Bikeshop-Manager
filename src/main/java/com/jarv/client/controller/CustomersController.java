package com.jarv.client.controller;

import com.jarv.App;
import com.jarv.client.AppShell;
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
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.util.Duration;

import java.net.URL;
import java.util.ArrayList;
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
    public TableColumn<Customer,String> nameCol;
    @FXML
    public TableColumn<Customer,String> firstSurnameCol;
    @FXML
    public TableColumn<Customer, String> secondSurnameCol;
    @FXML
    public TableColumn<Customer, String> phoneCol;
    @FXML
    public TableColumn<Customer, String> emailCol;
    @FXML
    public TableColumn<Customer, String> addressCol;

    private PauseTransition debounce = new PauseTransition(Duration.millis(400));

    public void handleNewCustomer(ActionEvent actionEvent) {
    }

    public void handleEditCustomer(ActionEvent actionEvent) {
    }

    public void handleDeleteCustomer(ActionEvent actionEvent) {
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        customerTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
        firstSurnameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFirstSurname()));
        secondSurnameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSecondSurname()));
        phoneCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPhoneNumber()));
        emailCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEmail()));
        addressCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getAddress()));

        searchTypeCombo.getItems().addAll("Nombre", "Email", "Teléfono");
        searchTypeCombo.getSelectionModel().selectFirst();

        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.trim().isEmpty()){
                customerTable.setItems(FXCollections.emptyObservableList());
                debounce.stop();
            } else {
                debounce.setOnFinished(e -> performSearch());
                debounce.playFromStart();
            }
        });

        customerTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            boolean selected = newValue != null;
            editCustomerButton.setDisable(!selected);
            deleteCustomerButton.setDisable(!selected);
        });

        if (!AppShell.getInstance().getLoggedUser().getRole().equals(Role.ADMIN)) {
            deleteCustomerButton.setVisible(false);
        }
    }

    private void performSearch() {
        String searchText = searchField.getText().trim();
        String searchType = searchTypeCombo.getSelectionModel().getSelectedItem();
        Operation operation;

        switch (searchType){
            case "Email" -> operation = Operation.GET_CUSTOMER_BY_EMAIL;
            case "Teléfono" -> operation = Operation.GET_CUSTOMER_BY_PHONE;
            default -> operation = Operation.GET_CUSTOMER_BY_NAME;
        }

        Request request = new Request(operation,searchText);
        Response response = AppShell.getInstance().getServerConnection().sendRequest(request);

        if (response != null && response.isSuccess()){
            List<Customer> customers = (List<Customer>) response.getData();
            customerTable.setItems(FXCollections.observableArrayList(customers));
        } else {
            customerTable.setItems(FXCollections.emptyObservableList());
        }
    }
}
