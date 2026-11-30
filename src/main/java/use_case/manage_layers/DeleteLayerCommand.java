package use_case.manage_layers;

import entity.Layer;
import Command;
import entity.Canvas;

public class DeleteLayerCommand implements Command {
    private final Canvas canvas;
    private final Layer layer;
    private int index;

    public DeleteLayerCommand(Canvas canvas, Layer layer) {
        this.canvas = canvas;
        this.layer = layer;
    }

    @Override
    public void execute() {
        index = canvas.getLayers().indexOf(layer);
        canvas.removeLayer(layer);
    }

    @Override
    public void undo() {
        canvas.addLayer(layer);                                  // appended at the end
        canvas.moveLayer(canvas.getLayers().size() - 1, index);  // move back to its old spot
    }
}
