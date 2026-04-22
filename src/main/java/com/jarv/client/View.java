package com.jarv.client;

public enum View {
    LOGIN("/com/jarv/client/views/login.fxml", "Bikeshop Manager - Login"),
    MAIN("/com/jarv/client/views/main.fxml", "Bikeshop Manager - Main"),
    CALENDAR("/com/jarv/client/views/calendar.fxml", "Bikeshop Manager - Calendar"),
    CUSTOMERS("/com/jarv/client/views/customers.fxml", "Bikeshop Manager - Customers"),
    CUSTOMER_DETAIL("/com/jarv/client/views/customer-detail.fxml", "Bikeshop Manager - Customer-Detail"),
    USERS("/com/jarv/client/views/users.fxml", "Bikeshop Manager - Users"),
    CUSTOMER_WORKORDERS("/com/jarv/client/views/customer-workorders.fxml", "Bikeshop Manager - Customer-Workorders");


    private final String fxmlPath;
    private final String title;

    View(String fxmlPath, String title) {
        this.fxmlPath = fxmlPath;
        this.title = title;
    }

    public String getFxmlPath() {
        return fxmlPath;
    }

    public String getTitle() {
        return title;
    }
}
