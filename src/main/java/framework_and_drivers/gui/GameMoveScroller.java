package framework_and_drivers.gui;

import interface_adapters.board.navigate_game.NavigateController;
import interface_adapters.game_eval.EvaluatePositionController;

import javax.swing.*;
import java.awt.*;

public class GameMoveScroller extends JPanel {
    private NavigateController controller;
    private EvaluatePositionController evaluateController;

    /**
     * Creates the previous and next buttons and registers their action listeners.
     * The controller must be set before either button is used.
     */
    public GameMoveScroller(){
        super(new GridLayout(1, 2, 10, 0));
        controller = null;

        setBackground(new Color(45, 52, 54));
        setAlignmentX(Component.LEFT_ALIGNMENT);
        setMaximumSize(new Dimension(210, 35));

        JButton previousMoveButton = new JButton("<");
        JButton nextMoveButton = new JButton(">");
        previousMoveButton.setPreferredSize(new Dimension(90, 35));
        nextMoveButton.setPreferredSize(new Dimension(90, 35));

        previousMoveButton.addActionListener(e -> {
            controller.prevMove();
            evaluateController.evaluate();
        });

        nextMoveButton.addActionListener(e -> {
            controller.nextMove();
            evaluateController.evaluate();
        });

        add(previousMoveButton);
        add(nextMoveButton);
    }

    public void setController(NavigateController controller){
        this.controller = controller;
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
