package use_case.manage_layers;

import entity.Layer;

public class ReorderLayersInputData {
    private final String projectId;
    private final Layer layer;
    private final int toIndex;
    public ReorderLayersInputData(String projectId, Layer layer, int toIndex) {
        this.projectId = projectId; this.layer = layer; this.toIndex = toIndex;
    }
    public String getProjectId() { return projectId; }
    public Layer getLayer() { return layer; }
    public int getToIndex() { return toIndex; }
}
