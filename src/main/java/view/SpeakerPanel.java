package view;

import java.awt.BorderLayout;
import java.awt.Font;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import interface_adapter.hud.Mood;

/**
 * Somebody saying something: their face on the left and their words in
 * a speech bubble next to it. The conversation screen, the intro and
 * the don's note on the game screen are all built from this.
 */
public class SpeakerPanel extends JPanel {

    private final Portrait portrait;
    private final SpeechBubble bubble = new SpeechBubble();
    private final JTextArea textArea = Theme.readOnlyText();

    /**
     * @param characterId  whose face to show, e.g. Portraits.DON_ID
     * @param portraitSize the width and height of the face in pixels
     */
    public SpeakerPanel(String characterId, int portraitSize) {
        portrait = new Portrait(characterId, portraitSize);

        setLayout(new BorderLayout(6, 0));
        setOpaque(false);

        // The face stays at the top even when the words run to many lines.
        JPanel faceColumn = new JPanel(new BorderLayout());
        faceColumn.setOpaque(false);
        faceColumn.add(portrait, BorderLayout.NORTH);
        add(faceColumn, BorderLayout.WEST);

        // A long speech scrolls inside the bubble.
        JScrollPane scroll = new JScrollPane(textArea);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        bubble.add(scroll, BorderLayout.CENTER);
        add(bubble, BorderLayout.CENTER);
    }

    /** Changes who is speaking. Their face goes back to its usual expression. */
    public void setSpeaker(String characterId) {
        portrait.setCharacter(characterId);
    }

    public void setMood(Mood mood) {
        portrait.setMood(mood);
    }

    public void setText(String text) {
        textArea.setText(text);
        // Start reading from the top, not from where the last text was scrolled to.
        textArea.setCaretPosition(0);
    }

    /** Makes the bubble this many lines of text tall; a longer text scrolls. */
    public void setTextRows(int rows) {
        textArea.setRows(rows);
    }

    public void setTextFont(Font font) {
        textArea.setFont(font);
    }

    /** With false, the bubble loses its tail: the text is something that happened, not something said. */
    public void setSpoken(boolean spoken) {
        bubble.setTailShown(spoken);
    }
}
