package view;

import javax.swing.JButton;

/**
 * The Mark button on a cat's card and detail page. It reads "Mark" until the cat is marked and "Marked" after.
 */
public class MarkButton extends JButton {
    private final String petName;

    /**
     * Creates the button for a cat that is not marked yet.
     *
     * @param petName the cat's name, used for the accessible name
     */
    public MarkButton(String petName) {
        this.petName = petName;
        showMarked(false);
    }

    /**
     * Shows whether the cat is marked.
     *
     * @param marked true if the cat is marked
     */
    public final void showMarked(boolean marked) {
        setText(marked ? "★ Marked" : "☆ Mark");
        getAccessibleContext().setAccessibleName((marked ? "Remove mark from " : "Mark ") + petName);
    }
}
