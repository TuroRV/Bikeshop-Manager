package com.jarv.client.controller;

import com.jarv.client.AppShell;
import com.jarv.client.View;
import com.jarv.domain.Status;
import com.jarv.domain.WorkOrder;
import com.jarv.protocol.Operation;
import com.jarv.protocol.Request;
import com.jarv.protocol.Response;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

public class CalendarController implements Initializable {

    @FXML
    private GridPane calendarGrid;
    @FXML
    private Label weekLabel;

    private LocalDate currentWeekStart;

    @FXML
    public void initialize(URL url, ResourceBundle resourceBundle) {
        currentWeekStart = LocalDate.now().with(DayOfWeek.MONDAY);
        buildCalendar();
    }

    private void buildCalendar() {
        calendarGrid.getChildren().clear();
        calendarGrid.getRowConstraints().clear();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMM", new Locale("es", "ES"));
        weekLabel.setText(currentWeekStart.format(formatter) + " — " + currentWeekStart.plusDays(6).format(formatter));

        for (int i = 0; i < 7; i++) {
            LocalDate day = currentWeekStart.plusDays(i);
            boolean isToday = day.equals(LocalDate.now());

            String dayName = day.getDayOfWeek()
                    .getDisplayName(TextStyle.SHORT, new Locale("es", "ES"))
                    .toUpperCase();
            Label header = new Label(dayName + "\n" + day.getDayOfMonth());
            header.getStyleClass().add("calendar-day-header");
            if (isToday) header.getStyleClass().add("today");
            header.setMaxWidth(Double.MAX_VALUE);
            GridPane.setFillWidth(header, true);

            VBox column = new VBox();
            column.getStyleClass().add("calendar-day-column");
            column.setMaxHeight(Double.MAX_VALUE);
            GridPane.setFillWidth(column, true);
            GridPane.setVgrow(column, javafx.scene.layout.Priority.ALWAYS);

            ScrollPane scrollPane = new ScrollPane(column);
            scrollPane.setFitToWidth(true);
            scrollPane.setFitToHeight(true);
            scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            scrollPane.getStyleClass().add("calendar-scroll");
            scrollPane.setMaxHeight(Double.MAX_VALUE);
            scrollPane.setMinHeight(400);
            GridPane.setFillWidth(scrollPane, true);
            GridPane.setFillHeight(scrollPane, true);
            GridPane.setVgrow(scrollPane, javafx.scene.layout.Priority.ALWAYS);

            calendarGrid.add(header, i, 0);
            calendarGrid.add(scrollPane, i, 1);

            loadWorkOrdersForDay(day, column);
        }
    }

    private void loadWorkOrdersForDay(LocalDate date, VBox column) {
        Request request = new Request(Operation.GET_WORKORDERS_BY_DATE, date);
        Response response = AppShell.getInstance().getServerConnection().sendRequest(request);

        if (response != null && response.isSuccess()) {
            List<WorkOrder> workOrders = (List<WorkOrder>) response.getData();
            for (WorkOrder wo : workOrders) {
                VBox card = createWorkOrderCard(wo);
                column.getChildren().add(card);
            }
        }
    }

    private VBox createWorkOrderCard(WorkOrder workOrder) {
        VBox card = new VBox();
        card.getStyleClass().add("calendar-card");

        String customerName = workOrder.getCustomer().getName()
                + " " + workOrder.getCustomer().getFirstSurname();
        String bicycle = workOrder.getBicycle() != null ? workOrder.getBicycle().getBrand() + " " + workOrder.getBicycle().getModel() : "Sin bicicleta";
        String time = workOrder.getEstimatedTime() + " min";

        Label customerLabel = new Label(customerName);
        customerLabel.getStyleClass().add("label-subtitle");

        Label bicycleLabel = new Label(bicycle);
        bicycleLabel.getStyleClass().add("label-field");

        Label timeLabel = new Label(time);
        timeLabel.getStyleClass().add("label-muted");

        Label statusLabel = new Label(workOrder.getStatus().getDisplayName());
        statusLabel.getStyleClass().add("label-muted");
        card.getChildren().addAll(customerLabel, bicycleLabel, timeLabel, statusLabel);

        card.setOnMouseClicked(e -> {
            AppShell.getInstance().setSelectedWorkOrder(workOrder);
            AppShell.getInstance().loadContent(View.WORKORDER_DETAIL);
        });

        LocalDate today = LocalDate.now();
        LocalDate estimated = workOrder.getEstimatedDate();
        if (workOrder.getStatus() == Status.FINISHED) {
            card.getStyleClass().add("calendar-card-green");
        } else if (estimated.isBefore(today)) {
            card.getStyleClass().add("calendar-card-red");
        } else if (estimated.isEqual(today)) {
            card.getStyleClass().add("calendar-card-orange");
        }

        card.setOnMouseClicked(e -> {
            AppShell.getInstance().setSelectedWorkOrder(workOrder);
            AppShell.getInstance().loadContent(View.WORKORDER_DETAIL);
        });

        return card;
    }

    @FXML
    private void handlePrevWeek() {
        currentWeekStart = currentWeekStart.minusWeeks(1);
        buildCalendar();
    }

    @FXML
    private void handleNextWeek() {
        currentWeekStart = currentWeekStart.plusWeeks(1);
        buildCalendar();
    }

    @FXML
    private void handleToday() {
        currentWeekStart = LocalDate.now().with(DayOfWeek.MONDAY);
        buildCalendar();
    }
}
