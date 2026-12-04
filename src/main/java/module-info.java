module com.teamc.iwish.server {
    requires javafx.controls;
    requires javafx.fxml;
    requires jdk.httpserver;
    requires java.sql;
    requires java.net.http;

    opens com.teamc.iwish.server to javafx.fxml;
    opens com.teamc.iwish.server.model to com.google.gson;
    exports com.teamc.iwish.server;
    requires com.google.gson;
}
