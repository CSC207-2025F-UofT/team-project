package view;

import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;

import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JPanel;

import interface_adapter.talk_to_npc.NpcsHereState;
import interface_adapter.talk_to_npc.NpcsHereViewModel;
import interface_adapter.talk_to_npc.TalkToNpcController;

/**
 * A row of Talk buttons, one for each character at the building the
 * player is in. When nobody is around the row is empty, so there is
 * nothing to click.
 *
 * It is its own little panel because two screens need it: the game
 * screen (with the map) and the location screen. Each screen gets its
 * own TalkPanel, and both listen to the same NpcsHereViewModel.
 */
public class TalkPanel extends JPanel implements PropertyChangeListener {

    private final NpcsHereViewModel npcsHereViewModel;
    private TalkToNpcController talkToNpcController;
    private boolean buttonsEnabled = true;

    public TalkPanel(NpcsHereViewModel npcsHereViewModel) {
        this.npcsHereViewModel = npcsHereViewModel;
        npcsHereViewModel.addPropertyChangeListener(this);

        // No gaps of its own, so an empty panel takes up no room at all.
        setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        setOpaque(false);
        redraw();
    }

    /** Given by AppBuilder once the talk use case has been built. */
    public void setTalkToNpcController(TalkToNpcController talkToNpcController) {
        this.talkToNpcController = talkToNpcController;
    }

    /**
     * Greys the Talk buttons out or brings them back. The game screen
     * uses this to stop the player from starting a conversation while
     * the game is being saved or loaded.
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

    /** Throws the old buttons away and makes one for each character here now. */
    private void redraw() {
        NpcsHereState state = npcsHereViewModel.getState();
        List<String> npcIds = state.getNpcIds();
        List<String> npcNames = state.getNpcNames();

        removeAll();
        for (int i = 0; i < npcIds.size(); i++) {
            add(makeTalkButton(npcIds.get(i), npcNames.get(i)));
            add(Box.createHorizontalStrut(Theme.GAP));
        }

        // Swing needs to be told that the panel's contents changed.
        revalidate();
        repaint();
    }

    private JButton makeTalkButton(final String npcId, String npcName) {
        JButton button = Theme.button("Talk to the " + npcName);
        button.setEnabled(buttonsEnabled);
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                // The controller is only missing if the app was built
                // without the talk use case, and then there is nothing to do.
                if (talkToNpcController != null) {
                    talkToNpcController.start(npcId);
                }
            }
        });
        return button;
    }
}
