package view;

import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JPanel;

import interface_adapter.study_spot.StudySpotController;
import interface_adapter.study_spot.StudySpotEntryViewModel;

/**
 * The "Race for a seat" button. It only shows up while the player is at
 * Robarts.
 *
 * It is its own little panel because two screens need it: the game
 * screen (with the map) and the location screen. Each screen gets its
 * own StudySpotPanel, and both listen to the same StudySpotEntryViewModel.
 */
public class StudySpotPanel extends JPanel implements PropertyChangeListener {

    private final StudySpotEntryViewModel studySpotEntryViewModel;
    private StudySpotController studySpotController;
    private boolean buttonsEnabled = true;

    public StudySpotPanel(StudySpotEntryViewModel studySpotEntryViewModel) {
        this.studySpotEntryViewModel = studySpotEntryViewModel;
        studySpotEntryViewModel.addPropertyChangeListener(this);

        // No gaps of its own, so an empty panel takes up no room at all.
        setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        setOpaque(false);
        redraw();
    }

    /** Given by AppBuilder once the race use case has been built. */
    public void setStudySpotController(StudySpotController studySpotController) {
        this.studySpotController = studySpotController;
    }

    /**
     * Greys the button out or brings it back. The game screen uses this
     * to stop the player from starting a race while the game is being
     * saved or loaded.
     */
    public void setButtonsEnabled(boolean enabled) {
        buttonsEnabled = enabled;
        Component[] buttons = getComponents();
        for (int i = 0; i < buttons.length; i++) {
            buttons[i].setEnabled(enabled);
        }
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        redraw();
    }

    /** Throws the old button away and makes a new one if there is a race here. */
    private void redraw() {
        removeAll();
        if (studySpotEntryViewModel.getState()) {
            add(makeRaceButton());
            add(Box.createHorizontalStrut(Theme.GAP));
        }

        // Swing needs to be told that the panel's contents changed.
        revalidate();
        repaint();
    }

    private JButton makeRaceButton() {
        JButton button = Theme.button("Race for a seat");
        button.setEnabled(buttonsEnabled);
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                if (studySpotController != null) {
                    studySpotController.start();
                }
            }
        });
        return button;
    }
}
