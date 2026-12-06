package export;

import data_visualizer_app.entity.DataTable;
import data_visualizer_app.use_case.export.ExportData;
import data_visualizer_app.use_case.export.SaveDataInteractor;
import data_visualizer_app.use_case.export.SaveDataInputData;
import data_visualizer_app.use_case.export.SaveDataAccessInterface;
import data_visualizer_app.use_case.export.ExportType;
import data_visualizer_app.use_case.export.SaveDataOutputBoundary;
import data_visualizer_app.use_case.export.SaveDataOutputData;

import org.junit.jupiter.api.Test;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Export Interactor.
 */
public class SaveDataInteractorTest {

    // Fake DAo
    private static class FakeSaveDataAccessObject implements SaveDataAccessInterface {
        boolean csvSaved = false;
        boolean jpgSaved = false;
        boolean pdfSaved = false;


        @Override
        public void saveCsv(DataTable dataTable, String filePath) {
            csvSaved = true;
        }

        @Override
        public void saveJpg(BufferedImage chartImage, String filePath) {
            jpgSaved = true;
        }

        @Override
        public void savePdf(DataTable dataTable, BufferedImage chartImage, String filePath) {
            pdfSaved = true;
        }
    }

    private ExportData createMockData() {
        DataTable mockTable = new DataTable(
                Arrays.asList("Col1", "Col2"),
                Arrays.asList(Arrays.asList(1.1, 2.2))
        );
        return new ExportData(mockTable);
    }

    @Test
    public void successTestCsv() {
        // Fake data and DAO
        FakeSaveDataAccessObject fakeDao = new FakeSaveDataAccessObject();

        SaveDataOutputBoundary successPresenter = new SaveDataOutputBoundary() {
            @Override
            public void prepareSuccessView(SaveDataOutputData outputData) {
                assertEquals("Export successful!", outputData.getMessage());
                assertTrue(fakeDao.csvSaved, "CSV should be saved");
            }

            @Override
            public void prepareFailView(String error) {
                fail("The expectation was success, but the failure logic was triggered.：" + error);
            }
        };

        SaveDataInteractor interactor = new SaveDataInteractor(fakeDao, successPresenter);
        SaveDataInputData inputData = new SaveDataInputData(createMockData(),
                "test.csv", null, ExportType.CSV_DATA);

        interactor.execute(inputData);
    }

    @Test
    public void successTestJpg() {
        FakeSaveDataAccessObject fakeDao = new FakeSaveDataAccessObject();
        BufferedImage fakeImage = new BufferedImage(10, 10,
                BufferedImage.TYPE_INT_RGB);

        SaveDataOutputBoundary successPresenter = new SaveDataOutputBoundary() {
            @Override
            public void prepareSuccessView(SaveDataOutputData outputData) {
                assertTrue(fakeDao.jpgSaved, "JPG should be saved");
            }

            @Override
            public void prepareFailView(String error) {
                fail("The expectation was success, but the failure logic was triggered.："
                        + error);
            }
        };

        SaveDataInteractor interactor = new SaveDataInteractor(fakeDao, successPresenter);
        SaveDataInputData inputData = new SaveDataInputData(null,
                "test.jpg", fakeImage, ExportType.JPG_CHART_ONLY);

        interactor.execute(inputData);
    }

    @Test
    public void failureTestEmptyPath() {
        FakeSaveDataAccessObject fakeDao = new FakeSaveDataAccessObject();
        List<List<String>> data = List.of(List.of("1", "1"));

        SaveDataOutputBoundary failurePresenter = new SaveDataOutputBoundary() {
            @Override
            public void prepareSuccessView(SaveDataOutputData outputData) {
                fail("Expected failure due to missing filepath, but success logic triggered");
            }

            @Override
            public void prepareFailView(String error) {
                assertEquals("Export failed: File path cannot be empty.", error);
                assertFalse(fakeDao.csvSaved, "The DAO's method should not be called.");
            }
        };

        SaveDataInteractor interactor = new SaveDataInteractor(fakeDao, failurePresenter);
        // empty filepath
        SaveDataInputData inputData = new SaveDataInputData(createMockData(),
                "", null, ExportType.CSV_DATA);

        interactor.execute(inputData);
    }

    @Test
    public void failureTestMissingDataForCsv() {
        FakeSaveDataAccessObject fakeDao = new FakeSaveDataAccessObject();

        SaveDataOutputBoundary failurePresenter = new SaveDataOutputBoundary() {
            @Override
            public void prepareSuccessView(SaveDataOutputData outputData) {
                fail("Expected failure due to missing data, but success logic triggered");
            }

            @Override
            public void prepareFailView(String error) {
                assertEquals("Export failed: No data to export.", error);
            }
        };

        SaveDataInteractor interactor = new SaveDataInteractor(fakeDao, failurePresenter);
        // empty data list
        DataTable emptyTable = new DataTable(Arrays.asList("Col1", "Col2"), new ArrayList<>());
        ExportData emptyData = new ExportData(emptyTable);
        SaveDataInputData inputData = new SaveDataInputData(emptyData,
                "test.csv", null, ExportType.CSV_DATA);

        interactor.execute(inputData);
    }

