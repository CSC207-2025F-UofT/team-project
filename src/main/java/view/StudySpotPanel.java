package view;

import interface_adapter.study_spot.StudySpotController;
import interface_adapter.study_spot.StudySpotEntryViewModel;

import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.JButton;
import javax.swing.JPanel;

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

        // No vertical gap, so the button lines up with the buttons next to this panel.
        setLayout(new FlowLayout(FlowLayout.CENTER, 5, 0));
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
        }

        // Swing needs to be told that the panel's contents changed.
        revalidate();
        repaint();
    }

    private JButton makeRaceButton() {
        JButton button = new JButton("Race for a seat");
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
