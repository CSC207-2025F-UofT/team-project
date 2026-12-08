package view;

import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

import interface_adapter.intro.ViewIntroController;
import interface_adapter.login.LoginViewModel;
import interface_adapter.logout.LogoutController;
import interface_adapter.new_game.NewGameController;
import interface_adapter.persistence.PersistenceController;
import interface_adapter.persistence.PersistenceViewModel;

/**
 * The main menu, shown after logging in: start a new game, load a saved
 * one, look at past runs, read how to play, or log out.
 */
public class TitleView extends JPanel {

    public static final String VIEW_NAME = "title";

    /** Every menu button is this size, so they line up in one column. */
    private static final Dimension BUTTON_SIZE = new Dimension(260, 44);

    private LogoutController logoutController;
    private ViewIntroController viewIntroController;

    private final JButton newGameButton = Theme.primaryButton("New Game");
    private final JButton loadGameButton = Theme.button("Load Game");
    private final JButton pastRunsButton = Theme.button("Past Runs");
    private final JButton howToPlayButton = Theme.button("How to play");
    private final JButton logoutButton = Theme.button("Log out");
    /** "Good to see you, alice." once somebody has logged in (Story 16). */
    private final JLabel greetingLabel = Theme.label(" ");
    private final JLabel message = Theme.note(" ");

    public TitleView(final NewGameController newGameController) {
        // A GridBagLayout with one thing in it keeps that thing in the middle.
        setLayout(new GridBagLayout());
        setBackground(Theme.BACKGROUND);

        JLabel titleLabel = Theme.title("UofTears");
        JLabel subtitleLabel = Theme.note("Survive the Semester");
        subtitleLabel.setFont(Theme.TEXT_FONT.deriveFont(18f));

        JPanel column = Theme.clearPanel();
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        addCentred(column, titleLabel, 4);
        addCentred(column, subtitleLabel, 14);
        addCentred(column, greetingLabel, 18);
        addCentred(column, sized(newGameButton), 10);
        addCentred(column, sized(loadGameButton), 10);
        addCentred(column, sized(pastRunsButton), 10);
        addCentred(column, sized(howToPlayButton), 10);
        addCentred(column, sized(logoutButton), 20);
        addCentred(column, message, 0);
        add(column);

        newGameButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                // With the intro in the game, the don explains the week
                // first and the intro's last page starts it.
                if (viewIntroController != null) {
                    viewIntroController.showBeforeNewGame();
                    return;
                }
                // Fetching the weather can take a few seconds, so the game
                // starts in the background and the button is off until it has.
                newGameButton.setEnabled(false);
                message.setText("Checking today's Toronto weather...");
                newGameController.executeInBackground(new Runnable() {
                    @Override
                    public void run() {
                        newGameButton.setEnabled(true);
                        message.setText(" ");
                    }
                });
            }
        });

        // These are switched on once AppBuilder adds their use case.
        loadGameButton.setEnabled(false);
        pastRunsButton.setEnabled(false);
        howToPlayButton.setVisible(false);
        howToPlayButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                viewIntroController.showHowToPlay();
            }
        });

        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                if (logoutController != null) {
                    logoutController.execute();
                }
            }
        });
    }

    /** Adds one thing to the column, centred, with some space under it. */
    private void addCentred(JPanel column, JComponent part, int spaceBelow) {
        part.setAlignmentX(CENTER_ALIGNMENT);
        column.add(part);
        column.add(Box.createVerticalStrut(spaceBelow));
    }

    private JButton sized(JButton button) {
        button.setPreferredSize(BUTTON_SIZE);
        button.setMaximumSize(BUTTON_SIZE);
        return button;
    }

    public void addLoadGame(final PersistenceController controller, final PersistenceViewModel feedback) {
        loadGameButton.setEnabled(true);
        loadGameButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                controller.load();
            }
        });

        // While saves are being found or loaded, nothing else may be started.
        feedback.addPropertyChangeListener(new PropertyChangeListener() {
            @Override
            public void propertyChange(PropertyChangeEvent evt) {
                boolean free = !feedback.getState().busy();
                newGameButton.setEnabled(free);
                loadGameButton.setEnabled(free);
                pastRunsButton.setEnabled(free);
                String text = feedback.getState().message();
                message.setText(text.isEmpty() ? " " : text);
            }
        });
    }

    public void addPastRunsAction(final Runnable action) {
        pastRunsButton.setEnabled(true);
        pastRunsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                action.run();
            }
        });
    }

    /** Greets whoever logs in by their username (Story 16). */
    public void greetWhoeverLogsIn(final LoginViewModel loginViewModel) {
        loginViewModel.addPropertyChangeListener(new PropertyChangeListener() {
            @Override
            public void propertyChange(PropertyChangeEvent evt) {
                String username = loginViewModel.getState().getUsername();
                if (username.isEmpty()) {
                    greetingLabel.setText(" ");
                } else {
                    greetingLabel.setText("Good to see you, " + username + ".");
                }
            }
        });
    }

    /**
     * Adds the intro (Story 15): New Game now opens it first, and
     * "How to play" opens it just to read.
     */
    public void setViewIntroController(ViewIntroController viewIntroController) {
        this.viewIntroController = viewIntroController;
        howToPlayButton.setVisible(true);
    }

    public void setLogoutController(LogoutController logoutController) {
        this.logoutController = logoutController;
    }

    public String getViewName() {
        return VIEW_NAME;
    }
}
