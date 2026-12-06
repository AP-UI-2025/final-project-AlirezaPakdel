package org.example.plantvszombies.Model;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.image.Image;
import javafx.util.Duration;
import org.example.plantvszombies.Model.Game.GameState;
import org.example.plantvszombies.Model.Game.TimelineManager;

public class DefensePlant extends Plant {
    private final int health;
    private Image scondImage;

    public DefensePlant(int solarCost, String plantName, int health, int x, int y) {
        super(solarCost, plantName, x, y);
        this.health = health;
        BlockZombie();
    }

    public Image getScondImage() {
        return scondImage;
    }

    public void setScondImage(Image scondImage) {
        this.scondImage = scondImage;
    }

    public void BlockZombie() {
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            if (this.scondImage == null || getImageView() == null) {
                return;
            }
            Integer hp = GameState.getInstance().getPlantsHealth().get(getImageView());
            if (hp != null && hp <= 25 && getImageView().getImage() != this.scondImage) {
                getImageView().setImage(scondImage);
            }
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
        TimelineManager.getInstance().add(timeline);
        getAllTimelines().add(timeline);
    }

    public int getHealth() {
        return health;
    }
}
