package org.example.plantvszombies.Model.Game;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.plantvszombies.Controller.MusicPlayer;
import org.example.plantvszombies.Controller.SoundManager;
import org.example.plantvszombies.HelloApplication;
import org.example.plantvszombies.Model.LawnMower;

import java.util.ArrayList;
import java.util.List;

public class GameRoot {
    private final int ROWS = 5;
    private final int COLS = 9;
    private final int TILE_WIDTH = 80;
    private final int TILE_HEIGHT = 100;
    private final boolean[][] plantPlaced;
    public List<LawnMower> mowers = new ArrayList<>();

    Label sunLabel;
    private static GameRoot instance;
    private Pane gamePane;

    private GameRoot() {
        plantPlaced = new boolean[ROWS][COLS];
    }

    public static GameRoot getInstance() {
        if (instance == null) {
            instance = new GameRoot();
        }
        return instance;
    }

    public static void setInstance() {
        instance = new GameRoot();
    }

    public int getROWS() {
        return ROWS;
    }

    public int getCOLS() {
        return COLS;
    }

    public int getTILE_WIDTH() {
        return TILE_WIDTH;
    }

    public int getTILE_HEIGHT() {
        return TILE_HEIGHT;
    }

    public boolean getPlantPlaced(int x, int y) {
        return plantPlaced[x][y];
    }

    public void setPlantPlaced(int x, int y, boolean placed) {
        plantPlaced[x][y] = placed;
    }

    public void setGamePane(Pane pane) {
        this.gamePane = pane;

        VBox sunBox = new VBox(4);
        sunBox.setAlignment(Pos.CENTER);
        sunBox.setLayoutX(135);
        sunBox.setLayoutY(16);
        sunBox.setPrefWidth(88);
        sunBox.setPadding(new Insets(8, 10, 8, 10));
        sunBox.setStyle(
                "-fx-background-color: rgba(68, 42, 18, 0.90);" +
                "-fx-background-radius: 14;" +
                "-fx-border-color: #d4a64a;" +
                "-fx-border-width: 2.5;" +
                "-fx-border-radius: 14;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.45), 10, 0.2, 0, 3);"
        );

        Image sunImage = new Image(getClass().getResource("/images/Sun.png").toExternalForm());
        ImageView sunView = new ImageView(sunImage);
        sunView.setFitWidth(42);
        sunView.setFitHeight(42);
        sunView.setPreserveRatio(true);

        sunLabel = new Label(String.valueOf(GameState.getInstance().getSunPoints()));
        sunLabel.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 18));
        sunLabel.setStyle("-fx-text-fill: #ffe46b;");
        sunBox.getChildren().addAll(sunView, sunLabel);
        gamePane.getChildren().add(sunBox);

        Button backBtn = new Button("Menu");
        backBtn.setLayoutX(1085);
        backBtn.setLayoutY(735);
        backBtn.setPrefWidth(95);
        backBtn.setPrefHeight(38);
        backBtn.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        backBtn.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #7a4b24, #4c2d13);" +
                "-fx-text-fill: #fff3c4;" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: #d4a64a;" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 10;" +
                "-fx-cursor: hand;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.45), 8, 0.2, 0, 2);"
        );
        backBtn.setOnAction(e -> {
            SoundManager.playClick();
            TimelineManager.getInstance().clear();
            MusicPlayer.getInstance().playMenu();
            HelloApplication.switchView("HomePageView.fxml");
        });
        gamePane.getChildren().add(backBtn);

        loadLawnMowers();
    }

    public void loadLawnMowers() {
        for (int i = 0; i < ROWS; i++) {
            double y = 235 + i * TILE_HEIGHT;
            LawnMower mower = new LawnMower(150, y);
            mowers.add(mower);
        }
    }

    public void loadSunNum() {
        if (sunLabel != null) {
            sunLabel.setText(String.valueOf(GameState.getInstance().getSunPoints()));
        }
    }

    public Pane getGamePane() {
        return gamePane;
    }
}
