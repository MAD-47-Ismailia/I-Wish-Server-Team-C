module com.teamc.iwish.server {
    requires javafx.controls;
    requires javafx.fxml;
    requires jdk.httpserver;
    requires java.sql;
    requires jbcrypt;

    opens com.teamc.iwish.server to javafx.fxml;
    exports com.teamc.iwish.server;
}
