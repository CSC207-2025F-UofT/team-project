package data_visualizer_app.use_case.export;

import data_visualizer_app.entity.DataTable;

/**
 * The Interactor for the Export use case.
 * Handles validation and delegates the actual saving to the Data Access layer.
 */
public class SaveDataInteractor implements SaveDataInputBoundary {
    private final SaveDataAccessInterface dataAccessObject;
    private final SaveDataOutputBoundary userPresenter;

    /**
     * Constructs the interactor.
     *
     * @param dataAccessObject the DAO to save files
     * @param userPresenter    the presenter to report success or failure
     */
    public SaveDataInteractor(SaveDataAccessInterface dataAccessObject,
                              SaveDataOutputBoundary userPresenter) {
        this.dataAccessObject = dataAccessObject;
        this.userPresenter = userPresenter;
    }

    /**
     * Executes the export logic based on the input type.
     *
     * @param saveDataInputData the input data containing format, path, and data
     */
    @Override
    public void execute(SaveDataInputData saveDataInputData) {
        // check path
        if (saveDataInputData.getFilePath() == null || saveDataInputData
                .getFilePath().trim().isEmpty()) {
            userPresenter.prepareFailView("Export failed: File path " +
                    "cannot be empty.");
        }
        // if it is a csv or Pdf, data cannot be empty
        else if ((saveDataInputData.getExportType() == ExportType
                .CSV_DATA || saveDataInputData.getExportType() == ExportType.PDF_WITH_CHART)
                && (saveDataInputData.getExportData() == null || saveDataInputData.getExportData()
                .getDataTable() == null || saveDataInputData.getExportData().getDataTable()
                .isEmpty())) {
            userPresenter.prepareFailView("Export failed: No data to export.");
        }
        // if it is a jpg or Pdf, chart can not be empty
        else if ((saveDataInputData.getExportType() == ExportType
                .JPG_CHART_ONLY || saveDataInputData.getExportType() == ExportType.PDF_WITH_CHART)
                && saveDataInputData.getChartImage() == null) {
            userPresenter.prepareFailView("Export failed: No chart image to export.");
        }
        // when all passed, that means we can export
        else {
            try {
                DataTable dataTable = null;
                if (saveDataInputData.getExportData() != null) {
                    dataTable = saveDataInputData.getExportData().getDataTable();
                }


                if (saveDataInputData.getExportType() == ExportType.CSV_DATA) {
                dataAccessObject.saveCsv(dataTable, saveDataInputData.getFilePath());
            }
            else if (saveDataInputData.getExportType() == ExportType.JPG_CHART_ONLY) {
                dataAccessObject.saveJpg(saveDataInputData.getChartImage(),
                        saveDataInputData.getFilePath());
            }
            else if (saveDataInputData.getExportType() == ExportType.PDF_WITH_CHART) {
                dataAccessObject.savePdf(dataTable, saveDataInputData.getChartImage(),
                        saveDataInputData.getFilePath());
            }

                userPresenter.prepareSuccessView(new SaveDataOutputData("Export successful!"));
            } catch (Exception e) {
                // 这里只保留这一句 FailView
                userPresenter.prepareFailView("Export failed: " + e.getMessage());
            }
        }
}
}
