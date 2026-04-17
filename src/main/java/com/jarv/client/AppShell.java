package com.jarv.client;

import com.jarv.domain.User;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;

public class AppShell {

    private static AppShell instance;
    private Stage stage;
    private User loggedUser;
    private ServerConnection serverConnection;
    private StackPane contentArea;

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

    public void loadContent(View view){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(view.getFxmlPath()));
            Node content = loader.load();
            contentArea.getChildren().setAll(content);

        } catch (IOException e) {
            System.out.println("Error cargando el contenido: " + view.getFxmlPath());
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

    public StackPane getContentArea() {
        return contentArea;
    }

    public void setContentArea(StackPane contentArea) {
        this.contentArea = contentArea;
    }
}
