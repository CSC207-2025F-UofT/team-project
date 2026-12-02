package use_case.manage_layers;

public class LayerInputData {
    private final String projectId;
    private final int layerIndex;

    public LayerInputData(String projectId, int layerIndex) {
        this.projectId = projectId;
        this.layerIndex = layerIndex;
    }

    public String getProjectId() { return projectId; }
    public int getLayerIndex() { return layerIndex; }
}