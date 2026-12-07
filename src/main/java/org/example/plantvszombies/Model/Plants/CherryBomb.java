package org.example.plantvszombies.Model.Plants;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;
import org.example.plantvszombies.Model.DestructionType;
import org.example.plantvszombies.Model.ExplosivePlant;
import org.example.plantvszombies.Model.Game.GameRoot;
import org.example.plantvszombies.Model.Game.TimelineManager;

public class CherryBomb extends ExplosivePlant {
    public CherryBomb(double row, double col, int x, int y) {
        super(150, "CherryBomb", 9, 9, DestructionType.Square, x, y);
        Image image = new Image(getClass().getResource("/images/cherry_BeforeExplode.gif").toExternalForm());
        ImageView imageView = new ImageView(image);
        imageView.setFitHeight(74);
        imageView.setFitWidth(90);
        imageView.setPreserveRatio(true);
        imageView.setLayoutX(col - 10);
        imageView.setLayoutY(row + 2);
        setImageView(imageView);
        setRow(row);
        setCol(col);
        GameRoot.getInstance().getGamePane().getChildren().add(imageView);

        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> Explosion()));
        timeline.setCycleCount(1);
        timeline.play();
        TimelineManager.getInstance().add(timeline);
        getAllTimelines().add(timeline);
    }
}
