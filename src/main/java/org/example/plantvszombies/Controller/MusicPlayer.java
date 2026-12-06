package org.example.plantvszombies.Controller;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.net.URL;

/**
 * Singleton background music controller with distinct Menu, Day, and Night themes.
 */
public class MusicPlayer {
    public enum Track {
        MENU("/music/MainMenu.mp3"),
        DAY("/music/Grasswalk.mp3"),
        NIGHT("/music/Moongrains.mp3");

        private final String resourcePath;

        Track(String resourcePath) {
            this.resourcePath = resourcePath;
        }

        public String getResourcePath() {
            return resourcePath;
        }
    }

    private static MusicPlayer instance;
    private MediaPlayer mediaPlayer;
    private Track currentTrack = Track.MENU;
    public static boolean isOn = true;
    private double volume = 0.42;

    private MusicPlayer() {
        loadTrack(Track.MENU);
    }

    public static MusicPlayer getInstance() {
        if (instance == null) {
            instance = new MusicPlayer();
        }
        return instance;
    }

    private void loadTrack(Track track) {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
            mediaPlayer = null;
        }
        currentTrack = track;
        try {
            URL musicUrl = getClass().getResource(track.getResourcePath());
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

    public void playTrack(Track track) {
        if (track != currentTrack || mediaPlayer == null) {
            loadTrack(track);
        }
        if (isOn && mediaPlayer != null && mediaPlayer.getStatus() != MediaPlayer.Status.PLAYING) {
            mediaPlayer.setVolume(volume);
            mediaPlayer.play();
        }
    }

    public void playMenu() {
        playTrack(Track.MENU);
    }

    public void playDay() {
        playTrack(Track.DAY);
    }

    public void playNight() {
        playTrack(Track.NIGHT);
    }

    public void play() {
        isOn = true;
        if (mediaPlayer == null) {
            loadTrack(currentTrack);
        }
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
