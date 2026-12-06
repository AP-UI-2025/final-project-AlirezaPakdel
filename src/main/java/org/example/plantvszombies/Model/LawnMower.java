package org.example.plantvszombies.Model;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;
import org.example.plantvszombies.Controller.SoundManager;
import org.example.plantvszombies.Model.Game.GameRoot;
import org.example.plantvszombies.Model.Game.GameState;
import org.example.plantvszombies.Model.Game.TimelineManager;

import java.util.ArrayList;
import java.util.List;

public class LawnMower {
    private final ImageView imageView;
    private Timeline moveTimeline;
    private boolean activated = false;

    public LawnMower(double x, double y) {
        Image image = new Image(getClass().getResource("/images/LawnMower.png").toExternalForm());
        imageView = new ImageView(image);
        imageView.setFitWidth(58);
        imageView.setFitHeight(58);
        imageView.setPreserveRatio(true);
        imageView.setLayoutX(x);
        imageView.setLayoutY(y);
        GameRoot.getInstance().getGamePane().getChildren().add(imageView);
    }

    public void checkCollisionWithZombie(ImageView zombieImage) {
        if (!activated && imageView.getBoundsInParent().intersects(zombieImage.getBoundsInParent())) {
            activate();
        }
    }

    public void activate() {
        if (activated) return;
        activated = true;
        SoundManager.playLawnMower();

        moveTimeline = new Timeline(new KeyFrame(Duration.millis(40), e -> {
            imageView.setLayoutX(imageView.getLayoutX() + 12);

            List<ImageView> toRemove = new ArrayList<>();
            for (ImageView z : new ArrayList<>(GameState.getInstance().getZombies())) {
                if (imageView.getBoundsInParent().intersects(z.getBoundsInParent())) {
                    toRemove.add(z);
                }
            }

            for (ImageView z : toRemove) {
                Zombie zombie = GameState.getInstance().getZombiesClass().get(z);
                if (zombie != null) {
                    zombie.die();
                } else {
                    GameState.getInstance().getZombies().remove(z);
                    GameRoot.getInstance().getGamePane().getChildren().remove(z);
                }
            }

            if (imageView.getLayoutX() > 1150) {
                TimelineManager.getInstance().remove(moveTimeline);
                GameRoot.getInstance().getGamePane().getChildren().remove(imageView);
            }
        }));
        moveTimeline.setCycleCount(Timeline.INDEFINITE);
        moveTimeline.play();
        TimelineManager.getInstance().add(moveTimeline);
    }

    public ImageView getImageView() {
        return imageView;
    }

    public boolean isActivated() {
        return activated;
    }
}
