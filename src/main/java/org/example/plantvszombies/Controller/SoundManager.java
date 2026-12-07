package org.example.plantvszombies.Controller;

import javafx.scene.media.AudioClip;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Lightweight sound-effect player backed by cached JavaFX AudioClip instances.
 */
public final class SoundManager {
    private static final SoundManager INSTANCE = new SoundManager();
    private static final Random RANDOM = new Random();

    private final Map<String, AudioClip> clips = new HashMap<>();
    private final Map<String, Long> lastPlayedMs = new HashMap<>();
    private boolean sfxEnabled = true;
    private double volume = 0.65;

    private SoundManager() {
    }

    public static SoundManager getInstance() {
        return INSTANCE;
    }

    public boolean isSfxEnabled() {
        return sfxEnabled;
    }

    public void setSfxEnabled(boolean sfxEnabled) {
        this.sfxEnabled = sfxEnabled;
    }

    public double getVolume() {
        return volume;
    }

    public void setVolume(double volume) {
        this.volume = Math.max(0.0, Math.min(1.0, volume));
    }

    public void play(String soundName) {
        play(soundName, 0);
    }

    public void play(String soundName, long minIntervalMs) {
        if (!sfxEnabled) {
            return;
        }
        long now = System.currentTimeMillis();
        if (minIntervalMs > 0) {
            Long prev = lastPlayedMs.get(soundName);
            if (prev != null && now - prev < minIntervalMs) {
                return;
            }
        }
        lastPlayedMs.put(soundName, now);

        try {
            AudioClip clip = clips.computeIfAbsent(soundName, this::loadClip);
            if (clip != null) {
                clip.setVolume(volume);
                clip.play();
            }
        } catch (Exception ignored) {
            // Audio device may be unavailable in headless environments
        }
    }

    private AudioClip loadClip(String soundName) {
        URL url = getClass().getResource("/sounds/" + soundName + ".wav");
        if (url == null) {
            return null;
        }
        return new AudioClip(url.toExternalForm());
    }

    public static void playShoot() {
        INSTANCE.play("shoot", 90);
    }

    public static void playSplat() {
        INSTANCE.play("splat", 70);
    }

    public static void playConeHit() {
        INSTANCE.play("conehit", 70);
    }

    public static void playShieldHit() {
        INSTANCE.play("shieldhit", 70);
    }

    public static void playSun() {
        INSTANCE.play("sun", 50);
    }

    public static void playPlant() {
        INSTANCE.play("plant", 60);
    }

    public static void playChomp() {
        INSTANCE.play("chomp", 450);
    }

    public static void playGroan() {
        long now = System.currentTimeMillis();
        Long prev = INSTANCE.lastPlayedMs.get("groan_any");
        if (prev != null && now - prev < 3800) {
            return;
        }
        INSTANCE.lastPlayedMs.put("groan_any", now);
        String track = "groan" + (1 + RANDOM.nextInt(4));
        INSTANCE.play(track, 0);
    }

    public static void playAwooga() {
        INSTANCE.play("awooga", 1000);
    }

    public static void playFinalWave() {
        INSTANCE.play("finalwave", 1000);
    }

    public static void playHugeWave() {
        INSTANCE.play("hugewave", 1000);
    }

    public static void playZombieFall() {
        INSTANCE.play("zombiefall", 180);
    }

    public static void playLimbsPop() {
        INSTANCE.play("limbs_pop", 80);
    }

    public static void playNewspaperAngry() {
        INSTANCE.play("newspaper_angry", 300);
    }

    public static void playExplosion() {
        INSTANCE.play("explosion", 120);
    }

    public static void playCherryBomb() {
        INSTANCE.play("cherrybomb", 120);
    }

    public static void playShovel() {
        INSTANCE.play("shovel", 60);
    }

    public static void playDoom() {
        INSTANCE.play("doom", 200);
    }

    public static void playFreeze() {
        INSTANCE.play("freeze", 150);
    }

    public static void playLawnMower() {
        INSTANCE.play("lawnmower", 400);
    }

    public static void playWin() {
        INSTANCE.play("win", 500);
    }

    public static void playLose() {
        INSTANCE.play("lose", 500);
    }

    public static void playClick() {
        INSTANCE.play("click", 40);
    }
}
