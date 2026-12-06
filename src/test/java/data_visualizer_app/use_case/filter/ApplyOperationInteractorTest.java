package data_visualizer_app.use_case.filter;

import data_visualizer_app.data_access.InMemoryWorkingSetDataAccessObject;
import data_visualizer_app.entity.DataTable;
import data_visualizer_app.entity.Dataset;
import data_visualizer_app.entity.WorkingSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ApplyOperationInteractorTest {

    private static final List<String> COLUMNS = Arrays.asList("x", "y");

    private DataTable original;
    private InMemoryWorkingSetDataAccessObject dataAccess;
    private RecordingPresenter presenter;
    private ApplyOperationInteractor interactor;

    @BeforeEach
    void setUp() {
        original = new DataTable(COLUMNS, Arrays.asList(
                Arrays.asList(3.0, 10.0),
                Arrays.asList(1.0, 100.0),
                Arrays.asList(2.0, 1000.0)));
        dataAccess = new InMemoryWorkingSetDataAccessObject();
        dataAccess.saveWorkingSet(new WorkingSet(original));
        presenter = new RecordingPresenter();
        interactor = new ApplyOperationInteractor(dataAccess, new DefaultDataOperationFactory(), presenter);
    }

    // ---- Threshold filter ----

    @Test
    void thresholdFilterKeepsOnlyMatchingRows() {
        interactor.execute(threshold("x", ">", "1.5"));

        List<List<Double>> expected = Arrays.asList(
                Arrays.asList(3.0, 10.0),
                Arrays.asList(2.0, 1000.0));
        assertSuccess();
        assertEquals(expected, presenter.successOutput.getRows());
        assertEquals(2, presenter.successOutput.getRowCount());
        assertEquals(expected, dataAccess.getWorkingSet().getData().getRows());
    }

    @Test
    void thresholdFilterWithNoMatchesSucceedsWithEmptyTable() {
        interactor.execute(threshold("x", ">", "100"));

        assertSuccess();
        assertEquals(0, presenter.successOutput.getRowCount());
        assertTrue(presenter.successOutput.getRows().isEmpty());
        assertEquals(COLUMNS, presenter.successOutput.getColumnNames());
        assertEquals("No matching records found.", presenter.successOutput.getMessage());
        assertTrue(dataAccess.getWorkingSet().getData().isEmpty());
    }

    @Test
    void thresholdFilterWithMissingValueFails() {
        Map<String, String> parameters = new HashMap<>();
        parameters.put(ApplyOperationInputData.OPERATOR, ">");
        interactor.execute(new ApplyOperationInputData(OperationType.THRESHOLD_FILTER, "x", parameters));

        assertFailureAndWorkingSetUnchanged();
    }

    @Test
    void thresholdFilterWithNonNumericValueFails() {
        interactor.execute(threshold("x", ">", "abc"));

        assertFailureAndWorkingSetUnchanged();
    }

    @Test
    void thresholdFilterWithNaNValueFails() {
        interactor.execute(threshold("x", ">", "NaN"));

        assertFailureAndWorkingSetUnchanged();
    }

    @Test
    void thresholdFilterWithInfiniteValueFails() {
        interactor.execute(threshold("x", ">", "Infinity"));

        assertFailureAndWorkingSetUnchanged();
    }

    @Test
    void thresholdFilterWithNegativeInfiniteValueFails() {
        interactor.execute(threshold("x", ">", "-Infinity"));

        assertFailureAndWorkingSetUnchanged();
    }

    @Test
    void thresholdFilterWithOverflowingValueFails() {
        interactor.execute(threshold("x", ">", "1e999"));

        assertFailureAndWorkingSetUnchanged();
    }

    @Test
    void thresholdFilterWithUnknownOperatorFails() {
        interactor.execute(threshold("x", "=>", "1"));

        assertFailureAndWorkingSetUnchanged();
    }

    // ---- Log transform ----

    @Test
    void logTransformReplacesColumnWithNaturalLog() {
        interactor.execute(new ApplyOperationInputData(OperationType.LOG_TRANSFORM, "y", Collections.emptyMap()));

        assertSuccess();
        List<List<Double>> rows = presenter.successOutput.getRows();
        assertEquals(Math.log(10.0), rows.get(0).get(1), 1e-9);
        assertEquals(Math.log(100.0), rows.get(1).get(1), 1e-9);
        assertEquals(Math.log(1000.0), rows.get(2).get(1), 1e-9);
        assertEquals(Arrays.asList(3.0, 1.0, 2.0),
                Arrays.asList(rows.get(0).get(0), rows.get(1).get(0), rows.get(2).get(0)));
    }

    @Test
    void logTransformOnNonPositiveValueFails() {
        DataTable withZero = new DataTable(COLUMNS, Arrays.asList(
                Arrays.asList(1.0, 5.0),
                Arrays.asList(0.0, 6.0)));
        dataAccess.saveWorkingSet(new WorkingSet(withZero));

        interactor.execute(new ApplyOperationInputData(OperationType.LOG_TRANSFORM, "x", Collections.emptyMap()));

        assertFailure();
        assertEquals(withZero, dataAccess.getWorkingSet().getData());
    }

    // ---- Sort ----

    @Test
    void sortAscendingOrdersRowsByColumn() {
        interactor.execute(sort("x", "ascending"));

        assertSuccess();
        assertEquals(Arrays.asList(
                Arrays.asList(1.0, 100.0),
                Arrays.asList(2.0, 1000.0),
                Arrays.asList(3.0, 10.0)), presenter.successOutput.getRows());
    }

    @Test
    void sortDescendingOrdersRowsByColumn() {
        interactor.execute(sort("x", "descending"));

        assertSuccess();
        assertEquals(Arrays.asList(
                Arrays.asList(3.0, 10.0),
                Arrays.asList(2.0, 1000.0),
                Arrays.asList(1.0, 100.0)), presenter.successOutput.getRows());
    }

    @Test
    void sortWithUnknownDirectionFails() {
        interactor.execute(sort("x", "sideways"));

        assertFailureAndWorkingSetUnchanged();
    }

    // ---- General ----

    @Test
    void unknownColumnFails() {
        interactor.execute(threshold("q", ">", "1"));

        assertFailureAndWorkingSetUnchanged();
        assertTrue(presenter.failMessage.contains("q"));
    }

    @Test
    void missingOperationTypeFails() {
        interactor.execute(new ApplyOperationInputData(null, "x", Collections.emptyMap()));

        assertFailureAndWorkingSetUnchanged();
    }

    @Test
    void noWorkingSetLoadedFails() {
        InMemoryWorkingSetDataAccessObject emptyDataAccess = new InMemoryWorkingSetDataAccessObject();
        ApplyOperationInteractor emptyInteractor =
                new ApplyOperationInteractor(emptyDataAccess, new DefaultDataOperationFactory(), presenter);

        emptyInteractor.execute(sort("x", "ascending"));

        assertFailure();
        assertEquals("No dataset loaded.", presenter.failMessage);
    }

    @Test
    void canonicalDatasetIsNeverModified() {
        Dataset dataset = new Dataset("sample", original);
        dataAccess.saveWorkingSet(new WorkingSet(dataset.getData()));

        interactor.execute(threshold("x", ">", "1.5"));
        interactor.execute(new ApplyOperationInputData(OperationType.LOG_TRANSFORM, "y", Collections.emptyMap()));
        interactor.execute(sort("x", "descending"));

        assertEquals(3, presenter.successCount);
        assertEquals(new DataTable(COLUMNS, Arrays.asList(
                Arrays.asList(3.0, 10.0),
                Arrays.asList(1.0, 100.0),
                Arrays.asList(2.0, 1000.0))), dataset.getData());
    }

    @Test
    void operationsChainOnTheWorkingSet() {
        interactor.execute(threshold("x", ">", "1.5"));
        interactor.execute(sort("x", "ascending"));

        assertEquals(Arrays.asList(
                Arrays.asList(2.0, 1000.0),
                Arrays.asList(3.0, 10.0)), dataAccess.getWorkingSet().getData().getRows());
    }

    // ---- Load current data ----

    @Test
    void loadCurrentDataShowsTheWorkingSetWithNoMessage() {
        interactor.loadCurrentData();

        assertSuccess();
        assertEquals(COLUMNS, presenter.successOutput.getColumnNames());
        assertEquals(original.getRows(), presenter.successOutput.getRows());
        assertEquals("", presenter.successOutput.getMessage());
    }

    @Test
    void loadCurrentDataDoesNotChangeTheWorkingSet() {
        WorkingSet workingSet = dataAccess.getWorkingSet();

        interactor.loadCurrentData();

        assertSame(workingSet, dataAccess.getWorkingSet());
        assertEquals(original, workingSet.getData());
    }

    @Test
    void loadCurrentDataShowsTheLatestData() {
        interactor.execute(threshold("x", ">", "1.5"));
        presenter = new RecordingPresenter();
        interactor = new ApplyOperationInteractor(dataAccess, new DefaultDataOperationFactory(), presenter);

        interactor.loadCurrentData();

        assertSuccess();
        assertEquals(Arrays.asList(
                Arrays.asList(3.0, 10.0),
                Arrays.asList(2.0, 1000.0)), presenter.successOutput.getRows());
    }

    @Test
    void loadCurrentDataOfAnEmptyTableKeepsItsColumns() {
        dataAccess.saveWorkingSet(new WorkingSet(new DataTable(COLUMNS, Collections.emptyList())));

        interactor.loadCurrentData();

        assertSuccess();
        assertEquals(COLUMNS, presenter.successOutput.getColumnNames());
        assertTrue(presenter.successOutput.getRows().isEmpty());
    }

    @Test
    void loadCurrentDataWithNoWorkingSetFails() {
        ApplyOperationInteractor emptyInteractor = new ApplyOperationInteractor(
                new InMemoryWorkingSetDataAccessObject(), new DefaultDataOperationFactory(), presenter);

        emptyInteractor.loadCurrentData();

        assertFailure();
        assertEquals("No dataset loaded. Import a CSV file first.", presenter.failMessage);
    }

    // ---- Navigation ----

    @Test
    void switchToGraphViewOnlyAsksThePresenterToSwitch() {
        interactor.switchToGraphView();

        assertEquals(1, presenter.switchCount);
        assertEquals(0, presenter.successCount);
        assertEquals(0, presenter.failCount);
        assertEquals(original, dataAccess.getWorkingSet().getData());
    }

    // ---- Helpers ----

    private static ApplyOperationInputData threshold(String column, String operator, String value) {
        Map<String, String> parameters = new HashMap<>();
        parameters.put(ApplyOperationInputData.OPERATOR, operator);
        parameters.put(ApplyOperationInputData.VALUE, value);
        return new ApplyOperationInputData(OperationType.THRESHOLD_FILTER, column, parameters);
    }

    private static ApplyOperationInputData sort(String column, String direction) {
        Map<String, String> parameters = new HashMap<>();
        parameters.put(ApplyOperationInputData.DIRECTION, direction);
        return new ApplyOperationInputData(OperationType.SORT, column, parameters);
    }

    private void assertSuccess() {
        assertEquals(1, presenter.successCount, "expected exactly one success call");
        assertEquals(0, presenter.failCount, "expected no fail call, got: " + presenter.failMessage);
        assertEquals(0, presenter.switchCount, "expected no view switch");
    }

    private void assertFailure() {
        assertEquals(1, presenter.failCount, "expected exactly one fail call");
        assertEquals(0, presenter.successCount, "expected no success call");
        assertEquals(0, presenter.switchCount, "expected no view switch");
        assertNotNull(presenter.failMessage);
        assertFalse(presenter.failMessage.isEmpty());
    }

    private void assertFailureAndWorkingSetUnchanged() {
        assertFailure();
        assertEquals(original, dataAccess.getWorkingSet().getData());
    }

    private static class RecordingPresenter implements ApplyOperationOutputBoundary {
        int successCount;
        int failCount;
        int switchCount;
        ApplyOperationOutputData successOutput;
        String failMessage;

        @Override
        public void prepareSuccessView(ApplyOperationOutputData outputData) {
            successCount++;
            successOutput = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            failCount++;
            failMessage = errorMessage;
        }

        @Override
        public void prepareSwitchToGraphView() {
            switchCount++;
        }
    }
}