    @Test
    public void failureTestMissingImageForJpg() {
        FakeSaveDataAccessObject fakeDao = new FakeSaveDataAccessObject();

        SaveDataOutputBoundary failurePresenter = new SaveDataOutputBoundary() {
            @Override
            public void prepareSuccessView(SaveDataOutputData outputData) {
                fail("Expected failure due to missing image data, but success logic triggered");
            }

            @Override
            public void prepareFailView(String error) {
                assertEquals("Export failed: No chart image to export.", error);
            }
        };

        SaveDataInteractor interactor = new SaveDataInteractor(fakeDao, failurePresenter);
        // it is a blank image
        SaveDataInputData inputData = new SaveDataInputData(null,
                "test.jpg", null, ExportType.JPG_CHART_ONLY);

        interactor.execute(inputData);
    }
    @Test
    public void successTestPdf() {
        FakeSaveDataAccessObject fakeDao = new FakeSaveDataAccessObject();
        BufferedImage fakeImage = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);

        SaveDataOutputBoundary successPresenter = new SaveDataOutputBoundary() {
            @Override
            public void prepareSuccessView(SaveDataOutputData outputData) {
                assertEquals("Export successful!", outputData.getMessage());
                assertTrue(fakeDao.pdfSaved, "PDF should be saved");
            }

            @Override
            public void prepareFailView(String error) {
                fail("Expected success, but failure logic was triggered: " + error);
            }
        };

        SaveDataInteractor interactor = new SaveDataInteractor(fakeDao, successPresenter);
        SaveDataInputData inputData = new SaveDataInputData(createMockData(),
                "test.pdf", fakeImage, ExportType.PDF_WITH_CHART);

        interactor.execute(inputData);
    }

    @Test
    public void failureTestMissingDataForPdf() {
        FakeSaveDataAccessObject fakeDao = new FakeSaveDataAccessObject();
        BufferedImage fakeImage = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);

        SaveDataOutputBoundary failurePresenter = new SaveDataOutputBoundary() {
            @Override
            public void prepareSuccessView(SaveDataOutputData outputData) {
                fail("Expected failure due to missing data, but success logic triggered");
            }

            @Override
            public void prepareFailView(String error) {
                assertEquals("Export failed: No data to export.", error);
            }
        };

        SaveDataInteractor interactor = new SaveDataInteractor(fakeDao, failurePresenter);
        DataTable emptyTable = new DataTable(Arrays.asList("Col1", "Col2"), new ArrayList<>());
        ExportData emptyData = new ExportData(emptyTable);
        SaveDataInputData inputData = new SaveDataInputData(emptyData,
                "test.pdf", fakeImage, ExportType.PDF_WITH_CHART);

        interactor.execute(inputData);
    }

    @Test
    public void failureTestWhitespacePath() {
        FakeSaveDataAccessObject fakeDao = new FakeSaveDataAccessObject();

        SaveDataOutputBoundary failurePresenter = new SaveDataOutputBoundary() {
            @Override
            public void prepareSuccessView(SaveDataOutputData outputData) {
                fail("Expected failure due to whitespace filepath, but success logic triggered");
            }

            @Override
            public void prepareFailView(String error) {
                assertEquals("Export failed: File path cannot be empty.", error);
                assertFalse(fakeDao.csvSaved, "The DAO's method should not be called.");
            }
        };

        SaveDataInteractor interactor = new SaveDataInteractor(fakeDao, failurePresenter);
        SaveDataInputData inputData = new SaveDataInputData(createMockData(),
                "   ", null, ExportType.CSV_DATA);

        interactor.execute(inputData);
    }

    @Test
    public void failureTestNullExportData() {
        FakeSaveDataAccessObject fakeDao = new FakeSaveDataAccessObject();

        SaveDataOutputBoundary failurePresenter = new SaveDataOutputBoundary() {
            @Override
            public void prepareSuccessView(SaveDataOutputData outputData) {
                fail("Expected failure due to null data object, but success logic triggered");
            }

            @Override
            public void prepareFailView(String error) {
                assertEquals("Export failed: No data to export.", error);
            }
        };

        SaveDataInteractor interactor = new SaveDataInteractor(fakeDao, failurePresenter);
        SaveDataInputData inputData = new SaveDataInputData(null,
                "test.csv", null, ExportType.CSV_DATA);

        interactor.execute(inputData);
    }

    @Test
    public void failureTestMissingImageForPdf() {
        FakeSaveDataAccessObject fakeDao = new FakeSaveDataAccessObject();

        SaveDataOutputBoundary failurePresenter = new SaveDataOutputBoundary() {
            @Override
            public void prepareSuccessView(SaveDataOutputData outputData) {
                fail("Expected failure due to missing image for PDF, but success logic triggered");
            }

            @Override
            public void prepareFailView(String error) {
                assertEquals("Export failed: No chart image to export.", error);
            }
        };

        SaveDataInteractor interactor = new SaveDataInteractor(fakeDao, failurePresenter);
        SaveDataInputData inputData = new SaveDataInputData(createMockData(),
                "test.pdf", null, ExportType.PDF_WITH_CHART);

        interactor.execute(inputData);
    }

    @Test
    public void failureTestNullColumnNames() {
        FakeSaveDataAccessObject fakeDao = new FakeSaveDataAccessObject();

        SaveDataOutputBoundary failurePresenter = new SaveDataOutputBoundary() {
            @Override
            public void prepareSuccessView(SaveDataOutputData outputData) {
                fail("Expected failure due to null column names, but success logic triggered");
            }

            @Override
            public void prepareFailView(String error) {
                assertEquals("Export failed: No data to export.", error);
            }
        };

        SaveDataInteractor interactor = new SaveDataInteractor(fakeDao, failurePresenter);
        DataTable brokenTable = new DataTable(new ArrayList<>(), new ArrayList<>());
        ExportData brokenData = new ExportData(brokenTable);
        SaveDataInputData inputData = new SaveDataInputData(brokenData,
                "test.csv", null, ExportType.CSV_DATA);

        interactor.execute(inputData);
    }
}
