package com.jarv.client;

import com.jarv.domain.User;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class AppShell {

    private static AppShell instance;
    private Stage stage;
    private User loggedUser;
    private ServerConnection serverConnection;

    private AppShell() {
    }

    public static AppShell getInstance() {
        if (instance == null) {
            instance = new AppShell();
        }
        return instance;
    }

    public void init(Stage stage) {
        this.stage = stage;
        this.serverConnection = new ServerConnection();
    }

    public void loadView(View view) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(view.getFxmlPath()));
            Scene scene = new Scene(loader.load());
            stage.setTitle(view.getTitle());
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            System.out.println("Error Cargando la vista");
            e.printStackTrace();
        }
    }

    public User getLoggedUser() {
        return loggedUser;
    }

    public void setLoggedUser(User loggedUser) {
        this.loggedUser = loggedUser;
    }

    public ServerConnection getServerConnection() {
        return serverConnection;
    }

    public Stage getStage() {
        return stage;
    }

}
