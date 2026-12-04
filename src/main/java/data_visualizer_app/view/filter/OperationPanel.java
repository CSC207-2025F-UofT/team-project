package data_visualizer_app.view.filter;

import javax.swing.JComponent;

/**
 * The inputs for one operation. To add an operation to the GUI, write a new
 * implementation; {@link FilterView} does not change.
 */
public interface OperationPanel {
    /** Returns the name shown in the list of operations. */
    String getOperationName();

    /** Returns the component containing this operation's inputs. */
    JComponent getComponent();

    /** Requests this operation on the given column, using the current inputs. */
    void apply(String column);
}
