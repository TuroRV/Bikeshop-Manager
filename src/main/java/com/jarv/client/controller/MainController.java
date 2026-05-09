package com.jarv.client.controller;

import com.jarv.client.AppShell;
import com.jarv.client.View;
import com.jarv.client.util.AlertManager;
import com.jarv.domain.Role;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class MainController implements Initializable {
    @FXML
    public StackPane contentArea;
    @FXML
    public Label loggedUserLabel;
    @FXML
    public Button profileButton;
    @FXML
    public Button logoutButton;
    @FXML
    public ImageView logoImage;
    @FXML
    public Button usersButton;
    @FXML
    public Region usersDivider;
    @FXML
    public Button piezasButton;
    @FXML
    public Button laborButton;
    @FXML
    public Region laborDivider;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        if (!AppShell.getInstance().getLoggedUser().getRole().equals(Role.ADMIN)) {
            usersButton.setVisible(false);
            usersButton.setManaged(false);
            laborButton.setVisible(false);
            laborButton.setManaged(false);
            laborDivider.setVisible(false);
            laborDivider.setManaged(false);



        }

        Stage stage = AppShell.getInstance().getStage();
        stage.setMaximized(true);
        AppShell.getInstance().setContentArea(contentArea);

        loggedUserLabel.setText(AppShell.getInstance().getLoggedUser().getUsername());
        logoImage.setOnMouseClicked(e -> AppShell.getInstance().loadContent(View.CALENDAR));

        Platform.runLater(() -> AppShell.getInstance().loadContent(View.CALENDAR));


    }

    public void handleCalendar(ActionEvent actionEvent) {
        AppShell.getInstance().clearHistory();
        AppShell.getInstance().loadContent(View.CALENDAR);
    }

    public void handleCustomers(ActionEvent actionEvent) {
        AppShell.getInstance().clearHistory();
        AppShell.getInstance().loadContent(View.CUSTOMERS);
    }

    public void handleProfile(ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/jarv/client/views/profile.fxml"));
            VBox root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Mi Perfil");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    public void handleLogout(ActionEvent actionEvent) {
        if (AlertManager.showConfirmation("Cerrar Sesión", "Confirme cierre de sesión", "¿Desea cerrar sesión?")) {

            AppShell.getInstance().setLoggedUser(null);
            AppShell.getInstance().loadView(View.LOGIN);
        }
    }

    public void handleUsers(ActionEvent actionEvent) {
        AppShell.getInstance().clearHistory();

        AppShell.getInstance().loadContent(View.USERS);
    }

    public void handlePieces(ActionEvent actionEvent) {
        AppShell.getInstance().clearHistory();

        AppShell.getInstance().loadContent(View.PIECES);
    }

    public void handleLabor(ActionEvent actionEvent) {
        AppShell.getInstance().clearHistory();

        AppShell.getInstance().loadContent(View.LABOR);
    }

    public void handleBicycles(ActionEvent actionEvent) {
        AppShell.getInstance().clearHistory();

        AppShell.getInstance().loadContent(View.BICYCLES);
    }

    public void handleWorkorders(ActionEvent actionEvent) {
        AppShell.getInstance().clearHistory();

        AppShell.getInstance().loadContent(View.WORKORDERS);
    }
}
