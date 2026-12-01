package view;

import adapters.controller.CastResponseController;
import adapters.controller.ResolveCastController;
import adapters.presenter.MatchPresenter;
import adapters.viewmodel.GameViewModel;
import adapters.viewmodel.ViewState;
import app.demo.CastDemoGame;
import entity.PendingCast;
import entity.board.BoardPosition;
import entity.board.Direction;
import frameworks.GameSnapshotReader;
import org.junit.jupiter.api.Test;
import usecase.castresponse.CastResponseInput;
import usecase.resolvecast.ResolveCastInput;
import usecase.resolvecast.ResolveCastResult;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class CastReactionViewTest {
    @Test void onlyResponderCanPlayMirrorOrPassAndPlaybackKeepsControlsLocked() throws Exception {
        var finished = new CountDownLatch(1);
        SwingUtilities.invokeAndWait(() -> {
            var game = CastDemoGame.createResponseDemo();
            var caster = game.getCurrentPlayer();
            var opponent = game.getPlayers().getLast();
            var source = game.getBoard().getTile(2, 3);
            game.setPendingCast(new PendingCast(caster, source.getCharacterCard(),
                    2, 3, source.getSpells().getFirst(), Direction.UP));
            var reader = new GameSnapshotReader(game);
            var state = new ViewState<>(GameViewModel.empty());
            var presenter = new MatchPresenter(state);
            var view = new GameView();
            var mirrors = new ArrayList<CastResponseInput>();
            var passes = new ArrayList<ResolveCastInput>();
            view.bindCastReaction(new CastResponseController(mirrors::add), new ResolveCastController(passes::add));
            JButton pass = (JButton) find(view, "cast-pass");
            view.renderCastReaction(presenter.castReaction(reader.snapshot(caster, 2, true)));
            assertFalse(pass.isEnabled());

            var snapshot = reader.snapshot(opponent, 2, true);
            var reaction = presenter.castReaction(snapshot);
            assertTrue(reaction.status().contains("Fireball"));
            assertEquals(Direction.UP, reaction.arrows().getFirst().direction());
            presenter.present(snapshot);
            view.render(state.getState());
            view.renderCastReaction(reaction);
            int handIndex = reaction.mirrorHandIndices().iterator().next();
            ((JButton) find(view, "hand-card-" + handIndex)).doClick(0);
            var place = (JButton) find(view, "place-mirror");
            ((JButton) find(view, "tile-D4")).doClick(0);
            assertFalse(place.isEnabled(), "The occupied tile cannot host a Mirror");
            ((JButton) find(view, "tile-C3")).doClick(0);
            ((JComboBox<?>) find(view, "mirror-facing")).setSelectedItem(Direction.RIGHT);
            place.doClick(0);
            assertEquals(List.of(new CastResponseInput(handIndex, 2, 2, Direction.RIGHT, 2)), mirrors);
            assertFalse(pass.isEnabled());

            view.renderCastReaction(reaction);
            pass.doClick(0);
            assertEquals(List.of(new ResolveCastInput(2)), passes);
            view.animateCastResolution(new ResolveCastResult(new BoardPosition(2, 3),
                    List.of(new ResolveCastResult.Step(new BoardPosition(2, 2), true)), List.of(), false),
                    finished::countDown);
            assertEquals(1, finished.getCount());
            assertFalse(pass.isEnabled());
        });
        assertTrue(finished.await(5, TimeUnit.SECONDS));
    }

    private Component find(Component component, String name) {
        if (name.equals(component.getName())) return component;
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                var match = find(child, name);
                if (match != null) return match;
            }
        }
        return null;
    }
}
