package data_visualizer_app.entity;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DataTableTest {

    @Test
    void changingSourceListsDoesNotChangeTable() {
        List<String> columns = new ArrayList<>(Arrays.asList("x", "y"));
        List<Double> row = new ArrayList<>(Arrays.asList(1.0, 2.0));
        List<List<Double>> rows = new ArrayList<>();
        rows.add(row);

        DataTable table = new DataTable(columns, rows);
        columns.add("z");
        row.set(0, 99.0);
        rows.clear();

        assertEquals(Arrays.asList("x", "y"), table.getColumnNames());
        assertEquals(Arrays.asList(Arrays.asList(1.0, 2.0)), table.getRows());
    }

    @Test
    void returnedListsCannotBeModified() {
        DataTable table = new DataTable(Arrays.asList("x"), Arrays.asList(Arrays.asList(1.0)));

        assertThrows(UnsupportedOperationException.class, () -> table.getColumnNames().add("y"));
        assertThrows(UnsupportedOperationException.class, () -> table.getRows().clear());
        assertThrows(UnsupportedOperationException.class, () -> table.getRows().get(0).set(0, 5.0));
    }

    @Test
    void rowWithWrongNumberOfValuesIsRejected() {
        assertThrows(IllegalArgumentException.class, () ->
                new DataTable(Arrays.asList("x", "y"), Arrays.asList(Arrays.asList(1.0))));
    }

    @Test
    void indexOfReturnsColumnPosition() {
        DataTable table = new DataTable(Arrays.asList("x", "y"), new ArrayList<>());

        assertEquals(1, table.indexOf("y"));
    }

    @Test
    void indexOfMissingColumnThrows() {
        DataTable table = new DataTable(Arrays.asList("x", "y"), new ArrayList<>());

        InvalidOperationException e = assertThrows(InvalidOperationException.class, () -> table.indexOf("q"));
        assertEquals("Column 'q' does not exist.", e.getMessage());
    }
}
