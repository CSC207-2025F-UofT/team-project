package use_case.submit_solve;

/** Entry point for saving a completed daily scramble solve. */
public interface SubmitSolveInputBoundary {
    void execute(SubmitSolveInputData inputData);
}