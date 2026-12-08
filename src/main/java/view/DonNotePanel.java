package view;

import java.awt.BorderLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.JPanel;

import interface_adapter.don_note.DonNoteState;
import interface_adapter.don_note.DonNoteViewModel;
import interface_adapter.hud.Mood;

/**
 * Sam, the residence don, with a short note for today in a speech
 * bubble. It sits above the map on the game screen, and it hides itself
 * when the don has nothing to say.
 */
public class DonNotePanel extends JPanel implements PropertyChangeListener {

    /** The don's face is this many pixels wide and high. */
    private static final int FACE_SIZE = 56;
    /** The note is short, so two lines are enough; a longer one scrolls. */
    private static final int LINES = 2;

    private final DonNoteViewModel donNoteViewModel;
    private final SpeakerPanel speakerPanel = new SpeakerPanel(Portraits.DON_ID, FACE_SIZE);

    public DonNotePanel(DonNoteViewModel donNoteViewModel) {
        this.donNoteViewModel = donNoteViewModel;
        donNoteViewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout());
        setOpaque(false);
        speakerPanel.setTextRows(LINES);
        add(speakerPanel, BorderLayout.CENTER);
        redraw();
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        redraw();
    }

    private void redraw() {
        DonNoteState state = donNoteViewModel.getState();
        setVisible(!state.getText().isEmpty());
        speakerPanel.setText(state.getText());
        speakerPanel.setMood(state.isWorried() ? Mood.WORRIED : Mood.CHEERFUL);
    }
}
