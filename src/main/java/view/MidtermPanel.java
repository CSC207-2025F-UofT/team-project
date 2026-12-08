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

import interface_adapter.midterm.MidtermController;
import interface_adapter.midterm.MidtermEntryState;
import interface_adapter.midterm.MidtermEntryViewModel;

/**
 * The "Sit the midterm" button. It only shows up while the player is at
 * the Exam Centre. Once today's midterm has been sat, a short note takes
 * its place, so the player can see why the button is gone.
 *
 * It is its own little panel because two screens need it: the game
 * screen (with the map) and the location screen. Each screen gets its
 * own MidtermPanel, and both listen to the same MidtermEntryViewModel.
 */
public class MidtermPanel extends JPanel implements PropertyChangeListener {

    private final MidtermEntryViewModel midtermEntryViewModel;
    private MidtermController midtermController;
    private boolean buttonsEnabled = true;

    public MidtermPanel(MidtermEntryViewModel midtermEntryViewModel) {
        this.midtermEntryViewModel = midtermEntryViewModel;
        midtermEntryViewModel.addPropertyChangeListener(this);

        // No gaps of its own, so an empty panel takes up no room at all.
        setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        setOpaque(false);
        redraw();
    }

    /** Given by AppBuilder once the midterm use case has been built. */
    public void setMidtermController(MidtermController midtermController) {
        this.midtermController = midtermController;
    }

    /**
     * Greys the button out or brings it back. The game screen uses this
     * to stop the player from sitting a midterm while the game is being
     * saved or loaded.
     */
    public void setButtonsEnabled(boolean enabled) {
        buttonsEnabled = enabled;
        Component[] parts = getComponents();
        for (int i = 0; i < parts.length; i++) {
            if (parts[i] instanceof JButton) {
                parts[i].setEnabled(enabled);
            }
        }
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        redraw();
    }

    /** Throws the old contents away and shows what fits where the player is now. */
    private void redraw() {
        MidtermEntryState state = midtermEntryViewModel.getState();

        removeAll();
        if (state.isAtExamCentre()) {
            if (state.isAlreadySat()) {
                add(Theme.note("You have sat today's midterm."));
            } else {
                add(makeSitButton());
            }
            add(Box.createHorizontalStrut(Theme.GAP));
        }

        // Swing needs to be told that the panel's contents changed.
        revalidate();
        repaint();
    }

    private JButton makeSitButton() {
        JButton button = Theme.button("Sit the midterm");
        button.setEnabled(buttonsEnabled);
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                // The controller is only missing if the app was built
                // without the midterm use case, and then there is nothing to do.
                if (midtermController != null) {
                    midtermController.start();
                }
            }
        });
        return button;
    }
}
