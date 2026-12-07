package app;

import adapters.viewmodel.GameViewModel;
import adapters.viewmodel.ViewState;
import app.demo.CastDemoGame;
import entity.PendingCast;
import entity.board.BoardPosition;
import entity.board.Direction;
import frameworks.GameSnapshotReader;
import networking.protocol.MessageCodec;
import networking.protocol.MessageType;
import org.junit.jupiter.api.Test;
import usecase.resolvecast.ResolveCastResult;
import view.GameView;

import javax.swing.SwingUtilities;
import java.net.URI;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.junit.jupiter.api.Assertions.assertThrows;

class ClientAppBuilderTest {
    @Test
    void rejectsOffEventThreadConstruction() {
        assertThrows(IllegalStateException.class, () ->
                new ClientAppBuilder().buildLocalGame(null, null, new ViewState<>(GameViewModel.empty())));
    }

    @Test
    void networkResolutionDefersFinalSnapshotAndCastControlsUntilPlaybackFinishes() throws Exception {
        var finished = new CountDownLatch(1);
        var lockedDuringPlayback = new AtomicBoolean();
        SwingUtilities.invokeAndWait(() -> {
            var game = CastDemoGame.create();
            var player = game.getCurrentPlayer();
            var source = game.getBoard().getTile(2, 3);
            var reader = new GameSnapshotReader(game);
            var connection = new ClientAppBuilder().build(URI.create("ws://localhost:8080"), "MAIN", new GameView());
            var codec = new MessageCodec();
            connection.controller().connected();
            game.setPendingCast(new PendingCast(player, source.getCharacterCard(),
                    2, 3, source.getSpells().getFirst(), Direction.RIGHT));
            connection.client().onMessage(codec.encode(MessageType.MATCH_STATE, reader.snapshot(player, 5, true)));
            connection.controlsState().addPropertyChangeListener(event -> {
                if (connection.controlsState().getState().selectionEnabled()) finished.countDown();
            });
            var result = new ResolveCastResult(new BoardPosition(2, 3),
                    List.of(new ResolveCastResult.Step(new BoardPosition(3, 3), true)), List.of(), false);
            connection.client().onMessage(codec.encode(MessageType.RESOLVE_CAST, result));
            game.clearPendingCast();
            connection.client().onMessage(codec.encode(MessageType.MATCH_STATE, reader.snapshot(player, 6, true)));
            // This callback is queued after the messages and before the animation timer can fire.
            SwingUtilities.invokeLater(() -> lockedDuringPlayback.set(
                    !connection.controlsState().getState().selectionEnabled()));
        });
        assertTrue(finished.await(5, TimeUnit.SECONDS));
        assertTrue(lockedDuringPlayback.get());
    }
}
