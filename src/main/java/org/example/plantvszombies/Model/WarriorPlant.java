package org.example.plantvszombies.Model;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;
import org.example.plantvszombies.Controller.SoundManager;
import org.example.plantvszombies.Model.Game.GameRoot;
import org.example.plantvszombies.Model.Game.GameState;
import org.example.plantvszombies.Model.Game.TimelineManager;

import java.util.ArrayList;

public class WarriorPlant extends Plant {
    private int attackPower;
    private int attackSpeed;
    private BulletType bulletType;
    private Timeline shootTimeline;
    private Timeline shootTimeline2;

    public WarriorPlant(int solarCost, String plantName, int attackPower, int attackSpeed, BulletType bulletType, int x, int y) {
        super(solarCost, plantName, x, y);
        this.attackPower = attackPower;
        this.attackSpeed = attackSpeed;
        this.bulletType = bulletType;
    }

    protected void startRowWatcher() {
        Timeline watcher = new Timeline(new KeyFrame(Duration.seconds(1.0), event -> {
            if (isZombieAheadInRow()) {
                if (shootTimeline == null) {
                    startShooting();
                }
            } else {
                stopShooting();
            }
        }));
        watcher.setCycleCount(Timeline.INDEFINITE);
        watcher.play();
        TimelineManager.getInstance().add(watcher);
        getAllTimelines().add(watcher);
    }

    protected boolean isZombieAheadInRow() {
        double plantCenterY = getRow() + 35;
        for (ImageView zombie : new ArrayList<>(GameState.getInstance().getZombies())) {
            double zombieCenterY = zombie.getLayoutY() + zombie.getBoundsInParent().getHeight() / 2.0;
            if (Math.abs(zombieCenterY - plantCenterY) <= 55 && zombie.getLayoutX() >= getCol() - 10) {
                return true;
            }
        }
        return false;
    }

    protected void stopShooting() {
        if (shootTimeline != null) {
            TimelineManager.getInstance().remove(shootTimeline);
            shootTimeline = null;
        }
        if (shootTimeline2 != null) {
            TimelineManager.getInstance().remove(shootTimeline2);
            shootTimeline2 = null;
        }
    }

    public void Shoot() {
        String imgPath;
        double fitW = 20, fitH = 20, offsetX = 35, offsetY = 5;
        switch (bulletType) {
            case Snowy -> {
                imgPath = "/images/snowyPea.png";
                offsetX = 28;
            }
            case Smoke -> {
                imgPath = "/images/puff.png";
                offsetX = 20;
                offsetY = 12;
            }
            case Fume -> {
                imgPath = "/images/fume.png";
                fitW = 90;
                fitH = 44;
                offsetX = 38;
                offsetY = 8;
            }
            default -> imgPath = "/images/pea.png";
        }

        Image peaImg = new Image(getClass().getResource(imgPath).toExternalForm());
        ImageView pea = new ImageView(peaImg);
        pea.setFitWidth(fitW);
        pea.setFitHeight(fitH);
        pea.setPreserveRatio(true);
        pea.setLayoutX(getCol() + offsetX);
        pea.setLayoutY(getRow() + offsetY);
        GameRoot.getInstance().getGamePane().getChildren().add(pea);
        SoundManager.playShoot();

        final Timeline[] holder = new Timeline[1];
        final boolean[] hit = {false};
        Timeline movePea = new Timeline(new KeyFrame(Duration.millis(20), e -> {
            if (hit[0]) {
                return;
            }
            pea.setLayoutX(pea.getLayoutX() + 6);

            if (pea.getLayoutX() > 1220) {
                hit[0] = true;
                GameRoot.getInstance().getGamePane().getChildren().remove(pea);
                TimelineManager.getInstance().remove(holder[0]);
                return;
            }

            double plantCenterY = getRow() + 35;
            for (ImageView zombie : new ArrayList<>(GameState.getInstance().getZombies())) {
                double zombieCenterY = zombie.getLayoutY() + zombie.getBoundsInParent().getHeight() / 2.0;
                if (Math.abs(zombieCenterY - plantCenterY) <= 55
                        && pea.getBoundsInParent().intersects(zombie.getBoundsInParent())) {
                    hit[0] = true;
                    GameRoot.getInstance().getGamePane().getChildren().remove(pea);
                    TimelineManager.getInstance().remove(holder[0]);
                    applyHitToZombie(zombie);
                    return;
                }
            }
        }));
        holder[0] = movePea;
        movePea.setCycleCount(Timeline.INDEFINITE);
        movePea.play();
        TimelineManager.getInstance().add(movePea);
    }

