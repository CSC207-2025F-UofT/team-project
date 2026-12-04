package data_visualizer_app;

import data_visualizer_app.data_access.InMemoryWorkingSetDataAccessObject;
import data_visualizer_app.entity.DataTable;
import data_visualizer_app.entity.WorkingSet;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.util.Arrays;

/**
 * Runs the filter view on its own with sample data. Delete once the view is part of {@link AppBuilder}.
 */
public class FilterDemo {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(FilterDemo::showWindow);
    }

    private static void showWindow() {
        final DataTable sampleData = new DataTable(Arrays.asList("x", "y", "z"), Arrays.asList(
                Arrays.asList(3.0, 10.0, -1.0),
                Arrays.asList(1.0, 100.0, 0.0),
                Arrays.asList(2.0, 1000.0, 1.0),
                Arrays.asList(5.0, 0.5, 2.0)));
        final InMemoryWorkingSetDataAccessObject dataAccessObject = new InMemoryWorkingSetDataAccessObject();
        dataAccessObject.saveWorkingSet(new WorkingSet(sampleData));

        final JFrame frame = new JFrame("Filter demo");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(new FilterViewBuilder(dataAccessObject).build());
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
