package data_visualizer_app.use_case.export;

/**
 * Input boundary for the export use case.
 */
public interface SaveDataInputBoundary {

    /**
     * Executes the export process.
     *
     * @param inputData the data and settings needed for the export
     */
    void execute(SaveDataInputData inputData);
}
