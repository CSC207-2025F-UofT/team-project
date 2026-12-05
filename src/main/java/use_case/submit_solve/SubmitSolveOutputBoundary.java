package use_case.submit_solve;

/** How the submit-solve use case reports its result. */
public interface SubmitSolveOutputBoundary {
    /** The Solve was saved (show the solve time). */
    void prepareSuccessView(SubmitSolveOutputData outputData);

    void prepareFailView(String errorMessage);
}