package org.example.plantvszombies;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Scale;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    public static final double BASE_WIDTH = 1200.0;
    public static final double BASE_HEIGHT = 800.0;

    private static Stage primaryStage;
    private static Scene primaryScene;

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        Parent root = wrapScaledRoot(loadFxml("hello-view.fxml"));
        primaryScene = new Scene(root, BASE_WIDTH, BASE_HEIGHT);
        primaryScene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.F11) {
                stage.setFullScreen(!stage.isFullScreen());
            }
        });

        stage.setTitle("Plants vs. Zombies");
        stage.setResizable(true);
        stage.setFullScreenExitHint("");
        stage.setScene(primaryScene);
        stage.setFullScreen(true);
        stage.show();
    }

    public static void switchView(String fxml) {
        try {
            Parent view = loadFxml(fxml);
            primaryScene.setRoot(wrapScaledRoot(view));
        } catch (IOException ex) {
            throw new RuntimeException("Failed to load FXML: " + fxml, ex);
        }
    }

    public static void showAlert(Alert.AlertType type, String title, String header, String content, boolean wait) {
        Alert alert = new Alert(type);
        if (primaryStage != null) {
            alert.initOwner(primaryStage);
        }
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        if (wait) {
            alert.showAndWait();
        } else {
            alert.show();
        }
    }

    private static Parent loadFxml(String fxml) throws IOException {
        FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource(fxml));
        return loader.load();
    }

    private static StackPane wrapScaledRoot(Parent content) {
        if (content instanceof Region region) {
            region.setMinSize(BASE_WIDTH, BASE_HEIGHT);
            region.setPrefSize(BASE_WIDTH, BASE_HEIGHT);
            region.setMaxSize(BASE_WIDTH, BASE_HEIGHT);
        }
        content.setClip(new Rectangle(BASE_WIDTH, BASE_HEIGHT));

        Scale scale = new Scale(1, 1, 0, 0);
        content.getTransforms().add(scale);

        Group scaledGroup = new Group(content);
        StackPane container = new StackPane(scaledGroup);
        container.setStyle("-fx-background-color: #0b0e0a;");
        StackPane.setAlignment(scaledGroup, Pos.CENTER);

        Runnable updateScale = () -> {
            double w = container.getWidth();
            double h = container.getHeight();
            if (w > 0 && h > 0) {
                double factor = Math.min(w / BASE_WIDTH, h / BASE_HEIGHT);
                scale.setX(factor);
                scale.setY(factor);
            }
        };
        container.widthProperty().addListener((obs, oldVal, newVal) -> updateScale.run());
        container.heightProperty().addListener((obs, oldVal, newVal) -> updateScale.run());
        return container;
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch();
    }
}
