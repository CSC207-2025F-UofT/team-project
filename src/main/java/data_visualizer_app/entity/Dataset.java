package data_visualizer_app.entity;

/**
 * The canonical form of an imported dataset. It never changes once created;
 * all edits happen on a {@link WorkingSet} copied from it.
 */
public final class Dataset {
    private final String name;
    private final DataTable data;

    public Dataset(String name, DataTable data) {
        this.name = name;
        this.data = data;
    }

    public String getName() {
        return name;
    }

    public DataTable getData() {
        return data;
    }
}
