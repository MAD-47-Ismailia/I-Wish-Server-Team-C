module com.teamc.iwish.server {
    requires javafx.controls;
    requires javafx.fxml;
    requires jdk.httpserver;
    requires java.sql;
    requires com.google.gson;
    requires jbcrypt;
    requires org.java_websocket;


    opens com.teamc.iwish.server to javafx.fxml;
    opens com.teamc.iwish.server.model to com.google.gson;
    opens com.teamc.iwish.server.dto.response to com.google.gson;
    opens com.teamc.iwish.server.dto.request to com.google.gson;
    opens com.teamc.iwish.server.controller to javafx.fxml;
    opens com.teamc.iwish.server.dto.request.chat to com.google.gson;
    opens com.teamc.iwish.server.dto.request.auth to com.google.gson;

    exports com.teamc.iwish.server;
    exports com.teamc.iwish.server.dto.request;
}
