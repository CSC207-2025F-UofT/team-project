package use_case.manage_layers;

public class ReorderLayersInputData {
    private final String projectId;
    private final int fromIndex;
    private final int toIndex;

    public ReorderLayersInputData(String projectId, int fromIndex, int toIndex) {
        this.projectId = projectId;
        this.fromIndex = fromIndex;
        this.toIndex = toIndex;
    }

    public String getProjectId() { return projectId; }
    public int getFromIndex() { return fromIndex; }
    public int getToIndex() { return toIndex; }
}