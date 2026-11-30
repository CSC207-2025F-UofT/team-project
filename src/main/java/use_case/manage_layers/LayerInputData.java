package use_case.manage_layers;

import entity.Layer;

public class LayerInputData {
    private final String projectId;
    private final Layer layer;
    public LayerInputData(String projectId, Layer layer) { this.projectId = projectId; this.layer = layer; }
    public String getProjectId() { return projectId; }
    public Layer getLayer() { return layer; }
}
