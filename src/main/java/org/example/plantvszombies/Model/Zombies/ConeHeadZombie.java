package org.example.plantvszombies.Model.Zombies;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.example.plantvszombies.Model.Game.GameRoot;
import org.example.plantvszombies.Model.Game.GameState;
import org.example.plantvszombies.Model.ResistantZombie;

public class ConeHeadZombie extends ResistantZombie {
    private int coneStage = 1;
    private final Image walkStage2;
    private final Image walkStage3;
    private final Image eatStage2;
    private final Image eatStage3;
    private final Image conePiece;

    public ConeHeadZombie(double y) {
        super(100, 2, 1);
        Image walk = new Image(getClass().getResource("/images/coneheadZombie.gif").toExternalForm());
        Image eat = new Image(getClass().getResource("/images/coneheadEat.gif").toExternalForm());
        walkStage2 = new Image(getClass().getResource("/images/coneheadWalk2.gif").toExternalForm());
        walkStage3 = new Image(getClass().getResource("/images/coneheadWalk3.gif").toExternalForm());
        eatStage2 = new Image(getClass().getResource("/images/coneheadEat2.gif").toExternalForm());
        eatStage3 = new Image(getClass().getResource("/images/coneheadEat3.gif").toExternalForm());
        conePiece = new Image(getClass().getResource("/images/zombieCone.png").toExternalForm());

        Image lostArmWalk = new Image(getClass().getResource("/images/normalWalkLostArm.gif").toExternalForm());
        Image lostArmEat = new Image(getClass().getResource("/images/normalEatLostArm.gif").toExternalForm());
        setImage(walk);
        setEatImage(eat);
        setLostArmImages(lostArmWalk, lostArmEat);
        setArmLossThreshold(25);

        ImageView imageView = new ImageView(walk);
        imageView.setFitHeight(118);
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

    private void refreshCurrentAnimation() {
        if (isEating()) {
            setGifImageEat();
        } else {
            setGifImage();
        }
    }

    @Override
    public void onDamage(int remainingHp) {
        if (coneStage == 1 && remainingHp <= 84 && remainingHp > 67) {
            coneStage = 2;
            setImage(walkStage2);
            setEatImage(eatStage2);
            refreshCurrentAnimation();
        } else if (coneStage <= 2 && remainingHp <= 67 && remainingHp > 50) {
            coneStage = 3;
            setImage(walkStage3);
            setEatImage(eatStage3);
            refreshCurrentAnimation();
        } else if (coneStage < 4 && remainingHp <= 50) {
            coneStage = 4;
            if (getImageView() != null) {
                spawnFallingPiece(
                        conePiece,
                        getImageView().getLayoutX() + 18,
                        getImageView().getLayoutY() + 2,
                        36,
                        36,
                        18,
                        84,
                        -135,
                        0.52,
                        0.38
                );
                getImageView().setFitHeight(105);
                getImageView().setLayoutY(getImageView().getLayoutY() + 13);
            }
            setImage(new Image(getClass().getResource("/images/NormalZombie.gif").toExternalForm()));
            setEatImage(new Image(getClass().getResource("/images/NormalEat.gif").toExternalForm()));
            refreshCurrentAnimation();
        }
        super.onDamage(remainingHp);
    }
}