    private void applyHitToZombie(ImageView zombie) {
        SoundManager.playSplat();
        Zombie z = GameState.getInstance().getZombiesClass().get(zombie);

        if (bulletType == BulletType.Snowy && z != null && !z.isDead()) {
            if (z.getSpeed() > 1) {
                z.setSpeed(1);
            }
            ColorAdjust blueEffect = new ColorAdjust();
            blueEffect.setHue(-0.5);
            zombie.setEffect(blueEffect);

            Timeline slowTimer = new Timeline(new KeyFrame(Duration.seconds(5), ev -> {
                if (!z.isDead()) {
                    zombie.setEffect(null);
                    z.setSpeed(z.getBaseSpeed());
                }
            }));
            slowTimer.setCycleCount(1);
            slowTimer.play();
            TimelineManager.getInstance().add(slowTimer);
        }

        if (bulletType == BulletType.Fume && GameState.getInstance().getScreenDoorZombiesHealth().containsKey(zombie)) {
            Integer doorHp = GameState.getInstance().getScreenDoorZombiesHealth().get(zombie);
            if (doorHp != null) {
                int newDoorHp = doorHp - getAttackPower();
                GameState.getInstance().getScreenDoorZombiesHealth().put(zombie, newDoorHp);
            }
        }

        Integer hp = GameState.getInstance().getZombiesHealth().get(zombie);
        if (hp == null) {
            return;
        }
        hp -= getAttackPower();
        if (hp <= 0) {
            if (z != null) {
                z.die();
            } else {
                GameRoot.getInstance().getGamePane().getChildren().remove(zombie);
                GameState.getInstance().getZombies().remove(zombie);
                GameState.getInstance().getZombiesHealth().remove(zombie);
            }
        } else {
            GameState.getInstance().getZombiesHealth().put(zombie, hp);
        }
    }

    public void startShooting() {
        if (shootTimeline != null) {
            return;
        }
        shootTimeline = new Timeline(new KeyFrame(Duration.seconds(Math.max(1, getAttackSpeed() * 0.45)), e -> Shoot()));
        shootTimeline.setCycleCount(Timeline.INDEFINITE);
        shootTimeline.play();
        TimelineManager.getInstance().add(shootTimeline);
        getAllTimelines().add(shootTimeline);
    }

    public void startShooting2() {
        if (shootTimeline2 != null) {
            return;
        }
        shootTimeline2 = new Timeline(new KeyFrame(Duration.seconds(Math.max(1, getAttackSpeed() * 0.45)), e -> Shoot()));
        shootTimeline2.setDelay(Duration.millis(220));
        shootTimeline2.setCycleCount(Timeline.INDEFINITE);
        shootTimeline2.play();
        TimelineManager.getInstance().add(shootTimeline2);
        getAllTimelines().add(shootTimeline2);
    }

    public Timeline getShootTimeline2() {
        return shootTimeline2;
    }

    public void setShootTimeline2(Timeline shootTimeline2) {
        this.shootTimeline2 = shootTimeline2;
    }

    public Timeline getShootTimeline() {
        return shootTimeline;
    }

    public void setShootTimeline(Timeline shootTimeline) {
        this.shootTimeline = shootTimeline;
    }

    public int getAttackPower() {
        return attackPower;
    }

    public void setAttackPower(int attackPower) {
        this.attackPower = attackPower;
    }

    public int getAttackSpeed() {
        return attackSpeed;
    }

    public void setAttackSpeed(int attackSpeed) {
        this.attackSpeed = attackSpeed;
    }

    public BulletType getBulletType() {
        return bulletType;
    }

    public void setBulletType(BulletType bulletType) {
        this.bulletType = bulletType;
    }
}
