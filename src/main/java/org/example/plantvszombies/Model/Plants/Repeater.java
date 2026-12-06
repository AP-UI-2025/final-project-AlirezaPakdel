package org.example.plantvszombies.Model.Plants;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;
import org.example.plantvszombies.Model.BulletType;
import org.example.plantvszombies.Model.Game.GameRoot;
import org.example.plantvszombies.Model.Game.GameState;
import org.example.plantvszombies.Model.Game.TimelineManager;
import org.example.plantvszombies.Model.WarriorPlant;

public class Repeater extends WarriorPlant {
    public Repeater(double row, double col, int x, int y) {
        super(200, "Repeater", 10, 4, BulletType.Normal, x, y);
        Image image = new Image(getClass().getResource("/images/repeater.gif").toExternalForm());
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
        startDoubleWatcher();
    }

    private void startDoubleWatcher() {
        Timeline watcher = new Timeline(new KeyFrame(Duration.seconds(1.0), event -> {
            if (isZombieAheadInRow()) {
                if (getShootTimeline() == null) {
                    startShooting();
                    startShooting2();
                }
            } else {
                stopShooting();
            }
        }));
        watcher.setCycleCount(Timeline.INDEFINITE);
        watcher.play();
        TimelineManager.getInstance().add(watcher);
        getAllTimelines().add(watcher);
    }
}
