package org.example.plantvszombies.Model.Zombies;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.example.plantvszombies.Model.Game.GameRoot;
import org.example.plantvszombies.Model.Game.GameState;
import org.example.plantvszombies.Model.ResistantZombie;

public class NormalZombie extends ResistantZombie {
    public NormalZombie(double y) {
        super(50, 2, 1);
        Image walk = new Image(getClass().getResource("/images/NormalZombie.gif").toExternalForm());
        Image eat = new Image(getClass().getResource("/images/NormalEat.gif").toExternalForm());
        Image lostArmWalk = new Image(getClass().getResource("/images/normalWalkLostArm.gif").toExternalForm());
        Image lostArmEat = new Image(getClass().getResource("/images/normalEatLostArm.gif").toExternalForm());
        setImage(walk);
        setEatImage(eat);
        setLostArmImages(lostArmWalk, lostArmEat);
        setArmLossThreshold(25);

        ImageView imageView = new ImageView(walk);
        imageView.setFitHeight(105);
        imageView.setFitWidth(90);
        imageView.setPreserveRatio(true);
        imageView.setLayoutX(1100);
        imageView.setLayoutY(y + 8);
        setImageView(imageView);

        GameState.getInstance().getZombies().add(imageView);
        GameState.getInstance().getZombiesHealth().put(imageView, getHealth());
        GameRoot.getInstance().getGamePane().getChildren().add(imageView);
        GameState.getInstance().getZombiesClass().put(imageView, this);
        startMoving();
    }
}
