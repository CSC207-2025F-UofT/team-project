package framework_and_drivers.gui;

import interface_adapters.game_eval.GameEvalViewModel;
import interface_adapters.game_eval.GameEvalViewModelListener;

import javax.swing.*;
import java.awt.*;

public class AnalysisBar extends JSplitPane implements GameEvalViewModelListener {
    private GameEvalViewModel viewModel;
    /**
     * Represents which player has the advantage during the current game state
     */


    public AnalysisBar(GameEvalViewModel viewModel) {
        super(JSplitPane.VERTICAL_SPLIT);
        this.viewModel = viewModel;
        viewModel.addListener(this);

        setPreferredSize(new Dimension(viewModel.getState().getWidth(), viewModel.getState().getHeight()));

        JPanel blackPanel = new JPanel();
        blackPanel.setBackground(Color.BLACK);

        JPanel whitePanel = new JPanel();
        whitePanel.setBackground(Color.WHITE);

        setTopComponent(blackPanel);
        setBottomComponent(whitePanel);
        setDividerSize(0);
        setEnabled(false);
        setDividerLocation((int)(0.5*viewModel.getState().getHeight()));
    }

    /**
     * Sets the split between black and white represented as a double between 0 and 1.
     * @param percent Percentage of black in the bar.
     */
    public void setPercent(double percent) {
        double split = Math.max(0, Math.min(1, percent));
        setDividerLocation(split);
    }

    @Override
    public void evalChanged() {
        double eval = viewModel.getState().getEval();
        double percent = (10 - eval)/20;
        setPercent(percent);
    }
}