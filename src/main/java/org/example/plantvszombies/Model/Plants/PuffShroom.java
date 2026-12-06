package org.example.plantvszombies.Model.Plants;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.example.plantvszombies.Model.BulletType;
import org.example.plantvszombies.Model.Game.GameRoot;
import org.example.plantvszombies.Model.Game.GameState;
import org.example.plantvszombies.Model.WarriorPlant;

public class PuffShroom extends WarriorPlant {
    public PuffShroom(double row, double col, int x, int y) {
        super(0, "puffShroom", 6, 4, BulletType.Smoke, x, y);
        Image image = new Image(getClass().getResource("/images/puff_ShroomRelax.gif").toExternalForm());
        ImageView imageView = new ImageView(image);
        imageView.setFitHeight(56);
        imageView.setFitWidth(54);
        imageView.setPreserveRatio(true);
        imageView.setLayoutX(col + 4);
        imageView.setLayoutY(row + 14);
        setImageView(imageView);
        GameState.getInstance().getPlants().add(imageView);
        GameState.getInstance().getPlantsHealth().put(imageView, 5);
        setRow(row);
        setCol(col);
        GameRoot.getInstance().getGamePane().getChildren().add(imageView);
        startRowWatcher();
    }
}
