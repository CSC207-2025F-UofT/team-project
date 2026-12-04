package use_case.load_scramble;

/** Used for loading the daily scramble for a selected puzzle. */
public interface LoadScrambleInputBoundary {
    void execute(LoadScrambleInputData inputData);
}
