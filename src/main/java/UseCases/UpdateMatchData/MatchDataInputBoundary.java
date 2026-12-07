package UseCases.UpdateMatchData;

import Boundary.InputBoundary;

public interface MatchDataInputBoundary extends InputBoundary{
    /**
     * Executes the use case for updating user match data.
     */
    void execute(MatchDataInputData inputData);
}
