package com.teamc.iwish.server;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.sql.Connection;
import java.sql.SQLException;

import com.sun.net.httpserver.HttpServer;
import com.teamc.iwish.server.DBConnection.DatabaseConnection;
import com.teamc.iwish.server.doa.UserDOA;
import com.teamc.iwish.server.handlers.UserHandler;
import com.teamc.iwish.server.router.Router;
import com.teamc.iwish.server.handlers.IWishProductsHandler;
import com.teamc.iwish.server.handlers.AuthHandler;
import com.teamc.iwish.server.handlers.IWishWishlistHandler;
import com.teamc.iwish.server.handlers.IWishFriendsHandler;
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

    private static final int port = 8000;
    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {
        scene = new Scene(loadFXML("primary"), 640, 480);
        stage.setScene(scene);
        stage.show();
    }

    static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));

        return fxmlLoader.load();
    }

    public static void startServer() {
        
        // Test Database Connection
        try (Connection connection = DatabaseConnection.getConnection()) {
            System.out.println("Database connected successfully!");

        } catch (SQLException ex) {
            System.out.println("Database connection failed: " + ex.getMessage());
        }

        try {
            Router router = new Router();
            router.addRoute("GET", "/USER", new UserHandler());
          
            router.addRoute("GET", "/products", new IWishProductsHandler());
            router.addRoute("GET", "/wishlist", new IWishWishlistHandler());
            router.addRoute("POST", "/wishlist", new IWishWishlistHandler());
            router.addRoute("GET", "/user/products", new IWishWishlistHandler());

            router.addRoute("GET", "/products", new IWishProductsHandler());
            UserDOA userDOA = new UserDOA();
            AuthService authService = new AuthService(userDOA);

            AuthHandler authHandler = new AuthHandler(authService);
            
            router.addRoute("POST", "/auth/login", authHandler);
            router.addRoute("POST", "/auth/signup", authHandler);
            router.addRoute("GET", "/users", authHandler);

            IWishFriendsHandler friends = new IWishFriendsHandler();
            router.addRoute("POST", "/friends/requests", friends);
            router.addRoute("GET", "/friends/requests", friends);
            router.addRoute("PUT", "/friends/requests", friends);
            router.addRoute("GET", "/friends", friends);
            router.addRoute("GET", "/friends/search", friends);
            
            HttpServer myServer = HttpServer.create(
                    new InetSocketAddress(port), 0
            );

            myServer.createContext("/", router);
            myServer.start();

            System.out.println("System is running on port " + port);

        } catch (java.net.BindException ex) {
            System.out.println("Error: Port " + port + " is already in use");

        } catch (IOException ex) {
            System.out.println("Server error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        startServer();
        launch();
    }

    @Override
    public void stop() {
        System.exit(0);
    }
}
