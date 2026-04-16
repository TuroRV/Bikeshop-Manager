package com.jarv.client.controller;

import com.jarv.client.AppShell;
import javafx.fxml.Initializable;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

public class MainController implements Initializable {
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        Stage stage = AppShell.getInstance().getStage();
        stage.setMaximized(true);
    }
}
