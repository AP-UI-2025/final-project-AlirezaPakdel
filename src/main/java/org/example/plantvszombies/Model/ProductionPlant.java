package org.example.plantvszombies.Model;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import org.example.plantvszombies.Model.Game.GameRoot;
import org.example.plantvszombies.Model.Game.TimelineManager;

public class ProductionPlant extends Plant {
    private int productionTime;
    private int destructionRate;

    public ProductionPlant(int solarCost, String plantName, int productionTime, int destructionRate, int x, int y) {
        super(solarCost, plantName, x, y);
        this.productionTime = productionTime;
        this.destructionRate = destructionRate;
    }

    public void produce() {
        Sun sun = new Sun(getRow(), getCol(), getDestructionRate());
        Timeline removeTimeline = new Timeline(new KeyFrame(Duration.seconds(6), e -> {
            GameRoot.getInstance().getGamePane().getChildren().remove(sun.getImageView());
        }));
        removeTimeline.setCycleCount(1);
        removeTimeline.play();
        TimelineManager.getInstance().add(removeTimeline);
    }

    public static void Production() {}

    public int getProductionTime() {
        return productionTime;
    }

    public void setProductionTime(int productionTime) {
        this.productionTime = productionTime;
    }

    public int getDestructionRate() {
        return destructionRate;
    }

    public void setDestructionRate(int destructionRate) {
        this.destructionRate = destructionRate;
    }
}
