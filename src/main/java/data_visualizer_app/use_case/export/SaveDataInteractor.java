package data_visualizer_app.use_case.export;

public class SaveDataInteractor implements SaveDataInputBoundary {
    private final SaveDataAccessInterface dataAccessObject;
    private final SaveDataOutputBoundary userPresenter;

    public SaveDataInteractor(SaveDataAccessInterface dataAccessObject,
                              SaveDataOutputBoundary userPresenter) {
        this.dataAccessObject = dataAccessObject;
        this.userPresenter = userPresenter;
    }

    @Override
    public void excute(SaveDataInputData saveDataInputData) {
        if (saveDataInputData.getFilepath() == null || saveDataInputData.getFilepath().trim().isEmpty()) {
            userPresenter.prepareFailView("Export failed: File path cannot be empty.");
        }
        // csv or pdf, data cannot be empty
        else if ((saveDataInputData.getExportType() == ExportType.CSV_DATA || saveDataInputData.getExportType() == ExportType.PDF_WITH_CHART)
                && (saveDataInputData.getExportData() == null || saveDataInputData.getExportData().getRows().isEmpty())) {
            userPresenter.prepareFailView("Export failed: No data to export.");
        }
        // jpg or pdf, chart can not be empty
        else if ((saveDataInputData.getExportType() == ExportType.JPG_CHART_ONLY || saveDataInputData.getExportType() == ExportType.PDF_WITH_CHART)
                && saveDataInputData.getChartImage() == null) {
            userPresenter.prepareFailView("Export failed: No chart image to export.");
        }
        // all passed
        else {
            if (saveDataInputData.getExportType() == ExportType.CSV_DATA) {
                dataAccessObject.saveCsv(saveDataInputData.getExportData().getColumnNames(),
                        saveDataInputData.getExportData().getRows(), saveDataInputData.getFilepath());
            } else if (saveDataInputData.getExportType() == ExportType.JPG_CHART_ONLY) {
                dataAccessObject.saveJpg(saveDataInputData.getChartImage(), saveDataInputData.getFilepath());
            } else if (saveDataInputData.getExportType() == ExportType.PDF_WITH_CHART) {
                dataAccessObject.savePdf(saveDataInputData.getExportData().getColumnNames(),
                        saveDataInputData.getExportData().getRows(), saveDataInputData.getChartImage(), saveDataInputData.getFilepath());
            }

            userPresenter.prepareSuccessView(new SaveDataOutputData("Export successful!"));
        }
    }
}
