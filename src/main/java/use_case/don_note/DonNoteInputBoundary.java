package use_case.don_note;

/** What the don's note use case can be asked to do. */
public interface DonNoteInputBoundary {

    /** Something may have changed, so write today's note again. */
    void lookAround();
}
