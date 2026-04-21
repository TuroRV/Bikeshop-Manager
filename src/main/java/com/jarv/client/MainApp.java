package com.jarv.client;

import javafx.application.Application;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.util.Objects;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {

        stage.getIcons().add(new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/logo-no-background-black-r.png"))));
        AppShell.getInstance().init(stage);
        AppShell.getInstance().loadView(View.LOGIN);

    }

    public static void main(String[] args) {
        launch(args);
    }

}
