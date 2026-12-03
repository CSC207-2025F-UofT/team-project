package use_case.start_round;

/**
 * Output boundary for the start round use case
 */
public interface StartRoundOutputBoundary {
    /**
     * prepares the success view for the start round use case
     * @param data the output data
     */
    void prepareSuccessView(StartRoundOutputData data);
}
