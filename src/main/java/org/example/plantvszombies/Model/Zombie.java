package org.example.plantvszombies.Model;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.Alert;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;
import org.example.plantvszombies.Controller.HelloController;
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
    private Timeline moveTimeline;
    private Timeline eatTimeline;
    private boolean eating = false;
    private boolean dead = false;
    private boolean burning = false;
    private boolean frozen = false;
    private boolean hasReachedHouse = false;
    private Image image;
    private Image eatImage;
    private Image bourn = new Image(HelloApplication.class.getResourceAsStream("/images/born.gif"));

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
        dead = true;
        eating = false;
        stopEatTimeline();
        if (moveTimeline != null) {
            TimelineManager.getInstance().remove(moveTimeline);
        }
        GameRoot.getInstance().getGamePane().getChildren().remove(imageView);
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
        Timeline born = new Timeline(new KeyFrame(Duration.seconds(1.2), event -> die()));
        born.setCycleCount(1);
        born.play();
        TimelineManager.getInstance().add(born);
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

        ColorAdjust blueEffect = new ColorAdjust();
        blueEffect.setHue(-0.55);
        blueEffect.setSaturation(0.35);
        imageView.setEffect(blueEffect);

        Timeline unfreeze = new Timeline(new KeyFrame(Duration.seconds(5), event -> {
            frozen = false;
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
