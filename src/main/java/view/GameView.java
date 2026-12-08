package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import interface_adapter.end_day.EndDayController;
import interface_adapter.hud.HudViewModel;
import interface_adapter.persistence.PersistenceController;
import interface_adapter.persistence.PersistenceViewModel;
import interface_adapter.quit_game.QuitGameController;

/**
 * The main in-game screen. From top to bottom: the stats, a note from
 * the don, the campus map, what can be done at the building the player is in (talk, pick
 * something up, race, sit the midterm), what they are carrying, and the
 * game's own buttons (save, load, quit, end the day).
 */
public class GameView extends JPanel {

    public static final String VIEW_NAME = "game";

    /** The Talk buttons for whoever is at the player's building (Story 7). */
    private TalkPanel talkPanel;
    /** The "Sit the midterm" button, shown at the Exam Centre (Story 13). */
    private MidtermPanel midtermPanel;
    /** The "Race for a seat" button, shown at Robarts (Story 12). */
    private StudySpotPanel studySpotPanel;

    private final JPanel body = new JPanel(new BorderLayout(0, Theme.PADDING));
    /** What can be done where the player is standing. Empty when there is nothing. */
    private final JPanel herePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    private final JPanel belowMap = Theme.clearPanel();
    private final JPanel gameButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
    private final JLabel messageLabel = Theme.note(" ");
    private final JButton quitButton = Theme.dangerButton("Quit Game");
    private final JButton endDayButton = Theme.primaryButton("End Day");

    public GameView(HudViewModel hudViewModel) {
        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);
        add(new StatsPanel(hudViewModel), BorderLayout.NORTH);

        body.setOpaque(false);
        body.setBorder(Theme.padding(Theme.PADDING));
        herePanel.setOpaque(false);
        belowMap.setLayout(new BoxLayout(belowMap, BoxLayout.Y_AXIS));
        herePanel.setAlignmentX(LEFT_ALIGNMENT);
        belowMap.add(herePanel);
        body.add(belowMap, BorderLayout.SOUTH);
        add(body, BorderLayout.CENTER);

        // Both stay hidden until AppBuilder adds their use case.
        quitButton.setVisible(false);
        endDayButton.setVisible(false);
        gameButtons.setOpaque(false);
        gameButtons.add(quitButton);
        gameButtons.add(endDayButton);
        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setBackground(Theme.CARD);
        bottomBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(10, Theme.PADDING, 10, Theme.PADDING)));
        bottomBar.add(messageLabel, BorderLayout.WEST);
        bottomBar.add(gameButtons, BorderLayout.EAST);
        add(bottomBar, BorderLayout.SOUTH);
    }

    public void addSaveGame(final PersistenceController controller, final PersistenceViewModel feedback) {
        final JButton saveButton = Theme.button("Save Game");
        final JButton loadButton = Theme.button("Load Game");
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                controller.save();
            }
        });
        loadButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                controller.load();
            }
        });
        gameButtons.add(saveButton, 0);
        gameButtons.add(loadButton, 1);

        // While the game is being saved or loaded nothing else may be
        // pressed, and the bottom bar says what is going on.
        feedback.addPropertyChangeListener(new PropertyChangeListener() {
            @Override
            public void propertyChange(PropertyChangeEvent evt) {
                boolean free = !feedback.getState().busy();
                if (talkPanel != null) {
                    talkPanel.setButtonsEnabled(free);
                }
                if (midtermPanel != null) {
                    midtermPanel.setButtonsEnabled(free);
                }
                if (studySpotPanel != null) {
                    studySpotPanel.setButtonsEnabled(free);
                }
                saveButton.setEnabled(free);
                loadButton.setEnabled(free);
                quitButton.setEnabled(free);
                endDayButton.setEnabled(free);
                String message = feedback.getState().message();
                messageLabel.setText(message.isEmpty() ? " " : message);
            }
        });
    }

    /**
     * Puts the Talk buttons under the map (Story 7). They only show up
     * while the player is at a building with a character in it.
     */
    public void addTalkPanel(TalkPanel talkPanel) {
        this.talkPanel = talkPanel;
        herePanel.add(talkPanel, 0);
    }

    /**
     * Puts the "Sit the midterm" button under the map (Story 13). It only
     * shows up while the player is at the Exam Centre.
     */
    public void addMidtermPanel(MidtermPanel midtermPanel) {
        this.midtermPanel = midtermPanel;
        herePanel.add(midtermPanel, 0);
    }

    /**
     * Puts the "Race for a seat" button under the map (Story 12). It only
     * shows up while the player is at Robarts.
     */
    public void addStudySpotPanel(StudySpotPanel studySpotPanel) {
        this.studySpotPanel = studySpotPanel;
        herePanel.add(studySpotPanel, 0);
    }

    /** Puts the "Pick up" buttons under the map (Story 6). */
    public void addPickupPanel(PickupPanel pickupPanel) {
        herePanel.add(pickupPanel);
    }

    /** Puts what the player is carrying under the buttons for this building (Story 6). */
    public void addInventory(InventoryPanel inventoryPanel) {
        inventoryPanel.setAlignmentX(LEFT_ALIGNMENT);
        belowMap.add(Box.createVerticalStrut(10));
        belowMap.add(inventoryPanel);
    }

    public void addQuitGame(final QuitGameController controller) {
        quitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                int choice = JOptionPane.showConfirmDialog(GameView.this,
                        "Are you sure you want to quit? Unsaved progress will be lost.",
                        "Quit Game", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (choice == JOptionPane.YES_OPTION) {
                    controller.execute();
                }
            }
        });
        quitButton.setVisible(true);
    }

    public void addEndDay(final EndDayController controller) {
        endDayButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                controller.execute();
            }
        });
        endDayButton.setVisible(true);
    }

    /** Puts the don's note for today above the map (Story 16). */
    public void addDonNote(DonNotePanel donNotePanel) {
        body.add(donNotePanel, BorderLayout.NORTH);
    }

    /** Puts the campus map in the centre of the screen (Story 5). */
    public void addMap(MapView mapView) {
        body.add(mapView, BorderLayout.CENTER);
    }

    public String getViewName() {
        return VIEW_NAME;
    }
}
