package use_case.manage_layers;

public interface ManageLayersInputBoundary {
    void reorderLayer(ReorderLayersInputData inputData);
    void toggleVisibility(LayerInputData inputData);
    void deleteLayer(LayerInputData inputData);
}
