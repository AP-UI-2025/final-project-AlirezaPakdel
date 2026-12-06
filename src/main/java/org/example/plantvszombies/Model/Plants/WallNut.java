package org.example.plantvszombies.Model.Plants;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.example.plantvszombies.Model.DefensePlant;
import org.example.plantvszombies.Model.Game.GameRoot;
import org.example.plantvszombies.Model.Game.GameState;

public class WallNut extends DefensePlant {
    public WallNut(double row, double col, int x, int y) {
        super(50, "WallNut", 50, x, y);
        Image image1 = new Image(getClass().getResource("/images/wallnut.gif").toExternalForm());
        Image image2 = new Image(getClass().getResource("/images/wallNutSecond.gif").toExternalForm());
        Image image3 = new Image(getClass().getResource("/images/wallNutThird.gif").toExternalForm());
        setScondImage(image2);
        setThirdImage(image3);

        ImageView imageView = new ImageView(image1);
        imageView.setFitHeight(70);
        imageView.setFitWidth(62);
        imageView.setPreserveRatio(true);
        imageView.setLayoutX(col);
        imageView.setLayoutY(row);
        GameRoot.getInstance().getGamePane().getChildren().add(imageView);
        setImageView(imageView);
        GameState.getInstance().getPlants().add(imageView);
        GameState.getInstance().getPlantsHealth().put(imageView, 50);
        setCol(col);
        setRow(row);
    }
}
