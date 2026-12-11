/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.teamc.iwish.server;

import com.teamc.iwish.server.doa.ProductDOA;
import com.teamc.iwish.server.model.Product;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.OverrunStyle;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

/**
 * FXML Controller class
 *
 * @author youssefmohamed
 */
public class ProductsController {

    private static final int MAX_NAME_LENGTH = 100;
    private static final BigDecimal MAX_PRICE = new BigDecimal("99999999.99");
    private static final int DESC_MAX_CHARS = 80;

    // Card size. CARD_CHROME is card padding (14 x 2) plus border (2 x 2),
    // so the image area fits exactly inside the card.
    private static final double CARD_WIDTH = 250;
    private static final double CARD_CHROME = 32;
    private static final double IMAGE_WIDTH = CARD_WIDTH - CARD_CHROME;
    private static final double IMAGE_HEIGHT = 170;

    // Space between the image and the edge of its colored area
    private static final double IMAGE_PADDING = 16;
    private static final double IMAGE_INNER_WIDTH = IMAGE_WIDTH - 2 * IMAGE_PADDING;
    private static final double IMAGE_INNER_HEIGHT = IMAGE_HEIGHT - 2 * IMAGE_PADDING;

    @FXML private TextField nameField;
    @FXML private TextField priceField;
    @FXML private TextField imageUrlField;
    @FXML private TextArea descriptionArea;
    @FXML private Button saveButton;
    @FXML private Label formMessage;
    @FXML private Label productCountLabel;
    @FXML private TilePane productGrid;

    private final ProductDOA productDOA = new ProductDOA();

    @FXML
    public void initialize() {
        loadProducts();
    }

    @FXML
    private void handleSave() {
        String name = nameField.getText().trim();
        String description = descriptionArea.getText().trim();
        String imageUrl = imageUrlField.getText().trim();

        if (name.isEmpty()) {
            setMessage("Product name is required.", false);
            return;
        }
        if (name.length() > MAX_NAME_LENGTH) {
            setMessage("Name must be at most " + MAX_NAME_LENGTH
                    + " characters.", false);
            return;
        }

        BigDecimal price = parsePrice(priceField.getText());
        if (price == null) {
            setMessage("Enter a valid price between 0 and 99999999.99.",
                    false);
            return;
        }

        if (!imageUrl.isEmpty()
                && !(imageUrl.startsWith("http://")
                || imageUrl.startsWith("https://"))) {
            setMessage("Image URL must start with http:// or https://.",
                    false);
            return;
        }

        final Product product = new Product(
                null,
                name,
                description.isEmpty() ? null : description,
                price,
                imageUrl.isEmpty() ? null : imageUrl
        );

        saveButton.setDisable(true);

        Task<Product> task = new Task<>() {
            @Override
            protected Product call() throws Exception {
                return productDOA.insert(product);
            }
        };

        task.setOnSucceeded(e -> {
            saveButton.setDisable(false);
            clearForm();
            setMessage("Product \"" + task.getValue().getName()
                    + "\" added.", true);
            loadProducts();
        });

        task.setOnFailed(e -> {
            saveButton.setDisable(false);
            setMessage("Could not save product: "
                    + task.getException().getMessage(), false);
        });

        startTask(task);
    }

    private void loadProducts() {
        Task<List<Product>> task = new Task<>() {
            @Override
            protected List<Product> call() throws Exception {
                return productDOA.findProducts();
            }
        };

        task.setOnSucceeded(e -> renderProducts(task.getValue()));

        task.setOnFailed(e -> setMessage("Could not load products: "
                + task.getException().getMessage(), false));

        startTask(task);
    }

    private void renderProducts(List<Product> items) {
        productGrid.getChildren().clear();

        if (items.isEmpty()) {
            Label empty = new Label("No products yet.");
            empty.getStyleClass().add("empty-state");
            productGrid.getChildren().add(empty);
        } else {
            for (Product p : items) {
                productGrid.getChildren().add(buildCard(p));
            }
        }
        productCountLabel.setText(items.size() + " products");
    }

