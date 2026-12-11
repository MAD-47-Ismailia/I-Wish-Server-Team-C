package com.teamc.iwish.server;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.function.Consumer;
import com.sun.net.httpserver.HttpServer;
import com.teamc.iwish.server.DBConnection.DatabaseConnection;
import com.teamc.iwish.server.doa.UserDOA;
import com.teamc.iwish.server.handlers.UserHandler;
import com.teamc.iwish.server.handlers.IWishProductsHandler;
import com.teamc.iwish.server.handlers.AuthHandler;
import com.teamc.iwish.server.handlers.IWishWishlistHandler;
import com.teamc.iwish.server.handlers.NotificationHandler;
import com.teamc.iwish.server.router.Router;
import com.teamc.iwish.server.services.AuthService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * JavaFX App
 */
public class App extends Application {

    public static final int PORT = 8000;
    private static HttpServer server;
    private static Consumer<String> logger = System.out::println;
    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {
        scene = new Scene(loadFXML("primary"), 1400, 1000);
        scene.getStylesheets().add(
                App.class.getResource("styles.css").toExternalForm()
        );

        stage.setTitle("iWish Server Dashboard");
        stage.setMinWidth(1100);
        stage.setMinHeight(750);

        stage.setScene(scene);
        stage.show();
    }

    static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                App.class.getResource(fxml + ".fxml")
        );
        return loader.load();
    }

    public static synchronized void startServer(
            Consumer<String> logConsumer
    ) throws IOException {
        if (server != null) {
            throw new IllegalStateException(
                    "Server is already running."
            );
        }
        logger = logConsumer;
        log("Checking database connection...");
        try (Connection connection =
                DatabaseConnection.getConnection()) {
            log("Database connected successfully!");
        } catch (SQLException ex) {
            log("Database connection failed: " + ex.getMessage());
        }

        Router router = new Router();
        router.addRoute("GET", "/USER", new UserHandler());

        router.addRoute(
                "GET", "/products", new IWishProductsHandler()
        );

        router.addRoute(
                "GET", "/wishlist", new IWishWishlistHandler()
        );

        router.addRoute(
                "POST", "/wishlist", new IWishWishlistHandler()
        );

        router.addRoute(
                "GET", "/user/products", new IWishWishlistHandler()
        );
        router.addRoute(
        "GET", "/notifications", new NotificationHandler()
        );

        UserDOA userDOA = new UserDOA();
        AuthService authService = new AuthService(userDOA);

        AuthHandler authHandler = new AuthHandler(authService);

        router.addRoute("POST", "/auth/login", authHandler);
        router.addRoute("POST", "/auth/signup", authHandler);
        router.addRoute("POST", "/auth/email", authHandler);
        router.addRoute("POST", "/auth/username", authHandler);
        router.addRoute("GET", "/users", authHandler);

        HttpServer newServer = HttpServer.create(
                new InetSocketAddress(PORT), 0
        );

        try {
            var context = newServer.createContext("/", router);
            context.getFilters().add(
                    new RequestLoggingFilter(App::log)
            );
            
            newServer.start();

            server = newServer;

            log("==================================");
            log("iWish server started successfully.");
            log("Listening on port: "
                    + server.getAddress().getPort());
            log("==================================");
        } catch (RuntimeException ex) {
            newServer.stop(0);
            throw ex;
        }
    }

    public static synchronized void stopServer() {

        if (server == null) {
            log("Server is already offline.");
            return;
        }
        server.stop(0);
        server = null;
        log("Server stopped successfully.");
    }

    public static synchronized boolean isServerRunning() {
        return server != null;
    }

    public static synchronized int getServerPort() {

        if (server == null) {
            return -1;
        }

        return server.getAddress().getPort();
    }

    public static void log(String message) {
        logger.accept(message);
    }

    @Override
    public void stop() {
        stopServer();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
