package view;

import interface_adapter.manage_layers.ManageLayersController;

import javax.swing.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.util.function.Supplier;

public class LayerTransferHandler extends TransferHandler {
    private final JList<String> layerList;
    private final Supplier<String> projectIdSupplier;
    private final ManageLayersController controller;

    public LayerTransferHandler(JList<String> layerList,
                                Supplier<String> projectIdSupplier,
                                ManageLayersController controller) {
        this.layerList = layerList;
        this.projectIdSupplier = projectIdSupplier;
        this.controller = controller;
    }

    @Override
    protected Transferable createTransferable(JComponent c) {
        final int index = layerList.getSelectedIndex();
        return index == -1 ? null : new StringSelection(String.valueOf(index));
    }

    @Override
    public int getSourceActions(JComponent c) {
        return MOVE;
    }

    @Override
    public boolean canImport(TransferSupport s) {
        return s.isDrop() && s.isDataFlavorSupported(DataFlavor.stringFlavor);
    }

    @Override
    public boolean importData(TransferSupport s) {
        if (!canImport(s)) {
            return false;
        }
        try {
            final int from = Integer.parseInt(
                    (String) s.getTransferable().getTransferData(DataFlavor.stringFlavor));
            int to = ((JList.DropLocation) s.getDropLocation()).getIndex();
            if (to > from) {
                to--;
            }
            controller.reorderLayer(projectIdSupplier.get(), from, to);
            return true;
        }
        catch (Exception e) {
            return false;
        }
    }
}