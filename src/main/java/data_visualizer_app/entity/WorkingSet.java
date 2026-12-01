package data_visualizer_app.entity;

/**
 * The data the user is currently working on. Operations never change a
 * {@link DataTable}; instead the working set swaps in the table they return.
 */
public class WorkingSet {
    private DataTable data;

    public WorkingSet(DataTable data) {
        this.data = data;
    }

    public DataTable getData() {
        return data;
    }

    public void setData(DataTable data) {
        this.data = data;
    }
}
