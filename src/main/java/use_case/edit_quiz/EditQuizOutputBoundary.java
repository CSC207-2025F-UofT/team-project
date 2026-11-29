package use_case.edit_quiz;

public interface EditQuizOutputBoundary {

    void prepareEditorView(EditQuizOutputData outputData);

    void prepareSavedView(EditQuizOutputData outputData);

    /** Shows why a change could not be made. The draft is left unchanged. */
    void prepareFailView(String error);
}
