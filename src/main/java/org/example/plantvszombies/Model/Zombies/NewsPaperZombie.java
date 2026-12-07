package org.example.plantvszombies.Model.Zombies;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;
import org.example.plantvszombies.Model.Game.GameRoot;
import org.example.plantvszombies.Model.Game.GameState;
import org.example.plantvszombies.Model.Game.TimelineManager;
import org.example.plantvszombies.Model.SpecialAbility;
import org.example.plantvszombies.Model.SpecialZombie;

public class NewsPaperZombie extends SpecialZombie {
    private final Timeline abilityTimeline;

    public NewsPaperZombie(double y) {
        super(150, 1, 2, SpecialAbility.GetAngry);
        Image walk = new Image(getClass().getResource("/images/newspaperZombieFirst.gif").toExternalForm());
        Image eat = new Image(getClass().getResource("/images/eatingWithNewsPaper.gif").toExternalForm());
        Image angry = new Image(getClass().getResource("/images/angryWithOutNewsPaper.gif").toExternalForm());
        Image angryEat = new Image(getClass().getResource("/images/angryNewsPaperEat.gif").toExternalForm());
        Image lostArmWalk = new Image(getClass().getResource("/images/angryNewsPaperLostArm.gif").toExternalForm());
        Image lostArmEat = new Image(getClass().getResource("/images/angryNewsPaperEatLostArm.gif").toExternalForm());
        Image death = new Image(getClass().getResource("/images/newspaperDeath.gif").toExternalForm());

        setImage(walk);
        setEatImage(eat);
        setAngry(angry);
        setAngryEat(angryEat);
        setLostArmImages(lostArmWalk, lostArmEat);
        setArmLossThreshold(50);
        setArmPieceImage(new Image(getClass().getResource("/images/newspaperArm.png").toExternalForm()));
        setHeadPieceImage(new Image(getClass().getResource("/images/newspaperHead.png").toExternalForm()));
        setDeathImage(death);
        setDeathLayout(127.0, 94.0, -26.0, 6.0);

        ImageView imageView = new ImageView(walk);
        imageView.setFitHeight(118);
        imageView.setFitWidth(96);
        imageView.setPreserveRatio(true);
        imageView.setLayoutX(1100);
        imageView.setLayoutY(y);
        setImageView(imageView);

        GameState.getInstance().getZombies().add(imageView);
        GameState.getInstance().getZombiesHealth().put(imageView, getHealth());
        GameRoot.getInstance().getGamePane().getChildren().add(imageView);
        GameState.getInstance().getZombiesClass().put(imageView, this);

        abilityTimeline = new Timeline(new KeyFrame(Duration.millis(400), event -> UseAbility()));
        abilityTimeline.setCycleCount(Timeline.INDEFINITE);
        abilityTimeline.play();
        TimelineManager.getInstance().add(abilityTimeline);

        startMoving();
    }

    @Override
    public void onDamage(int remainingHp) {
        UseAbility();
        super.onDamage(remainingHp);
    }

    @Override
    public void die() {
        TimelineManager.getInstance().remove(abilityTimeline);
        super.die();
    }

    @Override
    public void dieInstant() {
        TimelineManager.getInstance().remove(abilityTimeline);
        super.dieInstant();
    }
}
