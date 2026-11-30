package use_case.save_data;

import use_case.save_data.save_dataOutputData;

public interface save_dataOutputBoundary {
    /**
     * Prepares the success view for the save_data Use Case.
     * @param outputData the output data
     * successview = says 'data saved successfully'
     */
    void prepareSuccessView(save_dataOutputData outputData);

    /**
     * Prepares the failure view for the get_data Use Case.
     * @param errorMessage the explanation of the failure
     */
    void prepareFailView(String errorMessage);
}
