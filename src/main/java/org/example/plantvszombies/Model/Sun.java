package org.example.plantvszombies.Model;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.example.plantvszombies.Controller.SoundManager;
import org.example.plantvszombies.Model.Game.GameRoot;
import org.example.plantvszombies.Model.Game.GameState;

public class Sun {
    private final ImageView imageView;
    private final double row, col;
    private final int value;

    public Sun(double row, double col, int value) {
        this.row = row;
        this.col = col;
        this.value = value;

        Image image = new Image(getClass().getResource("/images/Sun.gif").toExternalForm());
        imageView = new ImageView(image);
        imageView.setFitWidth(46);
        imageView.setFitHeight(46);
        imageView.setLayoutX(col + 22);
        imageView.setLayoutY(row + 22);
        imageView.setStyle("-fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(255,215,0,0.75), 10, 0.3, 0, 0);");

        GameRoot.getInstance().getGamePane().getChildren().add(imageView);

        imageView.setOnMouseClicked(e -> {
            SoundManager.playSun();
            GameState.getInstance().addSun(value);
            GameRoot.getInstance().getGamePane().getChildren().remove(imageView);
            GameRoot.getInstance().loadSunNum();
        });
    }

    public ImageView getImageView() {
        return imageView;
    }
}
