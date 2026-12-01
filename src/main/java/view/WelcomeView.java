package view;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import interface_adapter.check_stats.CheckStatsController;
import interface_adapter.welcomeMenu.WelcomeController;
import interface_adapter.welcomeMenu.WelcomeState;
import interface_adapter.welcomeMenu.WelcomeViewModel;
import interface_adapter.welcomeMenu.WelcomeViewModelListener;

import java.awt.*;


/**
 * The view shown after a player enters their username.
 */
public class WelcomeView extends JPanel implements WelcomeViewModelListener {

    private final WelcomeViewModel welcomeViewModel;
    private WelcomeController welcomeController;
    private CheckStatsController checkStatsController;

    private final JLabel greetingLabel = new JLabel();
    private final JLabel errorLabel = new JLabel();
    private final JButton playButton = new JButton("Play");
    private final JButton statsButton = new JButton("Check Stats");

    public WelcomeView(WelcomeViewModel welcomeViewModel) {
        this.welcomeViewModel = welcomeViewModel;
        this.welcomeViewModel.addListener(this);

        final JPanel titlePanel = new JPanel();
        titlePanel.add(new JLabel("Welcome to CityGuesser"));

        final JPanel greetingPanel = new JPanel();
        greetingPanel.add(greetingLabel);

        errorLabel.setForeground(java.awt.Color.RED);
        final JPanel errorPanel = new JPanel();
        errorPanel.add(errorLabel);

        final JPanel buttonPanel = new JPanel();
        buttonPanel.add(playButton);
        buttonPanel.add(statsButton);

        playButton.addActionListener(e -> welcomeController.startGame());

        statsButton.addActionListener(e ->
                checkStatsController.execute(welcomeViewModel.getState().getUsername()));

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        add(titlePanel);
        add(greetingPanel);
        add(errorPanel);
        add(buttonPanel);

        updateView();
    }

    @Override
    public void stateChanged() {
        updateView();
    }

    private void updateView() {
        final WelcomeState state = welcomeViewModel.getState();
        greetingLabel.setText("Hello, " + state.getUsername() + "!");
    }

    public String getViewName() {
        return WelcomeViewModel.VIEW_NAME;
    }

    public void setWelcomeController(WelcomeController welcomeController) {
        this.welcomeController = welcomeController;
    }

    public void setCheckStatsController(CheckStatsController checkStatsController) {
        this.checkStatsController = checkStatsController;
    }

}