    private VBox buildCard(Product p) {
        VBox card = new VBox(12);
        card.getStyleClass().add("product-card");
        card.setMinWidth(CARD_WIDTH);
        card.setPrefWidth(CARD_WIDTH);
        card.setMaxWidth(CARD_WIDTH);
        card.setAlignment(Pos.TOP_LEFT);

        // Fixed-size image area: its size never depends on the image
        StackPane imageArea = new StackPane();
        imageArea.getStyleClass().add("product-card-image");
        imageArea.setMinSize(IMAGE_WIDTH, IMAGE_HEIGHT);
        imageArea.setPrefSize(IMAGE_WIDTH, IMAGE_HEIGHT);
        imageArea.setMaxSize(IMAGE_WIDTH, IMAGE_HEIGHT);

        Rectangle clip = new Rectangle(IMAGE_WIDTH, IMAGE_HEIGHT);
        clip.setArcWidth(32);
        clip.setArcHeight(32);
        imageArea.setClip(clip);

        // preserveRatio with fixed fit sizes scales the image to fit inside
        // the padded area without stretching it
        ImageView imageView = new ImageView();
        imageView.setPreserveRatio(true);
        imageView.setFitWidth(IMAGE_INNER_WIDTH);
        imageView.setFitHeight(IMAGE_INNER_HEIGHT);

        Label noImage = new Label("No image");
        noImage.getStyleClass().add("muted-text");

        imageArea.getChildren().addAll(imageView, noImage);

        String url = p.getImageUrl();
        if (url == null || url.isBlank()) {
            noImage.setVisible(true);
        } else {
            Image image = new Image(url, IMAGE_INNER_WIDTH,
                    IMAGE_INNER_HEIGHT, true, true, true);
            imageView.setImage(image);
            noImage.setVisible(false);

            image.errorProperty().addListener((o, a, failed) -> {
                if (failed) {
                    imageView.setImage(null);
                    noImage.setVisible(true);
                }
            });
        }

        Label nameLabel = new Label(p.getName());
        nameLabel.getStyleClass().add("product-card-name");
        nameLabel.setMaxWidth(Double.MAX_VALUE);
        nameLabel.setTextOverrun(OverrunStyle.ELLIPSIS);

        Label descLabel = new Label(shorten(p.getDescription()));
        descLabel.getStyleClass().add("product-card-desc");
        descLabel.setWrapText(true);
        descLabel.setMaxWidth(Double.MAX_VALUE);
        descLabel.setMaxHeight(40);

        Label priceLabel = new Label(formatPrice(p));
        priceLabel.getStyleClass().add("product-price");

        card.getChildren().addAll(imageArea, nameLabel, descLabel, priceLabel);
        return card;
    }

    private String shorten(String text) {
        if (text == null) {
            return "";
        }
        String trimmed = text.trim();
        if (trimmed.length() <= DESC_MAX_CHARS) {
            return trimmed;
        }
        return trimmed.substring(0, DESC_MAX_CHARS).trim() + "...";
    }

    private String formatPrice(Product p) {
        if (p.getPrice() == null) {
            return "—";
        }
        return "$" + p.getPrice().setScale(2, RoundingMode.HALF_UP)
                .toPlainString();
    }

    private BigDecimal parsePrice(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            BigDecimal value = new BigDecimal(text.trim())
                    .setScale(2, RoundingMode.HALF_UP);
            if (value.signum() < 0 || value.compareTo(MAX_PRICE) > 0) {
                return null;
            }
            return value;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private void clearForm() {
        nameField.clear();
        priceField.clear();
        imageUrlField.clear();
        descriptionArea.clear();
    }

    private void setMessage(String text, boolean success) {
        formMessage.setText(text);
        formMessage.getStyleClass().removeAll("text-danger", "text-success");
        formMessage.getStyleClass().add(
                success ? "text-success" : "text-danger");
    }

    private void startTask(Task<?> task) {
        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }
}