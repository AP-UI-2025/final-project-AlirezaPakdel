package org.example.plantvszombies.Model;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.RotateTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.scene.control.Alert;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.effect.Effect;
import javafx.scene.effect.Light;
import javafx.scene.effect.Lighting;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import org.example.plantvszombies.Controller.HelloController;
import org.example.plantvszombies.Controller.MusicPlayer;
import org.example.plantvszombies.Controller.PlayerController;
import org.example.plantvszombies.Controller.SoundManager;
import org.example.plantvszombies.HelloApplication;
import org.example.plantvszombies.Model.Game.GameRoot;
import org.example.plantvszombies.Model.Game.GameState;
import org.example.plantvszombies.Model.Game.TimelineManager;

import java.util.ArrayList;

public class Zombie {
    private int health;
    private int speed;
    private int baseSpeed;
    private int damage;
    private ImageView imageView;
    private ImageView iceTrapView;
    private Timeline moveTimeline;
    private Timeline eatTimeline;
    private boolean eating = false;
    private boolean dead = false;
    private boolean burning = false;
    private boolean frozen = false;
    private boolean hasReachedHouse = false;
    private Image image;
    private Image eatImage;
    private Image lostArmImage;
    private Image lostArmEatImage;
    private Image armPieceImage = new Image(HelloApplication.class.getResourceAsStream("/images/zombieArm.png"));
    private Image headPieceImage = new Image(HelloApplication.class.getResourceAsStream("/images/zombieHead.png"));
    private int armLossThreshold = 25;
    private boolean armLost = false;
    private double deathFitWidth = 98.0;
    private double deathFitHeight = 85.0;
    private double deathOffsetX = -30.0;
    private double deathOffsetY = 5.0;
    private Image bourn = new Image(HelloApplication.class.getResourceAsStream("/images/born.gif"));
    private Image deathImage = new Image(HelloApplication.class.getResourceAsStream("/images/zombieDeath.gif"));

    public void setDeathImage(Image deathImage) {
        this.deathImage = deathImage;
    }

    public Image getDeathImage() {
        return deathImage;
    }

    public void setLostArmImages(Image lostArmWalk, Image lostArmEat) {
        this.lostArmImage = lostArmWalk;
        this.lostArmEatImage = lostArmEat;
    }

    public void setArmLossThreshold(int armLossThreshold) {
        this.armLossThreshold = armLossThreshold;
    }

    public void setArmPieceImage(Image armPieceImage) {
        this.armPieceImage = armPieceImage;
    }

    public void setHeadPieceImage(Image headPieceImage) {
        this.headPieceImage = headPieceImage;
    }

    public void setDeathLayout(double fitWidth, double fitHeight, double offsetX, double offsetY) {
        this.deathFitWidth = fitWidth;
        this.deathFitHeight = fitHeight;
        this.deathOffsetX = offsetX;
        this.deathOffsetY = offsetY;
    }

    public void onDamage(int remainingHp) {
        checkArmLoss(remainingHp);
    }

    protected void checkArmLoss(int remainingHp) {
        if (!armLost && remainingHp > 0 && remainingHp <= armLossThreshold) {
            loseArm();
        }
    }

    private void loseArm() {
        if (armLost || dead || burning || imageView == null) {
            return;
        }
        armLost = true;
        SoundManager.playLimbsPop();
        spawnDetachedArm();
        if (lostArmImage != null) {
            setImage(lostArmImage);
        }
        if (lostArmEatImage != null) {
            setEatImage(lostArmEatImage);
        }
        if (eating) {
            setGifImageEat();
        } else {
            setGifImage();
        }
    }

    private void spawnDetachedArm() {
        if (armPieceImage == null || imageView == null) {
            return;
        }
        double startX = imageView.getLayoutX() + imageView.getFitWidth() * 0.42;
        double startY = imageView.getLayoutY() + imageView.getFitHeight() * 0.44;
        spawnFallingPiece(armPieceImage, startX, startY, 22, 34, 12, 38, 76, 0.48, 0.45);
    }

    private void spawnDetachedHead() {
        if (headPieceImage == null || imageView == null) {
            return;
        }
        double startX = imageView.getLayoutX() + imageView.getFitWidth() * 0.14;
        double startY = imageView.getLayoutY() + 4;
        spawnFallingPiece(headPieceImage, startX, startY, 44, 44, -22, 64, -125, 0.62, 0.40);
    }

