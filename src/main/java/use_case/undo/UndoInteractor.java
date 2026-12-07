package use_case.undo;

import entity.Student;

/**
 * The Interactor for the Undo use case.
 */
public class UndoInteractor implements UndoInputBoundary {

    private final CommandHistory commandHistory;
    private final UndoDataAccessInterface dataAccess;
    private final UndoOutputBoundary undoPresenter;

    public UndoInteractor(CommandHistory commandHistory,
                          UndoDataAccessInterface dataAccess,
                          UndoOutputBoundary undoPresenter) {
        this.commandHistory = commandHistory;
        this.dataAccess = dataAccess;
        this.undoPresenter = undoPresenter;
    }

    @Override
    public void execute() {
        boolean undone = commandHistory.undoLast();

        if (undone) {
            String username = dataAccess.getCurrentUsername();
            Student student = dataAccess.get(username);
            undoPresenter.prepareSuccessView(student.getCourses());
        }
        else {
            undoPresenter.prepareFailView("Nothing to undo.");
        }
    }
}