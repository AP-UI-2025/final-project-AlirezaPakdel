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

import java.util.ArrayList;

public class ScaredyShroom extends WarriorPlant {
    public ScaredyShroom(double row, double col, int x, int y) {
        super(25, "ScaredyShroom", 10, 3, BulletType.Smoke, x, y);
        Image normalImage = new Image(getClass().getResource("/images/scaredy-shroom.gif").toExternalForm());
        Image hideImage = new Image(getClass().getResource("/images/scaredy-shroom-hide.gif").toExternalForm());
        ImageView imageView = new ImageView(normalImage);
        imageView.setFitHeight(68);
        imageView.setFitWidth(56);
        imageView.setPreserveRatio(true);
        imageView.setLayoutX(col);
        imageView.setLayoutY(row + 4);
        setImageView(imageView);
        GameState.getInstance().getPlants().add(imageView);
        GameState.getInstance().getPlantsHealth().put(imageView, 5);
        setRow(row);
        setCol(col);
        GameRoot.getInstance().getGamePane().getChildren().add(imageView);

        Timeline shooter = new Timeline(new KeyFrame(Duration.seconds(1.0), event -> {
            if (isZombieNearby()) {
                if (getImageView().getImage() != hideImage) {
                    getImageView().setImage(hideImage);
                }
                stopShooting();
                return;
            }
            if (getImageView().getImage() != normalImage) {
                getImageView().setImage(normalImage);
            }
            if (isZombieAheadInRow()) {
                if (getShootTimeline() == null) {
                    startShooting();
                }
            } else {
                stopShooting();
            }
        }));
        shooter.setCycleCount(Timeline.INDEFINITE);
        shooter.play();
        TimelineManager.getInstance().add(shooter);
        getAllTimelines().add(shooter);
    }

    private boolean isZombieNearby() {
        double centerX = getCol() + getImageView().getBoundsInParent().getWidth() / 2;
        double centerY = getRow() + getImageView().getBoundsInParent().getHeight() / 2;
        double minX = centerX - GameRoot.getInstance().getTILE_WIDTH() * 1.5;
        double maxX = centerX + GameRoot.getInstance().getTILE_WIDTH() * 1.5;
        double minY = centerY - GameRoot.getInstance().getTILE_HEIGHT() * 1.2;
        double maxY = centerY + GameRoot.getInstance().getTILE_HEIGHT() * 1.2;

        for (ImageView zombieView : new ArrayList<>(GameState.getInstance().getZombies())) {
            double zx = zombieView.getLayoutX() + zombieView.getBoundsInParent().getWidth() / 2;
            double zy = zombieView.getLayoutY() + zombieView.getBoundsInParent().getHeight() / 2;
            if (zx >= minX && zx <= maxX && zy >= minY && zy <= maxY) {
                return true;
            }
        }
        return false;
    }
}
