package org.example.plantvszombies.Model.Zombies;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.example.plantvszombies.Model.Game.GameRoot;
import org.example.plantvszombies.Model.Game.GameState;
import org.example.plantvszombies.Model.SpecialAbility;
import org.example.plantvszombies.Model.SpecialZombie;

public class FlagZombie extends SpecialZombie {
    public FlagZombie(double y) {
        super(60, 3, 2, SpecialAbility.Fast);
        Image walk = new Image(getClass().getResource("/images/flagZombie.gif").toExternalForm());
        Image eat = new Image(getClass().getResource("/images/flagEat.gif").toExternalForm());
        Image lostArmWalk = new Image(getClass().getResource("/images/flagWalkLostArm.gif").toExternalForm());
        Image lostArmEat = new Image(getClass().getResource("/images/flagEatLostArm.gif").toExternalForm());
        Image death = new Image(getClass().getResource("/images/flagDeath.gif").toExternalForm());
        setImage(walk);
        setEatImage(eat);
        setLostArmImages(lostArmWalk, lostArmEat);
        setArmLossThreshold(30);
        setDeathImage(death);
        setDeathLayout(158.0, 120.0, -46.0, 3.0);

        ImageView imageView = new ImageView(walk);
        imageView.setFitHeight(120);
        imageView.setFitWidth(105);
        imageView.setPreserveRatio(true);
        imageView.setLayoutX(1100);
        imageView.setLayoutY(y - 5);
        setImageView(imageView);

        GameState.getInstance().getZombies().add(imageView);
        GameState.getInstance().getZombiesHealth().put(imageView, getHealth());
        GameRoot.getInstance().getGamePane().getChildren().add(imageView);
        GameState.getInstance().getZombiesClass().put(imageView, this);
        startMoving();
    }
}
