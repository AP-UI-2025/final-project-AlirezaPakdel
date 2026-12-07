package org.example.plantvszombies.Model;

import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.ParallelTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import org.example.plantvszombies.Controller.SoundManager;
import org.example.plantvszombies.Model.Game.GameRoot;
import org.example.plantvszombies.Model.Game.GameState;
import org.example.plantvszombies.Model.Game.TimelineManager;

import java.util.ArrayList;
import java.util.List;

public class ExplosivePlant extends Plant {
    private int destructionPower;
    private int destructionRange;
    private DestructionType destructionType;

    public ExplosivePlant(int solarCost, String plantName, int destructionPower, int destructionRange, DestructionType destructionType, int x, int y) {
        super(solarCost, plantName, x, y);
        this.destructionPower = destructionPower;
        this.destructionRange = destructionRange;
        this.destructionType = destructionType;
    }

    public void Explosion() {
        if (destructionType == DestructionType.Square) {
            SoundManager.playCherryBomb();
            showCherryBoomEffect();
            List<ImageView> targets = new ArrayList<>();

            double centerX = getCol() + this.getImageView().getBoundsInParent().getWidth() / 2;
            double centerY = getRow() + this.getImageView().getBoundsInParent().getHeight() / 2;

            double minX = centerX - GameRoot.getInstance().getTILE_WIDTH() * 1.5;
            double maxX = centerX + GameRoot.getInstance().getTILE_WIDTH() * 1.5;
            double minY = centerY - GameRoot.getInstance().getTILE_HEIGHT() * 1.5;
            double maxY = centerY + GameRoot.getInstance().getTILE_HEIGHT() * 1.5;

            for (ImageView zombieView : new ArrayList<>(GameState.getInstance().getZombies())) {
                double zx = zombieView.getLayoutX() + zombieView.getBoundsInParent().getWidth() / 2;
                double zy = zombieView.getLayoutY() + zombieView.getBoundsInParent().getHeight() / 2;
                if (zx >= minX && zx <= maxX && zy >= minY && zy <= maxY) {
                    targets.add(zombieView);
                }
            }
            for (ImageView zombieView : targets) {
                Zombie z = GameState.getInstance().getZombiesClass().get(zombieView);
                if (z != null) {
                    z.getBorn();
                }
                GameState.getInstance().getZombies().remove(zombieView);
            }
            removeExplosivePlant();
        } else if (destructionType == DestructionType.SquareIce) {
            SoundManager.playFreeze();
            showIceBurstEffect();
            for (ImageView zombieView : new ArrayList<>(GameState.getInstance().getZombies())) {
                Zombie z = GameState.getInstance().getZombiesClass().get(zombieView);
                if (z != null) {
                    z.getIce();
                }
            }
            removeExplosivePlant();
        } else if (destructionType == DestructionType.AllInFire) {
            SoundManager.playDoom();
            for (ImageView zombieView : new ArrayList<>(GameState.getInstance().getZombies())) {
                Zombie z = GameState.getInstance().getZombiesClass().get(zombieView);
                if (z != null) {
                    z.getBorn();
                }
            }
            GameState.getInstance().getZombies().clear();
            removeExplosivePlant();
        }
    }

    private void showCherryBoomEffect() {
        Rectangle warmFlash = new Rectangle(1200, 800, Color.rgb(255, 210, 120, 0.24));
        warmFlash.setMouseTransparent(true);
        GameRoot.getInstance().getGamePane().getChildren().add(warmFlash);
        FadeTransition flashFade = new FadeTransition(Duration.millis(360), warmFlash);
        flashFade.setFromValue(1.0);
        flashFade.setToValue(0.0);
        flashFade.setOnFinished(e -> GameRoot.getInstance().getGamePane().getChildren().remove(warmFlash));
        flashFade.play();

        Image boomImg = new Image(getClass().getResource("/images/cherryBoom.gif").toExternalForm());
        ImageView boom = new ImageView(boomImg);
        boom.setFitWidth(240);
        boom.setFitHeight(210);
        boom.setPreserveRatio(true);
        boom.setMouseTransparent(true);
        boom.setLayoutX(getCol() - 88);
        boom.setLayoutY(getRow() - 68);
        GameRoot.getInstance().getGamePane().getChildren().add(boom);

        Timeline removeBoom = new Timeline(new KeyFrame(Duration.millis(940), e -> {
            GameRoot.getInstance().getGamePane().getChildren().remove(boom);
        }));
        removeBoom.setCycleCount(1);
        removeBoom.play();
        TimelineManager.getInstance().add(removeBoom);
    }

    private void showIceBurstEffect() {
        Rectangle frostFlash = new Rectangle(1200, 800, Color.rgb(180, 235, 255, 0.34));
        frostFlash.setMouseTransparent(true);
        GameRoot.getInstance().getGamePane().getChildren().add(frostFlash);

        FadeTransition flashFade = new FadeTransition(Duration.millis(850), frostFlash);
        flashFade.setFromValue(1.0);
        flashFade.setToValue(0.0);
        flashFade.setOnFinished(e -> GameRoot.getInstance().getGamePane().getChildren().remove(frostFlash));
        flashFade.play();

        Image snowImg = new Image(getClass().getResource("/images/iceSnow.png").toExternalForm());
        ImageView snow = new ImageView(snowImg);
        snow.setFitWidth(760);
        snow.setFitHeight(540);
        snow.setPreserveRatio(true);
        snow.setMouseTransparent(true);
        snow.setLayoutX(220);
        snow.setLayoutY(160);
        GameRoot.getInstance().getGamePane().getChildren().add(snow);

        FadeTransition fade = new FadeTransition(Duration.millis(1300), snow);
        fade.setFromValue(0.92);
        fade.setToValue(0.0);
        TranslateTransition drift = new TranslateTransition(Duration.millis(1300), snow);
        drift.setFromY(-15);
        drift.setToY(45);

        ParallelTransition anim = new ParallelTransition(fade, drift);
        anim.setOnFinished(e -> GameRoot.getInstance().getGamePane().getChildren().remove(snow));
        anim.play();
    }

    private void removeExplosivePlant() {
        GameRoot.getInstance().getGamePane().getChildren().remove(this.getImageView());
        GameRoot.getInstance().setPlantPlaced(getX(), getY(), false);
        GameState.getInstance().getPlants().remove(this.getImageView());
        GameState.getInstance().getPlantsClass().remove(this.getImageView());
    }

    public int getDestructionPower() {
        return destructionPower;
    }

    public void setDestructionPower(int destructionPower) {
        this.destructionPower = destructionPower;
    }

    public int getDestructionRange() {
        return destructionRange;
    }

    public void setDestructionRange(int destructionRange) {
        this.destructionRange = destructionRange;
    }

    public DestructionType getDestructionType() {
        return destructionType;
    }

    public void setDestructionType(DestructionType destructionType) {
        this.destructionType = destructionType;
    }
}
