package org.example.plantvszombies.Model.Plants;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;
import org.example.plantvszombies.Model.Game.GameRoot;
import org.example.plantvszombies.Model.Game.GameState;
import org.example.plantvszombies.Model.Game.TimelineManager;
import org.example.plantvszombies.Model.ProductionPlant;

public class SunShroom extends ProductionPlant {
    public SunShroom(double row, double col, int x, int y) {
        super(25, "SunShroom", 10, 15, x, y);
        Image smallImg = new Image(getClass().getResource("/images/sun_Shroom.gif").toExternalForm());
        Image bigImg = new Image(getClass().getResource("/images/sun_ShroomBig.gif").toExternalForm());
        ImageView imageView = new ImageView(smallImg);
        imageView.setFitHeight(50);
        imageView.setFitWidth(46);
        imageView.setPreserveRatio(true);
        imageView.setLayoutX(col + 8);
        imageView.setLayoutY(row + 18);
        GameRoot.getInstance().getGamePane().getChildren().add(imageView);
        setImageView(imageView);
        GameState.getInstance().getPlants().add(imageView);
        GameState.getInstance().getPlantsHealth().put(imageView, 5);
        setCol(col);
        setRow(row);
        startProduction();

        Timeline growTimeline = new Timeline(new KeyFrame(Duration.seconds(30), e -> {
            setDestructionRate(25);
            imageView.setImage(bigImg);
            imageView.setFitHeight(68);
            imageView.setFitWidth(62);
            imageView.setLayoutX(col + 2);
            imageView.setLayoutY(row + 4);
        }));
        growTimeline.setCycleCount(1);
        growTimeline.play();
        TimelineManager.getInstance().add(growTimeline);
        getAllTimelines().add(growTimeline);
    }

    public void startProduction() {
        Timeline timeline = new Timeline(new KeyFrame(
                Duration.seconds(this.getProductionTime()),
                e -> produce()
        ));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
        TimelineManager.getInstance().add(timeline);
        getAllTimelines().add(timeline);
    }
}
