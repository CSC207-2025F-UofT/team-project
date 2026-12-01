package use_case.submit_solve;

import entity.Solve;

public interface SubmitSolveDataAccessInterface {
    void saveSolve(Solve solve);
}