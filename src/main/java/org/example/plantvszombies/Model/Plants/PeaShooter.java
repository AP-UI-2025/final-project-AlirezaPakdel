package org.example.plantvszombies.Model.Plants;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.example.plantvszombies.Model.BulletType;
import org.example.plantvszombies.Model.Game.GameRoot;
import org.example.plantvszombies.Model.Game.GameState;
import org.example.plantvszombies.Model.WarriorPlant;

public class PeaShooter extends WarriorPlant {
    public PeaShooter(double row, double col, int x, int y) {
        super(100, "PeaShooter", 10, 4, BulletType.Normal, x, y);
        Image image = new Image(getClass().getResource("/images/peaShooter.gif").toExternalForm());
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