    protected void spawnFallingPiece(Image img, double startX, double startY,
                                     double fitW, double fitH,
                                     double dx, double dropY, double rotateDeg,
                                     double fallSeconds, double holdSeconds) {
        ImageView piece = new ImageView(img);
        piece.setFitWidth(fitW);
        piece.setFitHeight(fitH);
        piece.setPreserveRatio(true);
        piece.setMouseTransparent(true);
        piece.setLayoutX(startX);
        piece.setLayoutY(startY);
        GameRoot.getInstance().getGamePane().getChildren().add(piece);

        TranslateTransition fallX = new TranslateTransition(Duration.seconds(fallSeconds), piece);
        fallX.setByX(dx);
        fallX.setInterpolator(Interpolator.EASE_OUT);

        TranslateTransition drop = new TranslateTransition(Duration.seconds(fallSeconds * 0.78), piece);
        drop.setByY(dropY);
        drop.setInterpolator(Interpolator.EASE_IN);

        TranslateTransition bounceUp = new TranslateTransition(Duration.seconds(fallSeconds * 0.12), piece);
        bounceUp.setByY(-6);
        bounceUp.setInterpolator(Interpolator.EASE_OUT);

        TranslateTransition bounceDown = new TranslateTransition(Duration.seconds(fallSeconds * 0.12), piece);
        bounceDown.setByY(6);
        bounceDown.setInterpolator(Interpolator.EASE_IN);

        RotateTransition spin = new RotateTransition(Duration.seconds(fallSeconds * 0.88), piece);
        spin.setByAngle(rotateDeg);
        spin.setInterpolator(Interpolator.EASE_OUT);

        SequentialTransition yMotion = new SequentialTransition(drop, bounceUp, bounceDown);
        ParallelTransition fallAnim = new ParallelTransition(fallX, yMotion, spin);

        PauseTransition hold = new PauseTransition(Duration.seconds(holdSeconds));
        FadeTransition fadeOut = new FadeTransition(Duration.millis(420), piece);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);

