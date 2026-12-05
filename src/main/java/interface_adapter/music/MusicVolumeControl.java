package interface_adapter.music;

import audio.WavPlayer;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/** Sends volume changes to the same worker that owns the audio clip. */
public final class MusicVolumeControl {
    private final WavPlayer player;
    private final Executor worker;
    private final Executor ui;

    public MusicVolumeControl(WavPlayer player) {
        this(player, Runnable::run, Runnable::run);
    }

    public MusicVolumeControl(WavPlayer player, Executor worker, Executor ui) {
        this.player = player;
        this.worker = worker;
        this.ui = ui;
    }

    public boolean setVolume(int percent) {
        return player.setVolume(percent);
    }

    public void requestVolume(int percent, Consumer<Boolean> feedback) {
        worker.execute(() -> {
            boolean available = setVolume(percent);
            ui.execute(() -> feedback.accept(available));
        });
    }
}
