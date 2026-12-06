package org.example.plantvszombies.Model;

import javafx.scene.image.Image;
import org.example.plantvszombies.Controller.SoundManager;
import org.example.plantvszombies.Model.Game.GameState;

public class SpecialZombie extends Zombie {
    private SpecialAbility ability;
    private Image angry;
    private Image angryEat;
    private boolean enraged = false;

    public SpecialZombie(int health, int speed, int damage, SpecialAbility ability) {
        super(health, speed, damage);
        this.ability = ability;
    }

    public Image getAngry() {
        return angry;
    }

    public void setAngry(Image angry) {
        this.angry = angry;
    }

    public Image getAngryEat() {
        return angryEat;
    }

    public void setAngryEat(Image angryEat) {
        this.angryEat = angryEat;
    }

    public void UseAbility() {
        if (enraged || isDead()) {
            return;
        }
        Integer hp = GameState.getInstance().getZombiesHealth().get(getImageView());
        if (hp != null && hp <= 100 && angry != null) {
            enraged = true;
            SoundManager.playNewspaperAngry();
            setImage(angry);
            if (angryEat != null) {
                setEatImage(angryEat);
            }
            setBaseSpeed(4);
            setSpeed(4);
            if (isEating()) {
                setGifImageEat();
            } else {
                setGifImage();
            }
        }
    }

    public SpecialAbility getAbility() {
        return ability;
    }

    public void setAbility(SpecialAbility ability) {
        this.ability = ability;
    }
}
