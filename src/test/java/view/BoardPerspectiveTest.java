package view;

import adapters.data.BoardPerspective;
import adapters.presenter.MatchPresenter;
import adapters.viewmodel.GameViewModel;
import adapters.viewmodel.ViewState;
import app.demo.CastDemoGame;
import frameworks.GameSnapshotReader;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import javax.swing.SwingUtilities;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BoardPerspectiveTest {
    @ParameterizedTest @EnumSource(BoardPerspective.class)
    void projectileAndShockwaveArePaintedOnTheSameSquaresAsTheCards(BoardPerspective perspective) throws Exception {
        var game = CastDemoGame.create();
        boolean second = perspective == BoardPerspective.SECOND_PLAYER;
        var viewer = second ? game.getPlayers().getLast() : game.getPlayers().getFirst();
        var state = new ViewState<>(GameViewModel.empty());
        new MatchPresenter(state).present(new GameSnapshotReader(game).snapshot(viewer, 1, true));

        SwingUtilities.invokeAndWait(() -> {
            var board = new BoardPanel((position, spell) -> { });
            board.setArtwork(null);
            board.setSize(600, 600);
            board.showBoard(state.getState().withRemainingTurnSeconds(99), new GameArtwork());
            board.doLayout();
            board.tileComponent(0, 0).getParent().doLayout();

            // C4 is the demo caster. B3 is a splash tile. Sample the overlay alone.
            var effects = board.effects();
            effects.animateTrajectory(new Point(2, 3), new Point(3, 3), 60_000);
            effects.flashTiles(List.of(new Point(1, 2)), 60_000);
            var overlay = new BufferedImage(600, 600, BufferedImage.TYPE_INT_ARGB);
            var graphics = overlay.createGraphics();
            try {
                effects.paint(graphics);
            } finally {
                graphics.dispose();
                effects.removeNotify();
            }

            var source = second ? new Point(350, 250) : new Point(250, 350);
            var splash = second ? new Point(450, 350) : new Point(150, 250);
            assertTrue(board.tileComponent(2, 3).getBounds().contains(source));
            assertTrue(board.tileComponent(1, 2).getBounds().contains(splash));
            assertNotEquals(0, overlay.getRGB(source.x, source.y));
            assertNotEquals(0, overlay.getRGB(splash.x, splash.y));
            assertEquals(0, overlay.getRGB(600 - splash.x, 600 - splash.y));
        });
    }
}
