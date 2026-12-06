package org.example.plantvszombies.Model.Zombies;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.example.plantvszombies.Model.Game.GameRoot;
import org.example.plantvszombies.Model.Game.GameState;
import org.example.plantvszombies.Model.ResistantZombie;

public class ConeHeadZombie extends ResistantZombie {
    private boolean coneLost = false;

    public ConeHeadZombie(double y) {
        super(100, 2, 1);
        Image walk = new Image(getClass().getResource("/images/coneheadZombie.gif").toExternalForm());
        Image eat = new Image(getClass().getResource("/images/coneheadEat.gif").toExternalForm());
        setImage(walk);
        setEatImage(eat);

        ImageView imageView = new ImageView(walk);
        imageView.setFitHeight(120);
        imageView.setFitWidth(90);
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

    @Override
    public void onDamage(int remainingHp) {
        if (!coneLost && remainingHp <= 50) {
            coneLost = true;
            Image normalWalk = new Image(getClass().getResource("/images/NormalZombie.gif").toExternalForm());
            Image normalEat = new Image(getClass().getResource("/images/NormalEat.gif").toExternalForm());
            setImage(normalWalk);
            setEatImage(normalEat);
            if (isEating()) {
                setGifImageEat();
            } else {
                setGifImage();
            }
        }
    }
}
