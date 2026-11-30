package use_case.welcome_menu;

public interface WelcomeOutputBoundary {
    /**
     * Prepares the success view for the start round Use Case.
     * @param outputData the output data
     */
    void prepareSuccessView(WelcomeOutputData outputData);


    /**
     * Prepares the failure view for the start round Use Case.
     * @param errorMessage the explanation of the failure
     */
    void prepareFailView(String errorMessage);

    /**
     * Switches to the view for the stats Use Case.
     */
    void switchToStatsView();
}
