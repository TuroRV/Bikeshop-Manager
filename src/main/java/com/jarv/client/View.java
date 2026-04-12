package com.jarv.client;

public enum View {
    LOGIN("/com/jarv/client/views/login.fxml", "Bikeshop Manager - Login"),
    MAIN("/com/jarv/client/views/main.fxml", "Bikeshop Manager - Main");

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
