package data_visualizer_app.use_case.filter;

import data_visualizer_app.entity.operation.DataOperation;

/**
 * Turns a request into the operation it describes.
 */
public interface DataOperationFactory {
    /**
     * @throws data_visualizer_app.entity.InvalidOperationException if the request is missing
     *         or has invalid parameters
     */
    DataOperation create(ApplyOperationInputData inputData);
}
