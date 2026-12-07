package use_case.don_note;

/** What the don's note use case can ask the presenter to show. */
public interface DonNoteOutputBoundary {

    /** Show the note, or nothing if its text is empty. */
    void prepareNoteView(DonNoteOutputData outputData);
}
