package com.jarv.client;

import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        AppShell.getInstance().init(stage);
        AppShell.getInstance().loadView(View.LOGIN);
    }

    public static void main(String[] args) {
        launch(args);
    }

}
