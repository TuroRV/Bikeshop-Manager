package com.jarv.client;

public enum View {
    LOGIN("/com/jarv/client/views/login.fxml", "Bikeshop Manager - Login"),
    MAIN("/com/jarv/client/views/main.fxml", "Bikeshop Manager"),
    CALENDAR("/com/jarv/client/views/calendar.fxml", "Bikeshop Manager - Calendario"),
    CUSTOMERS("/com/jarv/client/views/customers.fxml", "Bikeshop Manager - Clientes"),
    CUSTOMER_DETAIL("/com/jarv/client/views/customer-detail.fxml", "Bikeshop Manager - Detalle Cliente"),
    USERS("/com/jarv/client/views/users.fxml", "Bikeshop Manager - Gestión Usuarios"),
    CUSTOMER_WORKORDERS("/com/jarv/client/views/customer-workorders.fxml", "Bikeshop Manager - Encargos por cliente"),
    PIECES("/com/jarv/client/views/pieces.fxml", "Bikeshop Manager - Piezas"),
    LABOR("/com/jarv/client/views/labor.fxml", "Bikeshop Manager - Prestaciones"),
    BICYCLES("/com/jarv/client/views/bicycles.fxml", "Bikeshop Manager - Bicicletas"),
    BICYCLE_DETAIL("/com/jarv/client/views/bicycle-detail.fxml", "Bikeshop Manager - Detalle Bicicleta"),
    WORKORDERS("/com/jarv/client/views/workorders.fxml", "Bikeshop Manager - Encargos"),
    WORKORDER_FORM("/com/jarv/client/views/workorder-form.fxml", "Bikeshop Manager - Nuevo Encargo"),
    WORKORDER_DETAIL("/com/jarv/client/views/workorder-detail.fxml", "Bikeshop Manager - Detalle Encargo");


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
