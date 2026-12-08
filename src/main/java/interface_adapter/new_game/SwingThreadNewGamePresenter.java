package interface_adapter.new_game;

import javax.swing.SwingUtilities;

import use_case.new_game.NewGameOutputBoundary;
import use_case.new_game.NewGameOutputData;

/**
 * Makes sure the New Game presenter runs on Swing's own thread.
 *
 * Since Story 9 a new game is started on a background thread (fetching
 * the weather can be slow), but only Swing's thread may change what is on
 * screen. This class sits in front of the real presenter and hands each
 * call over to Swing's thread, so the real presenter and its tests don't
 * change.
 */
public class SwingThreadNewGamePresenter implements NewGameOutputBoundary {

    private final NewGameOutputBoundary presenter;

    public SwingThreadNewGamePresenter(NewGameOutputBoundary presenter) {
        this.presenter = presenter;
    }

    @Override
    public void prepareSuccessView(NewGameOutputData outputData) {
        if (SwingUtilities.isEventDispatchThread()) {
            presenter.prepareSuccessView(outputData);
        } else {
            SwingUtilities.invokeLater(() -> presenter.prepareSuccessView(outputData));
        }
    }
}
