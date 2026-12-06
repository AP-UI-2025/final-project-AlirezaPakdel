package org.example.plantvszombies.Controller;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.net.URL;

/**
 * Singleton background music controller.
 */
public class MusicPlayer {
    private static MusicPlayer instance;
    private MediaPlayer mediaPlayer;
    public static boolean isOn = false;
    private double volume = 0.45;

    private MusicPlayer() {
        try {
            URL musicUrl = getClass().getResource("/music/Moongrains.mp3");
            if (musicUrl != null) {
                Media media = new Media(musicUrl.toExternalForm());
                mediaPlayer = new MediaPlayer(media);
                mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
                mediaPlayer.setVolume(volume);
            }
        } catch (Exception ignored) {
            mediaPlayer = null;
        }
    }

    public static MusicPlayer getInstance() {
        if (instance == null) {
            instance = new MusicPlayer();
        }
        return instance;
    }

    public void play() {
        isOn = true;
        if (mediaPlayer != null && mediaPlayer.getStatus() != MediaPlayer.Status.PLAYING) {
            mediaPlayer.setVolume(volume);
            mediaPlayer.play();
        }
    }

    public void stop() {
        isOn = false;
        if (mediaPlayer != null) {
            mediaPlayer.pause();
        }
    }

    public void setVolume(double volume) {
        this.volume = Math.max(0.0, Math.min(1.0, volume));
        if (mediaPlayer != null) {
            mediaPlayer.setVolume(this.volume);
        }
    }

    public double getVolume() {
        return volume;
    }

    public boolean isPlaying() {
        return isOn;
    }

    public MediaPlayer getMediaPlayer() {
        return mediaPlayer;
    }
}
