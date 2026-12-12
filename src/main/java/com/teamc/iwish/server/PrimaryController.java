package com.teamc.iwish.server;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class PrimaryController {

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm");

    @FXML
    private Label portBadge;
    @FXML
    private Label serverStatusTitle;
    @FXML
    private Label serverStatusDescription;
    @FXML
    private Button serverControlButton;
    @FXML
    private Label registeredUsersValue;
    @FXML
    private Label onlineClientsValue;
    @FXML
    private Label giftsCompletedValue;
    @FXML
    private Label wishesInListsValue;
    @FXML
    private VBox onlineUsersBox;
    @FXML
    private VBox recentActivityBox;
    @FXML
    private Button navDashboard;
    @FXML
    private Button navProducts;
    @FXML
    private VBox dashboardView;
    @FXML
    private VBox productsView;

    public void initialize() {
        updateServerStatus(
                App.isServerRunning(),
                App.getServerPort()
        );

        showDashboard();

        addActivity("Dashboard initialized");
    }

    @FXML
    private void showDashboard() {
        showView(dashboardView, navDashboard);
    }

    @FXML
    private void showProducts() {
        showView(productsView, navProducts);
    }

    private void showView(VBox target, Button activeButton) {
        setViewVisible(dashboardView, target == dashboardView);
        setViewVisible(productsView, target == productsView);

        setNavActive(navDashboard, activeButton == navDashboard);
        setNavActive(navProducts, activeButton == navProducts);
    }

    private void setViewVisible(VBox view, boolean visible) {
        view.setVisible(visible);
        view.setManaged(visible);
    }

    private void setNavActive(Button button, boolean active) {
        button.getStyleClass().remove("nav-button-active");
        if (active) {
            button.getStyleClass().add("nav-button-active");
        }
    }
    
    @FXML
    private void handleToggleServer() {
        serverControlButton.setDisable(true);

        if (App.isServerRunning()) {
            stopServer();
        } else {
            startServer();
        }
    }

    private void startServer() {
        serverStatusTitle.setText("Starting server...");
        serverStatusDescription.setText(
                "Initializing application server."
        );

        addActivity("Starting server");
        Thread thread = new Thread(() -> {
            try {
                App.startServer(this::log);
                Platform.runLater(() -> {
                    updateServerStatus(
                            true,
                            App.getServerPort()
                    );
                    addActivity(
                            "Server started on port "
                            + App.getServerPort()
                    );
                });
            } catch (IOException | RuntimeException ex) {
                log("Server startup failed: " + ex.getMessage());
                Platform.runLater(() -> {
                    updateServerStatus(false, -1);
                    serverStatusDescription.setText(
                            "Unable to start server."
                    );
                });
            }
        });

        thread.setDaemon(true);
        thread.start();
    }

    private void stopServer() {
        serverStatusTitle.setText("Stopping server...");
        serverStatusDescription.setText(
                "Closing active server."
        );

        Thread thread = new Thread(() -> {
            try {
                App.stopServer();
                Platform.runLater(() -> {
                    updateServerStatus(false, -1);
                    addActivity("Server stopped");
                });
            } catch (RuntimeException ex) {
                Platform.runLater(() -> {
                    addActivity(
                            "Server shutdown failed: "
                            + ex.getMessage()
                    );
                    updateServerStatus(
                            App.isServerRunning(),
                            App.getServerPort()
                    );
                });
            }
        });

        thread.setDaemon(true);
        thread.start();
    }

    private void updateServerStatus(boolean online, int port) {
        if (online) {
            portBadge.setText("Port " + port + " • Active");
            serverStatusTitle.setText("Running on port " + port);
            serverStatusDescription.setText(
                    "Clients can sign in and sync wishlists right now."
            );
            serverControlButton.setText("Stop server");
            serverControlButton.getStyleClass().remove("btn-primary");

            if (!serverControlButton.getStyleClass()
                    .contains("btn-danger")) {
                serverControlButton.getStyleClass().add("btn-danger");
            }
        } else {
            portBadge.setText("Port " + App.PORT + " • Offline");
            serverStatusTitle.setText("Server is offline");
            serverStatusDescription.setText(
                    "Start the server to allow clients to connect."
            );
            serverControlButton.setText("Start server");
            serverControlButton.getStyleClass().remove("btn-danger");

            if (!serverControlButton.getStyleClass()
                    .contains("btn-primary")) {
                serverControlButton.getStyleClass().add("btn-primary");
            }
        }
        serverControlButton.setDisable(false);
    }

    public void log(String message) {
        Platform.runLater(() -> addActivity(message));
    }

    private void addActivity(String message) {
        String time = LocalDateTime.now().format(TIME_FORMAT);

        Label activity = new Label(time + "  " + message);
        activity.getStyleClass().add("activity-item");
        activity.setWrapText(true);
        activity.setMaxWidth(Double.MAX_VALUE);

        recentActivityBox.getChildren().removeIf(
                node -> node instanceof Label label
                        && label.getStyleClass().contains("empty-state")
        );

        recentActivityBox.getChildren().add(0, activity);
        while (recentActivityBox.getChildren().size() > 30) {
            recentActivityBox.getChildren().remove(
                    recentActivityBox.getChildren().size() - 1
            );
        }
    }

    @FXML
    private void handleClearActivity() {
        recentActivityBox.getChildren().clear();
        addActivity("Activity history cleared");
    }

    public void addOnlineUser(String name, String ipAddress, String connectedAt) {
        Platform.runLater(() -> {
            onlineUsersBox.getChildren().removeIf(
                    node -> node instanceof Label label
                            && label.getStyleClass().contains("empty-state")
            );

            HBox row = new HBox(15);
            row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            row.getStyleClass().add("user-row");

            Label nameLabel = new Label(name);
            Label ipLabel = new Label(ipAddress);
            Label timeLabel = new Label(connectedAt);

            nameLabel.getStyleClass().add("user-name");
            ipLabel.getStyleClass().add("user-info");
            timeLabel.getStyleClass().add("user-info");

            nameLabel.setMaxWidth(Double.MAX_VALUE);
            ipLabel.setMaxWidth(Double.MAX_VALUE);
            timeLabel.setMaxWidth(Double.MAX_VALUE);

            HBox.setHgrow(nameLabel, Priority.ALWAYS);
            HBox.setHgrow(ipLabel, Priority.ALWAYS);
            HBox.setHgrow(timeLabel, Priority.ALWAYS);

            row.getChildren().addAll(nameLabel, ipLabel, timeLabel);

            onlineUsersBox.getChildren().add(row);
            onlineClientsValue.setText(
                    String.valueOf(onlineUsersBox.getChildren().size())
            );
        });
    }

    public void removeOnlineUser(String name) {
        Platform.runLater(() -> {
            onlineUsersBox.getChildren().removeIf(node ->
                    node instanceof HBox row
                    && !row.getChildren().isEmpty()
                    && row.getChildren().get(0) instanceof Label label
                    && label.getText().equals(name)
            );
            onlineClientsValue.setText(
                    String.valueOf(onlineUsersBox.getChildren().size())
            );
        });
    }

    public void updateStatistics(
            int registeredUsers,
            int onlineClients,
            int giftsCompleted,
            int wishesInLists
    ) {
        Platform.runLater(() -> {
            registeredUsersValue.setText(String.valueOf(registeredUsers));
            onlineClientsValue.setText(String.valueOf(onlineClients));
            giftsCompletedValue.setText(String.valueOf(giftsCompleted));
            wishesInListsValue.setText(String.valueOf(wishesInLists));
        });
    }
}