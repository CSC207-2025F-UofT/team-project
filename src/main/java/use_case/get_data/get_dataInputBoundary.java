package use_case.get_data;

public interface get_dataInputBoundary {

    /**
     * Executes the get_data use case.
     * @param get_dataInputData the input data
     */
    void execute(get_dataInputData get_dataInputData);


    /**
     * Switches to different views
     */
    void switchToUserViewGraphView();
    void switchToTestSelectionView();
    void switchToProductivityInputView();
    void switchToMoodInputView();



}