        SequentialTransition sequence = new SequentialTransition(fallAnim, hold, fadeOut);
        sequence.setOnFinished(ev -> GameRoot.getInstance().getGamePane().getChildren().remove(piece));
        sequence.play();
    }

    public Zombie(int health, int speed, int damage) {
        this.health = health;
        this.speed = speed;
        this.baseSpeed = speed;
        this.damage = damage;
    }

    public Image getBourn() {
        return bourn;
    }

    public void setBourn(Image bourn) {
        this.bourn = bourn;
    }

    public Timeline getMoveTimeline() {
        return moveTimeline;
    }

    public Image getImage() {
        return image;
    }

    public void setImage(Image image) {
        this.image = image;
    }

    public Image getEatImage() {
        return eatImage;
    }

    public void setEatImage(Image eatImage) {
        this.eatImage = eatImage;
    }

    public boolean isEating() {
        return eating;
    }

    public boolean isDead() {
        return dead;
    }

    public int getBaseSpeed() {
        return baseSpeed;
    }

    public void setBaseSpeed(int baseSpeed) {
        this.baseSpeed = baseSpeed;
    }

    public void startMoving() {
        moveTimeline = new Timeline(new KeyFrame(Duration.millis(100), e -> moveZombie()));
        moveTimeline.setCycleCount(Timeline.INDEFINITE);
        moveTimeline.play();
        TimelineManager.getInstance().add(moveTimeline);
    }

    private void moveZombie() {
        if (dead || burning || frozen || eating) {
            return;
        }

        Integer zombieHP = GameState.getInstance().getZombiesHealth().get(imageView);
        if (zombieHP == null || zombieHP <= 0) {
            die();
            return;
        }

        for (LawnMower mower : GameRoot.getInstance().mowers) {
            mower.checkCollisionWithZombie(imageView);
        }
        if (dead) {
            return;
        }

        ImageView targetPlant = null;
        double zombieBottom = imageView.getLayoutY() + imageView.getFitHeight();
        for (ImageView plant : new ArrayList<>(GameState.getInstance().getPlants())) {
            double plantBottom = plant.getLayoutY() + plant.getFitHeight();
            if (Math.abs(zombieBottom - plantBottom) <= 60
                    && imageView.getBoundsInParent().intersects(plant.getBoundsInParent())) {
                targetPlant = plant;
                break;
            }
        }

        if (targetPlant != null) {
            startEating(targetPlant);
            return;
        }

        imageView.setLayoutX(imageView.getLayoutX() - speed);

        if (imageView.getLayoutX() < 150 && !hasReachedHouse) {
            hasReachedHouse = true;
            if (!GameState.isIsGameOver()) {
                GameState.setIsGameOver(true);
                SoundManager.playLose();
                TimelineManager.getInstance().clear();
                MusicPlayer.getInstance().playMenu();
                if (HelloController.logInPlayer != null) {
                    PlayerController.increaseLoses(HelloController.logInPlayer.getUserName());
                    HelloController.logInPlayer = PlayerController.LogIn(
                            HelloController.logInPlayer.getUserName(),
                            HelloController.logInPlayer.getPassword()
                    );
                }

                HelloApplication.showAlert(
                        Alert.AlertType.INFORMATION,
                        "Game Over",
                        "Zombies ate your brains!",
                        "A zombie reached your house. Better luck next time!",
                        false
                );

                HelloApplication.switchView("HomePageView.fxml");
            }
        }
    }

    private void startEating(ImageView plant) {
        eating = true;
        if (moveTimeline != null) {
            moveTimeline.stop();
        }
        setGifImageEat();
        stopEatTimeline();
        eatTimeline = new Timeline(new KeyFrame(Duration.millis(850), event -> eatPlant(plant)));
        eatTimeline.setCycleCount(Timeline.INDEFINITE);
        eatTimeline.play();
        TimelineManager.getInstance().add(eatTimeline);
    }

    private void stopEatTimeline() {
        if (eatTimeline != null) {
            TimelineManager.getInstance().remove(eatTimeline);
            eatTimeline = null;
        }
    }

    protected void setGifImageEat() {
        if (eatImage != null && imageView != null && imageView.getImage() != eatImage) {
            imageView.setImage(eatImage);
        }
    }

    protected void setGifImage() {
        if (image != null && imageView != null && imageView.getImage() != image) {
            imageView.setImage(image);
        }
    }

    private void eatPlant(ImageView plant) {
        if (dead || burning || frozen) {
            return;
        }

        Integer currentHP = GameState.getInstance().getPlantsHealth().get(plant);
        if (currentHP == null) {
            resumeWalking();
            return;
        }

        SoundManager.playChomp();
        int newHP = currentHP - damage;
        GameState.getInstance().getPlantsHealth().put(plant, newHP);

        if (newHP <= 0) {
            Plant plantObj = GameState.getInstance().getPlantsClass().get(plant);
            if (plantObj != null) {
                for (Timeline ti : new ArrayList<>(plantObj.getAllTimelines())) {
                    TimelineManager.getInstance().remove(ti);
                }
                GameRoot.getInstance().setPlantPlaced(plantObj.getX(), plantObj.getY(), false);
            }
            GameState.getInstance().getPlants().remove(plant);
            GameState.getInstance().getPlantsClass().remove(plant);
            GameState.getInstance().getPlantsHealth().remove(plant);
            GameRoot.getInstance().getGamePane().getChildren().remove(plant);
            resumeWalking();
        }
    }

    private void resumeWalking() {
        eating = false;
        stopEatTimeline();
        if (!dead && !burning && !frozen) {
            setGifImage();
            if (moveTimeline != null) {
                moveTimeline.play();
            }
        }
    }

    public void die() {
        if (dead) {
            return;
        }
        if (!armLost) {
            armLost = true;
            spawnDetachedArm();
        }
        SoundManager.playLimbsPop();
        spawnDetachedHead();
        cleanupBeforeDeath();

        if (deathImage != null && imageView != null) {
            Timeline fallSfx = new Timeline(new KeyFrame(Duration.seconds(1.2), e -> SoundManager.playZombieFall()));
            fallSfx.setCycleCount(1);
            fallSfx.play();
            TimelineManager.getInstance().add(fallSfx);

            double oldBottomY = imageView.getLayoutY() + imageView.getFitHeight();
            imageView.setEffect(null);
            imageView.setFitWidth(deathFitWidth);
            imageView.setFitHeight(deathFitHeight);
            imageView.setPreserveRatio(true);
            imageView.setLayoutX(imageView.getLayoutX() + deathOffsetX);
            imageView.setLayoutY(oldBottomY - deathFitHeight + deathOffsetY);
            imageView.setImage(deathImage);
            GameState.getInstance().incrementDyingZombies();

            PauseTransition holdBody = new PauseTransition(Duration.seconds(1.50));
            FadeTransition fadeOutBody = new FadeTransition(Duration.millis(420), imageView);
            fadeOutBody.setFromValue(1.0);
            fadeOutBody.setToValue(0.0);
            SequentialTransition finishSeq = new SequentialTransition(holdBody, fadeOutBody);
            finishSeq.setOnFinished(e -> {
                GameRoot.getInstance().getGamePane().getChildren().remove(imageView);
                GameState.getInstance().decrementDyingZombies();
            });
            finishSeq.play();
        } else {
            GameRoot.getInstance().getGamePane().getChildren().remove(imageView);
        }
    }

    public void dieInstant() {
        if (dead) {
            return;
        }
        cleanupBeforeDeath();
        GameRoot.getInstance().getGamePane().getChildren().remove(imageView);
    }

    private void clearIceTrap() {
        if (iceTrapView != null) {
            GameRoot.getInstance().getGamePane().getChildren().remove(iceTrapView);
            iceTrapView = null;
        }
    }

    private void cleanupBeforeDeath() {
        dead = true;
        eating = false;
        stopEatTimeline();
        clearIceTrap();
        if (moveTimeline != null) {
            TimelineManager.getInstance().remove(moveTimeline);
        }
        GameState.getInstance().getZombies().remove(imageView);
        GameState.getInstance().getZombiesHealth().remove(imageView);
        GameState.getInstance().getZombiesClass().remove(imageView);
        GameState.getInstance().getScreenDoorZombiesHealth().remove(imageView);
    }

    public void getBorn() {
        if (dead || burning) {
            return;
        }
        burning = true;
        eating = false;
        stopEatTimeline();
        if (moveTimeline != null) {
            moveTimeline.stop();
        }
        imageView.setEffect(null);
        imageView.setImage(bourn);
        GameState.getInstance().incrementDyingZombies();
        Timeline born = new Timeline(new KeyFrame(Duration.seconds(1.2), event -> {
            dieInstant();
            GameState.getInstance().decrementDyingZombies();
        }));
        born.setCycleCount(1);
        born.play();
        TimelineManager.getInstance().add(born);
    }

    public static Effect createFrostEffect(boolean frozenSolid) {
        ColorAdjust base = new ColorAdjust();
        base.setSaturation(frozenSolid ? -0.45 : -0.25);
        base.setBrightness(frozenSolid ? 0.16 : 0.08);

        Light.Distant iceLight = new Light.Distant();
        iceLight.setAzimuth(45);
        iceLight.setElevation(72);
        iceLight.setColor(frozenSolid ? Color.rgb(160, 228, 255) : Color.rgb(135, 215, 255));

        Lighting lighting = new Lighting(iceLight);
        lighting.setSurfaceScale(0.0);
        lighting.setDiffuseConstant(1.15);
        lighting.setSpecularConstant(0.22);
        lighting.setContentInput(base);
        return lighting;
    }

    public void getIce() {
        if (dead || burning) {
            return;
        }
        frozen = true;
        if (moveTimeline != null) {
            moveTimeline.stop();
        }
        if (eatTimeline != null) {
            eatTimeline.pause();
        }

        imageView.setEffect(createFrostEffect(true));

        clearIceTrap();
        Image trapImg = new Image(getClass().getResource("/images/iceTrap.png").toExternalForm());
        iceTrapView = new ImageView(trapImg);
        iceTrapView.setFitWidth(72);
        iceTrapView.setFitHeight(32);
        iceTrapView.setPreserveRatio(true);
        iceTrapView.setMouseTransparent(true);
        iceTrapView.setOpacity(0.0);
        iceTrapView.setLayoutX(imageView.getLayoutX() + 10);
        iceTrapView.setLayoutY(imageView.getLayoutY() + imageView.getFitHeight() - 24);
        GameRoot.getInstance().getGamePane().getChildren().add(iceTrapView);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(220), iceTrapView);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(0.85);
        fadeIn.play();

        Timeline unfreeze = new Timeline(new KeyFrame(Duration.seconds(5), event -> {
            frozen = false;
            if (iceTrapView != null) {
                ImageView trapToFade = iceTrapView;
                iceTrapView = null;
                FadeTransition fadeOut = new FadeTransition(Duration.millis(380), trapToFade);
                fadeOut.setFromValue(0.85);
                fadeOut.setToValue(0.0);
                fadeOut.setOnFinished(ev -> GameRoot.getInstance().getGamePane().getChildren().remove(trapToFade));
                fadeOut.play();
            }
            if (imageView != null) {
                imageView.setEffect(null);
            }
            if (!dead && !burning) {
                if (eating && eatTimeline != null) {
                    eatTimeline.play();
                } else if (moveTimeline != null) {
                    moveTimeline.play();
                }
            }
        }));
        unfreeze.setCycleCount(1);
        unfreeze.play();
        TimelineManager.getInstance().add(unfreeze);
    }

    public ImageView getImageView() {
        return imageView;
    }

    public void setImageView(ImageView imageView) {
        this.imageView = imageView;
        if (this.imageView != null) {
            this.imageView.setMouseTransparent(true);
        }
    }

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = health;
    }

    public int getSpeed() {
        return speed;
    }

    public void setSpeed(int speed) {
        this.speed = speed;
    }

    public int getDamage() {
        return damage;
    }

    public void setDamage(int damage) {
        this.damage = damage;
    }
}
