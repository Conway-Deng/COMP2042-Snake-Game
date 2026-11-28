package com.comp2042.view;

import javafx.scene.media.AudioClip;
import javafx.scene.media.MediaException;

/** Plays the supplied coin sound at the volume chosen in the menu. */
public final class GameAudio {
    private AudioClip coin;
    private double volume;
    private boolean unavailable;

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
