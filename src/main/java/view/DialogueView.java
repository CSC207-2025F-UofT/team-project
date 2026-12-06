package view;

import interface_adapter.hud.HudViewModel;
import interface_adapter.talk_to_npc.DialogueState;
import interface_adapter.talk_to_npc.DialogueViewModel;
import interface_adapter.talk_to_npc.TalkToNpcController;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;

/**
 * The conversation screen: the stats on top, what the character says in
 * the middle, and the player's responses as buttons at the bottom.
 *
 * After the player picks the response that ends the conversation, the
 * same screen shows what happened and the response buttons are replaced
 * by a single Back button.
 *
 * Since Story 11 the character's reply may be written by an LLM, which
 * can take a few seconds. So when a response is picked, this view shows
 * a "thinking" message and asks for the reply on a background thread.
 * That way the window never freezes while we wait.
 *
 * This view only listens to the DialogueViewModel and calls the
 * TalkToNpcController. It never decides what a response does.
 */
public class DialogueView extends JPanel implements PropertyChangeListener {

    private final DialogueViewModel dialogueViewModel;
    private TalkToNpcController talkToNpcController;

    private final JLabel nameLabel = Theme.heading(" ");
    private final JTextArea speechArea = Theme.readOnlyText();
    private final JPanel buttonPanel = new JPanel();

    public DialogueView(DialogueViewModel dialogueViewModel, HudViewModel hudViewModel) {
        this.dialogueViewModel = dialogueViewModel;
        dialogueViewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);
        add(new StatsPanel(hudViewModel), BorderLayout.NORTH);

        // The speech can be a few sentences long, so it sits in a text
        // area that wraps, inside a scroll pane in case it is very long.
        speechArea.setFont(Theme.TEXT_FONT.deriveFont(16f));
        JScrollPane speechScroll = new JScrollPane(speechArea);
        speechScroll.setBorder(null);
        speechScroll.setOpaque(false);
        speechScroll.getViewport().setOpaque(false);

        JPanel speechCard = Theme.card();
        speechCard.setLayout(new BorderLayout(0, 10));
        speechCard.add(nameLabel, BorderLayout.NORTH);
        speechCard.add(speechScroll, BorderLayout.CENTER);

        // One column, as many rows as there are buttons.
        buttonPanel.setLayout(new GridLayout(0, 1, 0, Theme.GAP));
        buttonPanel.setOpaque(false);

        JPanel body = new JPanel(new BorderLayout(0, Theme.PADDING));
        body.setOpaque(false);
        body.setBorder(Theme.padding(Theme.PADDING));
        body.add(speechCard, BorderLayout.CENTER);
        body.add(buttonPanel, BorderLayout.SOUTH);
        add(body, BorderLayout.CENTER);
    }

    /** Given by AppBuilder once the talk use case has been built. */
    public void setTalkToNpcController(TalkToNpcController talkToNpcController) {
        this.talkToNpcController = talkToNpcController;
    }

    public String getViewName() {
        return dialogueViewModel.getViewName();
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        DialogueState state = dialogueViewModel.getState();

        if (DialogueViewModel.ERROR_PROPERTY.equals(evt.getPropertyName())) {
            JOptionPane.showMessageDialog(this, state.getErrorMessage());
        }
        // Redraw after an error too. A refused response (for example, not
        // enough money) leaves the "thinking" message up, and redrawing
        // puts the response buttons back.
        redraw(state);
    }

    /** Puts the current conversation on screen. */
    private void redraw(final DialogueState state) {
        nameLabel.setText(state.getNpcName());

        // The buttons are different every time, so throw the old ones
        // away and make new ones.
        buttonPanel.removeAll();

        if (state.isFinished()) {
            speechArea.setText(state.getResultMessage());
            buttonPanel.add(makeBackButton());
        } else {
            speechArea.setText(state.getText());
            List<String> optionIds = state.getOptionIds();
            List<String> optionTexts = state.getOptionTexts();
            for (int i = 0; i < optionIds.size(); i++) {
                buttonPanel.add(makeOptionButton(state, optionIds.get(i), optionTexts.get(i)));
            }
        }

        // Swing needs to be told that the panel's contents changed.
        buttonPanel.revalidate();
        buttonPanel.repaint();
    }

    /**
     * Shown between picking a response and getting the reply. The
     * response buttons are taken away so the player cannot answer twice.
     */
    private void showThinking(DialogueState state) {
        nameLabel.setText(state.getNpcName() + " is thinking of what to say");
        speechArea.setText("...");
        buttonPanel.removeAll();
        buttonPanel.revalidate();
        buttonPanel.repaint();
    }

    /**
     * Sends the player's response to the use case without freezing the
     * window.
     *
     * A SwingWorker runs doInBackground() on a background thread, where
     * waiting a few seconds for the LLM is fine. When the reply is
     * ready, the presenter updates the view model and this view redraws
     * itself through propertyChange, as usual.
     */
    private void chooseInBackground(final DialogueState state, final String optionId) {
        showThinking(state);

        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                talkToNpcController.choose(state.getNpcId(), state.getNodeId(), optionId);
                return null;
            }

            @Override
            protected void done() {
                // done() runs back on Swing's thread. Normally there is
                // nothing left to do here. get() only throws if something
                // crashed in the background, and then the player must
                // not be left staring at "..." forever.
                try {
                    get();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    showProblem();
                } catch (ExecutionException e) {
                    showProblem();
                }
            }
        };
        worker.execute();
    }

    /** Puts the conversation back on screen after an unexpected failure. */
    private void showProblem() {
        redraw(dialogueViewModel.getState());
        JOptionPane.showMessageDialog(this, "Something went wrong. Please try that again.");
    }

    private JButton makeOptionButton(final DialogueState state, final String optionId, String optionText) {
        JButton button = Theme.button(optionText);
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                chooseInBackground(state, optionId);
            }
        });
        return button;
    }

    private JButton makeBackButton() {
        JButton button = Theme.primaryButton("Back");
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                talkToNpcController.leave();
            }
        });
        return button;
    }
}
