package use_case.save_data;

import use_case.get_data.get_dataInputData;

public interface save_dataInputBoundary {
    /**
     * Executes the save_data use case.
     * @param save_dataInputData the input data
     */
    void execute(save_dataInputData save_dataInputData);
    // just saves, doesn't switch to any view
}




