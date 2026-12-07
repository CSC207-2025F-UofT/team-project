package framework_and_drivers.gui;

import interface_adapters.board.load_game.LoadGameController;
import interface_adapters.game_eval.EvaluatePositionController;
import interface_adapters.load.game_list.GamesListViewModel;
import interface_adapters.load.game_list.GamesListViewModelListener;

import javax.swing.*;
import java.awt.*;

/**
 * A panel that lets the user pick a game from a list of loaded game and allow it to be loaded
 */
public class GameSelector extends JPanel implements GamesListViewModelListener {
    private final GamesListViewModel viewModel;
    private LoadGameController controller;
    private EvaluatePositionController evaluateController;
    private final JComboBox<String> gameSelector;

    /**
     * Constructs a selector bound to the given view model with a game label, game selector combo box,
     * and a load button
     * @param viewModel view model providing the list of games and performing it
     */
    public GameSelector(GamesListViewModel viewModel) {
        this.viewModel = viewModel;
        this.controller = null;
        viewModel.addListener(this);

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(viewModel.getState().getBackground());

        setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

        JLabel gameInfo = new JLabel("Select Game");
        gameInfo.setForeground(viewModel.getState().getForeground());
        gameInfo.setFont(viewModel.getState().getFont());
        gameInfo.setAlignmentX(Component.LEFT_ALIGNMENT);


        gameSelector = new JComboBox<>();
        gameSelector.setPreferredSize(new Dimension(210, 32));
        gameSelector.setMaximumSize(new Dimension(210, 32));
        gameSelector.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton loadGameButton = new JButton("Load Game");
        loadGameButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loadGameButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        loadGameButton.addActionListener(e -> {
            controller.accept(gameSelector.getSelectedIndex());
            evaluateController.evaluate();
        });

        add(gameInfo);
        add(Box.createVerticalStrut(8));
        add(gameSelector);
        add(Box.createVerticalStrut(10));
        add(loadGameButton);
    }

    /**
     * Set the controller that can load a game based on user's request
     * @param controller the controller used when a game is selected to be loaded
     */
    public void setController(LoadGameController controller) {
        this.controller = controller;
    }

    /**
     * Refreshes the panel when there is a change in the game list view model
     */
    @Override
    public void gameListChanged(){
        gameSelector.setModel(new DefaultComboBoxModel<>(viewModel.getState().getGames()));
        setBackground(viewModel.getState().getBackground());
        setForeground(viewModel.getState().getForeground());
    }

    /**
     * Sets the controller that evaluates the position after the board changes.
     *
     * @param evaluateController the Evaluate Position controller
     */
    public void setEvaluateController(EvaluatePositionController evaluateController) {
        this.evaluateController = evaluateController;
    }
}
