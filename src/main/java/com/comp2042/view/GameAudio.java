package com.comp2042.view;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaException;
import javafx.scene.media.MediaPlayer;

/** Plays the coin effect and one background track using the same volume and mute settings. */
public final class GameAudio {
    private static final double MUSIC_VOLUME_SCALE = 0.24;
    private MediaPlayer music;
    private boolean soundEnabled = true;
    private AudioClip coin;
    private double volume = 0.5;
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
            applySoundSettings();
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
     * Turns all game sound on or off while keeping the selected volume.
     * @param enabled whether sound is enabled
     */
    public void setSoundEnabled(boolean enabled) {
        soundEnabled = enabled;
        applySoundSettings();
    }

    /** Updates both sound sources and keeps the music quieter than the pickup. */
    private void applySoundSettings() {
        boolean muted = !soundEnabled || volume == 0;
        if (music != null) {
            music.setVolume(volume * MUSIC_VOLUME_SCALE);
            music.setMute(muted);
        }
        if (coin != null) {
            coin.setVolume(volume);
            if (muted) {
                coin.stop();
            }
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
     * Sets the shared volume for the background track and coin sound.
     * @param volume a fraction from zero (silent) to one (full volume)
     */
    public void setVolume(double volume) {
        this.volume = Math.clamp(volume, 0.0, 1.0);
        applySoundSettings();
    }

    /** Loads the clip on first use and plays it once for a pickup. */
    public void playCoin() {
        if (!soundEnabled || volume == 0 || unavailable) {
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
                coin.setVolume(volume);
            }
            coin.play();
        } catch (MediaException | UnsatisfiedLinkError ex) {
            unavailable = true;
            System.err.println("Coin sound unavailable: " + ex.getMessage());
        }
    }
}
