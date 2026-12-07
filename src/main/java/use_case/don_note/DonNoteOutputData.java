package use_case.don_note;

/**
 * What the don has to say right now.
 */
public class DonNoteOutputData {

    private final String text;
    private final boolean worried;

    /**
     * @param text    the note; empty when there is no game to write about
     * @param worried true if the note is a warning, so the don looks worried
     */
    public DonNoteOutputData(String text, boolean worried) {
        this.text = text;
        this.worried = worried;
    }

    public String getText() {
        return text;
    }

    public boolean isWorried() {
        return worried;
    }
}
