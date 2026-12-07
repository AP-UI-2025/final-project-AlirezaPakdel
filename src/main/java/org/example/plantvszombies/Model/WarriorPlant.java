package org.example.plantvszombies.Model;

import javafx.animation.KeyFrame;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;
import org.example.plantvszombies.Controller.SoundManager;
import org.example.plantvszombies.Model.Game.GameRoot;
import org.example.plantvszombies.Model.Game.GameState;
import org.example.plantvszombies.Model.Game.TimelineManager;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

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

    private void playShootRecoil() {
        ImageView view = getImageView();
        if (view == null) {
            return;
        }
        ScaleTransition stretch = new ScaleTransition(Duration.millis(95), view);
        stretch.setFromX(1.0);
        stretch.setFromY(1.0);
        stretch.setToX(1.16);
        stretch.setToY(0.90);
        stretch.setCycleCount(2);
        stretch.setAutoReverse(true);
        stretch.play();

        TranslateTransition kick = new TranslateTransition(Duration.millis(95), view);
        kick.setFromX(0);
        kick.setToX(5);
        kick.setCycleCount(2);
        kick.setAutoReverse(true);
        kick.play();
    }

    public void Shoot() {
        playShootRecoil();

        if (bulletType == BulletType.Fume) {
            shootFumeSpray();
            return;
        }

        String imgPath;
        String splatPath;
        double fitW = 24, fitH = 24, offsetX = 42, offsetY = 12;
        switch (bulletType) {
            case Snowy -> {
                imgPath = "/images/snowyPea.gif";
                splatPath = "/images/snowyPeaExplode.gif";
                fitW = 46;
                fitH = 28;
                offsetX = 20;
                offsetY = 10;
            }
            case Smoke -> {
                imgPath = "/images/puff.gif";
                splatPath = "/images/puffExplode.gif";
                fitW = 36;
                fitH = 24;
                offsetX = 22;
                offsetY = 20;
            }
            default -> {
                imgPath = "/images/pea.png";
                splatPath = "/images/peaExplode.gif";
            }
        }

        Image peaImg = new Image(getClass().getResource(imgPath).toExternalForm());
        ImageView pea = new ImageView(peaImg);
        pea.setFitWidth(fitW);
        pea.setFitHeight(fitH);
        pea.setPreserveRatio(true);
        pea.setMouseTransparent(true);
        pea.setLayoutX(getCol() + offsetX);
        pea.setLayoutY(getRow() + offsetY);
        GameRoot.getInstance().getGamePane().getChildren().add(pea);
        SoundManager.playShoot();

        final Timeline[] holder = new Timeline[1];
        final boolean[] hit = {false};
        final String finalSplatPath = splatPath;
        Timeline movePea = new Timeline(new KeyFrame(Duration.millis(20), e -> {
            if (hit[0]) {
                return;
            }
            pea.setLayoutX(pea.getLayoutX() + 6.5);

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
                    double hitX = pea.getLayoutX() + Math.max(0, pea.getBoundsInParent().getWidth() - 22);
                    double hitY = pea.getLayoutY();
                    GameRoot.getInstance().getGamePane().getChildren().remove(pea);
                    TimelineManager.getInstance().remove(holder[0]);
                    spawnImpactEffect(finalSplatPath, hitX, hitY);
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

    private void shootFumeSpray() {
        Image sprayImg = new Image(getClass().getResource("/images/fumeSpray.gif").toExternalForm());
        ImageView spray = new ImageView(sprayImg);
        spray.setFitWidth(250);
        spray.setFitHeight(96);
        spray.setPreserveRatio(true);
        spray.setMouseTransparent(true);
        double nozzleX = getCol() + 44;
        spray.setLayoutX(nozzleX);
        spray.setLayoutY(getRow() - 10);
        GameRoot.getInstance().getGamePane().getChildren().add(spray);
        SoundManager.playShoot();

        Set<ImageView> alreadyHit = new HashSet<>();
        final int[] ticks = {0};
        final Timeline[] holder = new Timeline[1];
        Timeline fumeAnim = new Timeline(new KeyFrame(Duration.millis(42), e -> {
            ticks[0]++;
            double progress = Math.min(1.0, ticks[0] / 9.0);
            double reachX = nozzleX + 255.0 * progress;

            double plantCenterY = getRow() + 35;
            for (ImageView zombie : new ArrayList<>(GameState.getInstance().getZombies())) {
                if (alreadyHit.contains(zombie)) {
                    continue;
                }
                double zombieCenterY = zombie.getLayoutY() + zombie.getBoundsInParent().getHeight() / 2.0;
                double zLeft = zombie.getLayoutX();
                if (Math.abs(zombieCenterY - plantCenterY) <= 55
                        && zLeft >= nozzleX - 15 && zLeft <= reachX) {
                    alreadyHit.add(zombie);
                    applyHitToZombie(zombie);
                }
            }

            if (ticks[0] >= 15) {
                GameRoot.getInstance().getGamePane().getChildren().remove(spray);
                TimelineManager.getInstance().remove(holder[0]);
            }
        }));
        holder[0] = fumeAnim;
        fumeAnim.setCycleCount(Timeline.INDEFINITE);
        fumeAnim.play();
        TimelineManager.getInstance().add(fumeAnim);
    }

    private void spawnImpactEffect(String splatPath, double x, double y) {
        Image splatImg = new Image(getClass().getResource(splatPath).toExternalForm());
        ImageView splat = new ImageView(splatImg);
        splat.setFitWidth(48);
        splat.setFitHeight(48);
        splat.setPreserveRatio(true);
        splat.setMouseTransparent(true);
        splat.setLayoutX(x - 14);
        splat.setLayoutY(y - 12);
        GameRoot.getInstance().getGamePane().getChildren().add(splat);

        Timeline removeSplat = new Timeline(new KeyFrame(Duration.millis(360), e -> {
            GameRoot.getInstance().getGamePane().getChildren().remove(splat);
        }));
        removeSplat.setCycleCount(1);
        removeSplat.play();
        TimelineManager.getInstance().add(removeSplat);
    }

    private void applyHitToZombie(ImageView zombie) {
        Zombie z = GameState.getInstance().getZombiesClass().get(zombie);
        Integer hp = GameState.getInstance().getZombiesHealth().get(zombie);

        if (z instanceof org.example.plantvszombies.Model.Zombies.ConeHeadZombie && hp != null && hp > 50) {
            SoundManager.playConeHit();
        } else if (bulletType != BulletType.Fume
                && GameState.getInstance().getScreenDoorZombiesHealth().containsKey(zombie)
                && GameState.getInstance().getScreenDoorZombiesHealth().get(zombie) > 0) {
            SoundManager.playShieldHit();
        } else {
            SoundManager.playSplat();
        }

        if (bulletType == BulletType.Snowy && z != null && !z.isDead()) {
            if (z.getSpeed() > 1) {
                z.setSpeed(1);
            }
            zombie.setEffect(Zombie.createFrostEffect(false));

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
                GameState.getInstance().getScreenDoorZombiesHealth().put(zombie, doorHp - getAttackPower());
            }
        }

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
            if (z != null) {
                z.onDamage(hp);
            }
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
