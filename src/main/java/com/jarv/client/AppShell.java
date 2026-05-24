package com.jarv.client;

import com.jarv.domain.Bicycle;
import com.jarv.domain.Customer;
import com.jarv.domain.User;
import com.jarv.domain.WorkOrder;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.util.Stack;

public class AppShell {

    private static AppShell instance;
    private Stage stage;
    private User loggedUser;
    private Customer selectedCustomer;
    private Bicycle selectedBicycle;
    private WorkOrder selectedWorkOrder;
    private ServerConnection serverConnection;
    private StackPane contentArea;

    private View currentView;
    private final Stack<HistoryEntry> navigationStack = new Stack<>();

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

    public void loadContent(View view) {

        if (currentView != null) {
            navigationStack.push(new HistoryEntry(currentView,selectedWorkOrder,selectedCustomer,selectedBicycle));
        }
        currentView = view;

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(view.getFxmlPath()));
            Node content = loader.load();

            content.setOpacity(0);
            content.setTranslateX(30);
            contentArea.getChildren().setAll(content);

            FadeTransition fade = new FadeTransition(Duration.millis(250), content);
            fade.setFromValue(0);
            fade.setToValue(1);

            TranslateTransition slide = new TranslateTransition(Duration.millis(250), content);
            slide.setFromX(30);
            slide.setToX(0);
            slide.setInterpolator(Interpolator.EASE_OUT);

            ParallelTransition parallelTransition = new ParallelTransition(fade, slide);

            parallelTransition.play();

        } catch (IOException e) {
            System.out.println("Error cargando el contenido: " + view.getFxmlPath());
            e.printStackTrace();
        }
    }

    public void goBack() {
        if (!navigationStack.isEmpty()) {
            HistoryEntry entry = navigationStack.pop();
            currentView = entry.view;
            selectedWorkOrder = entry.workOrder;
            selectedCustomer = entry.customer;
            selectedBicycle = entry.bicycle;
            loadContentWithoutHistory(currentView);
        }
    }

    private void loadContentWithoutHistory(View view) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(view.getFxmlPath()));
            Node content = loader.load();
            content.setOpacity(0);
            content.setTranslateX(30);
            contentArea.getChildren().setAll(content);
            FadeTransition fade = new FadeTransition(Duration.millis(250), content);
            fade.setFromValue(0);
            fade.setToValue(1);
            TranslateTransition slide = new TranslateTransition(Duration.millis(250), content);
            slide.setFromX(30);
            slide.setToX(0);
            slide.setInterpolator(Interpolator.EASE_OUT);
            new ParallelTransition(fade, slide).play();
        } catch (IOException e) {
            System.out.println("Error cargando el contenido: " + view.getFxmlPath());
            e.printStackTrace();
        }
    }

    public void clearHistory() {
        navigationStack.clear();
        currentView = null;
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

    public Customer getSelectedCustomer() {
        return selectedCustomer;
    }

    public void setSelectedCustomer(Customer selectedCustomer) {
        this.selectedCustomer = selectedCustomer;
    }

    public void setSelectedBicycle(Bicycle selectedBicycle) {
        this.selectedBicycle = selectedBicycle;
    }

    public Bicycle getSelectedBicycle() {
        return selectedBicycle;
    }

    public WorkOrder getSelectedWorkOrder() {
        return selectedWorkOrder;
    }

    public void setSelectedWorkOrder(WorkOrder selectedWorkOrder) {
        this.selectedWorkOrder = selectedWorkOrder;
    }

    private static class HistoryEntry {
        View view;
        WorkOrder workOrder;
        Customer customer;
        Bicycle bicycle;

        HistoryEntry(View view, WorkOrder workOrder, Customer customer, Bicycle bicycle) {
            this.view = view;
            this.workOrder = workOrder;
            this.customer = customer;
            this.bicycle = bicycle;
        }
    }

}
