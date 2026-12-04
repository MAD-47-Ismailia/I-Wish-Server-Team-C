package com.teamc.iwish.server;

import java.io.IOException;
import javafx.fxml.FXML;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import javafx.application.Platform;
import javafx.scene.control.Alert;

public class PrimaryController {

    @FXML
    private void switchToSecondary() throws IOException {
        App.setRoot("secondary");
        
    }
    
    @FXML
    private void loadUsers() throws Exception {
    HttpClient client = HttpClient.newHttpClient();
    HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:8000/users")).build();
    String body = client.send(request, HttpResponse.BodyHandlers.ofString()).body();

    Alert alert = new Alert(Alert.AlertType.INFORMATION, body);
    alert.setTitle("Users");
    alert.setHeaderText("Users");
    alert.getDialogPane().setStyle("-fx-background-color: #e8f4ff;");
    alert.getDialogPane().lookup(".header-panel .label").setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
    alert.setGraphic(null);
    alert.show();
}
}
