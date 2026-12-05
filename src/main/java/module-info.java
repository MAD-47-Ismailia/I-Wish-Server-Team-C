module com.teamc.iwish.server {
    requires javafx.controls;
    requires javafx.fxml;
    requires jdk.httpserver;
    requires java.sql;
    requires java.net.http;
    requires com.google.gson;
    requires jbcrypt;
    requires com.fasterxml.jackson.databind;

    opens com.teamc.iwish.server to javafx.fxml;
    opens com.teamc.iwish.server.models to com.google.gson;

    exports com.teamc.iwish.server;
    exports com.teamc.iwish.server.dto.request;
}
