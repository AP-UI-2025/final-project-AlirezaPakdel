package org.example.plantvszombies.Model.Plants;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.example.plantvszombies.Model.BulletType;
import org.example.plantvszombies.Model.Game.GameRoot;
import org.example.plantvszombies.Model.Game.GameState;
import org.example.plantvszombies.Model.WarriorPlant;

public class FumeShroom extends WarriorPlant {
    public FumeShroom(double row, double col, int x, int y) {
        super(75, "FumeShroom", 15, 6, BulletType.Fume, x, y);
        Image image = new Image(getClass().getResource("/images/Fume_ShroomRelax.gif").toExternalForm());
        ImageView imageView = new ImageView(image);
        imageView.setFitHeight(72);
        imageView.setFitWidth(65);
        imageView.setPreserveRatio(true);
        imageView.setLayoutX(col);
        imageView.setLayoutY(row);
        setImageView(imageView);
        GameState.getInstance().getPlants().add(imageView);
        GameState.getInstance().getPlantsHealth().put(imageView, 5);
        setRow(row);
        setCol(col);
        GameRoot.getInstance().getGamePane().getChildren().add(imageView);
        startRowWatcher();
    }
}
