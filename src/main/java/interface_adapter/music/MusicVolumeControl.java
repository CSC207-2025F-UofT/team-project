package interface_adapter.music;

import audio.WavPlayer;

/** Bridges the compact view's volume control to the current Java Sound clip. */
public final class MusicVolumeControl {
    private final WavPlayer player;

    public MusicVolumeControl(WavPlayer player) {
        this.player = player;
    }

    public boolean setVolume(int percent) {
        return player.setVolume(percent);
    }

    public void close() {
        player.close();
    }
}
