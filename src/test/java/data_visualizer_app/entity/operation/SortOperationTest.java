package data_visualizer_app.entity.operation;

import data_visualizer_app.entity.DataTable;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SortOperationTest {

    private static final List<String> COLUMNS = Arrays.asList("x", "id");

    @Test
    void rowsWithEqualValuesKeepTheirOrder() {
        DataTable input = new DataTable(COLUMNS, Arrays.asList(
                Arrays.asList(2.0, 1.0),
                Arrays.asList(1.0, 2.0),
                Arrays.asList(2.0, 3.0),
                Arrays.asList(1.0, 4.0)));

        DataTable ascending = new SortOperation("x", SortDirection.ASCENDING).apply(input);
        DataTable descending = new SortOperation("x", SortDirection.DESCENDING).apply(input);

        assertEquals(Arrays.asList(
                Arrays.asList(1.0, 2.0),
                Arrays.asList(1.0, 4.0),
                Arrays.asList(2.0, 1.0),
                Arrays.asList(2.0, 3.0)), ascending.getRows());
        assertEquals(Arrays.asList(
                Arrays.asList(2.0, 1.0),
                Arrays.asList(2.0, 3.0),
                Arrays.asList(1.0, 2.0),
                Arrays.asList(1.0, 4.0)), descending.getRows());
    }

    @Test
    void inputTableIsNotModified() {
        DataTable input = new DataTable(COLUMNS, Arrays.asList(
                Arrays.asList(2.0, 1.0),
                Arrays.asList(1.0, 2.0)));
        DataTable copy = new DataTable(input.getColumnNames(), input.getRows());

        new SortOperation("x", SortDirection.ASCENDING).apply(input);

        assertEquals(copy, input);
    }
}
