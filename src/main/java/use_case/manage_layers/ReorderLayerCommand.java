package use_case.manage_layers;

import entity.Canvas;

public class ReorderLayerCommand implements Command {
    private final Canvas canvas;
    private final int fromIndex, toIndex;
    public ReorderLayerCommand(Canvas canvas, int fromIndex, int toIndex) {
        this.canvas = canvas; this.fromIndex = fromIndex; this.toIndex = toIndex;
    }
    @Override public void execute() { canvas.moveLayer(fromIndex, toIndex); }
    @Override public void undo()    { canvas.moveLayer(toIndex, fromIndex); }
}