package org.example.plantvszombies.Model.Zombies;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.example.plantvszombies.Model.Game.GameRoot;
import org.example.plantvszombies.Model.Game.GameState;
import org.example.plantvszombies.Model.ResistantZombie;

public class ScreenDoorZombie extends ResistantZombie {
    private boolean doorLost = false;

    public ScreenDoorZombie(double y) {
        super(110, 2, 2);
        Image walk = new Image(getClass().getResource("/images/screenDoorWalk.gif").toExternalForm());
        Image eat = new Image(getClass().getResource("/images/screenDoorEat.gif").toExternalForm());
        Image lostArmWalk = new Image(getClass().getResource("/images/normalWalkLostArm.gif").toExternalForm());
        Image lostArmEat = new Image(getClass().getResource("/images/normalEatLostArm.gif").toExternalForm());
        setImage(walk);
        setEatImage(eat);
        setLostArmImages(lostArmWalk, lostArmEat);
        setArmLossThreshold(25);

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

    @Override
    public void onDamage(int remainingHp) {
        if (!doorLost && remainingHp <= 60) {
            doorLost = true;
            if (getImageView() != null) {
                GameState.getInstance().getScreenDoorZombiesHealth().put(getImageView(), 0);
                getImageView().setFitWidth(90);
                getImageView().setFitHeight(105);
                getImageView().setLayoutY(getImageView().getLayoutY() + 8);
            }
            setImage(new Image(getClass().getResource("/images/NormalZombie.gif").toExternalForm()));
            setEatImage(new Image(getClass().getResource("/images/NormalEat.gif").toExternalForm()));
            if (isEating()) {
                setGifImageEat();
            } else {
                setGifImage();
            }
        }
        super.onDamage(remainingHp);
    }
}
