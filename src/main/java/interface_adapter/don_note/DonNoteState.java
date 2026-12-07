package interface_adapter.don_note;

/**
 * What the don's note on the game screen shows.
 *
 * Mutable on purpose (like the other state classes): the presenter fills
 * it in and the view reads it.
 */
public class DonNoteState {

    private String text = "";
    private boolean worried = false;

    /** The note; empty when there is nothing to say and the note is hidden. */
    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    /** True if the note is a warning, so the don looks worried. */
    public boolean isWorried() {
        return worried;
    }

    public void setWorried(boolean worried) {
        this.worried = worried;
    }
}
