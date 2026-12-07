package interface_adapter.don_note;

import use_case.don_note.DonNoteInputBoundary;

/** Asks the don's note use case for a new note whenever the game changes. */
public class DonNoteController {

    private final DonNoteInputBoundary donNoteInteractor;

    public DonNoteController(DonNoteInputBoundary donNoteInteractor) {
        this.donNoteInteractor = donNoteInteractor;
    }

    /** The day, the stats or the weather may have changed, so write the note again. */
    public void lookAround() {
        donNoteInteractor.lookAround();
    }
}
