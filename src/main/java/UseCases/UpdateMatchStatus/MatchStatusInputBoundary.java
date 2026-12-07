package UseCases.UpdateMatchStatus;

import Boundary.InputBoundary;

public interface MatchStatusInputBoundary extends InputBoundary{
    /**
     * Executes the updaate match status use case.
     */
    void execute(MatchStatusInputData inputData);
}
