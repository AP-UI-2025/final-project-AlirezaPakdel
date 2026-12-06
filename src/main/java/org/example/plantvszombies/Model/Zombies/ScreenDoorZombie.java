package org.example.plantvszombies.Model.Zombies;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.example.plantvszombies.Model.Game.GameRoot;
import org.example.plantvszombies.Model.Game.GameState;
import org.example.plantvszombies.Model.ResistantZombie;

public class ScreenDoorZombie extends ResistantZombie {
    public ScreenDoorZombie(double y) {
        super(110, 2, 2);
        Image walk = new Image(getClass().getResource("/images/screenDoorWalk.gif").toExternalForm());
        Image eat = new Image(getClass().getResource("/images/screenDoorEat.gif").toExternalForm());
        setImage(walk);
        setEatImage(eat);

        ImageView imageView = new ImageView(walk);
        GameState.getInstance().getScreenDoorZombiesHealth().put(imageView, 50);
        imageView.setFitHeight(115);
        imageView.setFitWidth(100);
        imageView.setPreserveRatio(true);
        imageView.setLayoutX(1100);
        imageView.setLayoutY(y);
        setImageView(imageView);

        GameState.getInstance().getZombies().add(imageView);
        GameState.getInstance().getZombiesHealth().put(imageView, getHealth());
        GameRoot.getInstance().getGamePane().getChildren().add(imageView);
        GameState.getInstance().getZombiesClass().put(imageView, this);
        startMoving();
    }
}
