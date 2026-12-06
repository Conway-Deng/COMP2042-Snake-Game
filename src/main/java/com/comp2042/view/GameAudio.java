package com.comp2042.view;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaException;
import javafx.scene.media.MediaPlayer;

/** Plays the coin effect and keeps one background track for the whole application. */
public final class GameAudio {
    private static final double MUSIC_VOLUME = 0.12;
    private MediaPlayer music;
    private boolean musicEnabled = true;
    private AudioClip coin;
    private double volume;
    private boolean unavailable;

    /** Loads the bundled track and starts its loop when the menu first opens. */
    public void startMusic() {
        if (music != null) {
            return;
        }
        var resource = GameAudio.class.getResource("/resources/views/res/curious_theme.wav");
        if (resource == null) {
            System.err.println("Background music file is missing.");
            return;
        }

        try {
            Media media = new Media(resource.toExternalForm());
            MediaPlayer player = new MediaPlayer(media);
            music = player;
            player.setVolume(MUSIC_VOLUME);
            player.setMute(!musicEnabled);
            player.setCycleCount(MediaPlayer.INDEFINITE);
            media.setOnError(() -> System.err.println("Background music unavailable: " + media.getError()));
            player.setOnError(() -> System.err.println("Background music unavailable: " + player.getError()));
            player.play();
        } catch (MediaException | UnsatisfiedLinkError ex) {
            disposeMusic();
            System.err.println("Background music unavailable: " + ex.getMessage());
        }
    }

    /**
     * Changes whether the loop is audible without restarting it.
     * @param enabled whether background music can be heard
     */
    public void setMusicEnabled(boolean enabled) {
        musicEnabled = enabled;
        if (music != null) {
            music.setMute(!enabled);
        }
    }

    /** Frees the player and its audio resources at application shutdown. */
    public void disposeMusic() {
        if (music != null) {
            music.dispose();
            music = null;
        }
    }

    /**
     * Sets the volume for subsequent coin pickups.
     * @param volume a fraction from zero (muted) to one (full volume)
     */
    public void setVolume(double volume) {
        this.volume = Math.clamp(volume, 0.0, 1.0);
    }

    /** Loads the clip on first use and plays it once for a pickup. */
    public void playCoin() {
        if (volume == 0 || unavailable) {
            return;
        }
        try {
            if (coin == null) {
                var resource = GameAudio.class.getResource("/resources/views/res/coinSound.wav");
                if (resource == null) {
                    unavailable = true;
                    return;
                }
                coin = new AudioClip(resource.toExternalForm());
            }
            coin.play(volume);
        } catch (MediaException | UnsatisfiedLinkError ex) {
            unavailable = true;
            System.err.println("Coin sound unavailable: " + ex.getMessage());
        }
    }
}
