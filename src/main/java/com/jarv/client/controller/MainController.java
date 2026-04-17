package com.jarv.client.controller;

import com.jarv.App;
import com.jarv.client.AppShell;
import com.jarv.client.View;
import javafx.event.ActionEvent;
import javafx.fxml.Initializable;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

public class MainController implements Initializable {
    public StackPane contentArea;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        Stage stage = AppShell.getInstance().getStage();
        stage.setMaximized(true);
        AppShell.getInstance().setContentArea(contentArea);
        AppShell.getInstance().loadContent(View.CALENDAR);

    }

    public void handleCalendario(ActionEvent actionEvent) {
        AppShell.getInstance().loadContent(View.CALENDAR);
    }

    public void handleCustomers(ActionEvent actionEvent) {
        AppShell.getInstance().loadContent(View.CUSTOMERS);
    }
}
