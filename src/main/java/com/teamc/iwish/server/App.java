package com.teamc.iwish.server;

import com.teamc.iwish.server.router.RequestLoggingFilter;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.function.Consumer;
import com.sun.net.httpserver.HttpServer;
import com.teamc.iwish.server.database.DatabaseConnection;
import com.teamc.iwish.server.doa.UserDOA;
import com.teamc.iwish.server.handlers.UserHandler;
import com.teamc.iwish.server.handlers.IWishProductsHandler;
import com.teamc.iwish.server.handlers.AuthHandler;
import com.teamc.iwish.server.handlers.ConversationHandler;
import com.teamc.iwish.server.handlers.IWishFriendsHandler;
import com.teamc.iwish.server.handlers.IWishWishlistHandler;
import com.teamc.iwish.server.websocket.ChatWebSocketServer;
import com.teamc.iwish.server.handlers.NotificationHandler;
import com.teamc.iwish.server.router.Router;
import com.teamc.iwish.server.services.AuthService;
import com.teamc.iwish.server.services.ConversationService;
import com.teamc.iwish.server.services.MessageService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import com.teamc.iwish.server.handlers.ContributionHandler;

/**
 * JavaFX App
 */
public class App extends Application {

    public static final int PORT = 8000;
    public static final int WEBSOCKET_PORT = 8001;

    private static HttpServer server;
    private static ChatWebSocketServer webSocketServer;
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

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                App.class.getResource(fxml + ".fxml")
        );
        return loader.load();
    }

    public static synchronized void startServer(
        Consumer<String> logConsumer
    ) throws IOException {

        if (server != null || webSocketServer != null) {
            throw new IllegalStateException(
                    "Server is already running."
            );
        }

        logger = logConsumer;

        log("Checking database connection...");

        try (Connection connection = DatabaseConnection.getConnection()) {
            log("Database connected successfully!");
        } catch (SQLException ex) {
            log("Database connection failed: " + ex.getMessage());
            throw new IOException("Cannot start server without database connection.", ex);
        }

        Router router = new Router();

       IWishWishlistHandler wishlist = new IWishWishlistHandler();
        IWishProductsHandler products = new IWishProductsHandler();

        router.addRoute("GET", "/USER", new UserHandler());
        router.addRoute("GET", "/products", products);
        router.addRoute("GET", "/wishlist", wishlist);
        router.addRoute("POST", "/wishlist", wishlist);
        router.addRoute("DELETE", "/wishlist", wishlist);
        router.addRoute("GET", "/user/products", wishlist);
        router.addRoute("GET", "/notifications", new NotificationHandler()
                
                
        );
        IWishFriendsHandler friends = new IWishFriendsHandler();
        router.addRoute("POST", "/friends/requests", friends);
        router.addRoute("GET", "/friends/requests", friends);
        router.addRoute("PUT", "/friends/requests", friends);
        router.addRoute("GET", "/friends", friends);
        router.addRoute("GET", "/friends/search", friends);
        router.addRoute("GET", "/friends/wishes", friends);
        router.addRoute("DELETE", "/friends", friends);
        router.addRoute("DELETE", "/friends/requests", friends);

        UserDOA userDOA = new UserDOA();
        AuthService authService = new AuthService(userDOA);
        AuthHandler authHandler = new AuthHandler(authService);

        router.addRoute("POST", "/auth/login", authHandler);
        router.addRoute("POST", "/auth/signup", authHandler);
        router.addRoute("POST", "/auth/email", authHandler);
        router.addRoute("POST", "/auth/username", authHandler);
        router.addRoute("GET", "/users", authHandler);

        ConversationHandler conversationHandler = new ConversationHandler(
                new ConversationService(),
                new MessageService()
            );

        router.addRoute("POST", "/chats/secret/join", conversationHandler);
        router.addRoute("POST", "/chats/private/create", conversationHandler);
        router.addRoute("POST", "/chats/conversations", conversationHandler);
        router.addRoute("POST", "/chats/messages", conversationHandler);
        router.addRoute("POST", "/chats/messages/send", conversationHandler);

        router.addRoute("POST", "/contributions", new ContributionHandler());
        
        HttpServer newServer = HttpServer.create(
                new InetSocketAddress(PORT), 0
        );

        ChatWebSocketServer newWebSocketServer =
                new ChatWebSocketServer(WEBSOCKET_PORT, App::log);

        try {
            var context = newServer.createContext("/", router);

            context.getFilters().add(
                    new RequestLoggingFilter(App::log)
            );

            newServer.start();
            newWebSocketServer.start();

            server = newServer;
            webSocketServer = newWebSocketServer;

            log("==================================");
            log("iWish server started successfully.");
            log("HTTP listening on port: " + PORT);
            log("WebSocket listening on port: " + WEBSOCKET_PORT);
            log("==================================");

        } catch (RuntimeException ex) {

            newServer.stop(0);

            try {
                newWebSocketServer.stop();
            } catch (InterruptedException stopException) {
                Thread.currentThread().interrupt();
                ex.addSuppressed(stopException);
            }

            throw ex;
        }
    }

    public static synchronized void stopServer() {

        if (server == null && webSocketServer == null) {
            log("Server is already offline.");
            return;
        }

        if (webSocketServer != null) {
            try {
                webSocketServer.stop();
                webSocketServer = null;
                log("WebSocket server stopped.");
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                log("Failed to stop WebSocket server: " + ex.getMessage());
            }
        }

        if (server != null) {
            server.stop(0);
            server = null;
            log("HTTP server stopped.");
        }

        log("Server stopped successfully.");
    }
    
    public static synchronized boolean isServerRunning() {
        return server != null && webSocketServer != null;
    }

    public static synchronized int getServerPort() {

        if (server == null) {
            return -1;
        }

        return server.getAddress().getPort();
    }
    
    public static synchronized int getWebSocketPort() {
    if (webSocketServer == null) {
        return -1;
    }

    return webSocketServer.getPort();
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
