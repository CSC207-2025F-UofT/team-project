
package view;

import entity.Canvas;
import entity.Layer;
import interface_adapter.manage_layers.ManageLayersController;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.util.List;

public class ManageLayersPanel extends JPanel {

    private final Canvas canvas;
    private final ManageLayersController controller;

    private final DefaultListModel<Layer> layerModel =
            new DefaultListModel<>();

    private final JList<Layer> layerList =
            new JList<>(layerModel);

    private final JButton visibilityButton =
            new JButton("Toggle Visibility");

    public ManageLayersPanel(
            Canvas canvas,
            ManageLayersController controller
    ) {
        this.canvas = canvas;
        this.controller = controller;

        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createTitledBorder("Layers"));

        layerList.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        // Display layer names and visibility.
        layerList.setCellRenderer((list, layer, index,
                                   isSelected, cellHasFocus) -> {

            String visibility =
                    layer.isVisible() ? "Visible" : "Hidden";

            JLabel label = new JLabel(
                    layer.getName() + " (" + visibility + ")"
            );

            label.setOpaque(true);
            label.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

            if (isSelected) {
                label.setBackground(list.getSelectionBackground());
                label.setForeground(list.getSelectionForeground());
            } else {
                label.setBackground(list.getBackground());
                label.setForeground(list.getForeground());
            }

            return label;
        });

        // Enable drag-and-drop reordering.
        layerList.setDragEnabled(true);
        layerList.setDropMode(DropMode.INSERT);
        layerList.setTransferHandler(new LayerTransferHandler());

        add(new JScrollPane(layerList), BorderLayout.CENTER);
        add(visibilityButton, BorderLayout.SOUTH);

        visibilityButton.addActionListener(
                e -> toggleSelectedVisibility()
        );

        refreshLayers();
    }

    private void refreshLayers() {
        int selectedIndex = layerList.getSelectedIndex();

        layerModel.clear();

        List<Layer> layers = controller.getLayers(canvas);

        for (Layer layer : layers) {
            layerModel.addElement(layer);
        }

        if (selectedIndex >= 0 &&
                selectedIndex < layerModel.size()) {
            layerList.setSelectedIndex(selectedIndex);
        }
    }

    private void toggleSelectedVisibility() {
        int selectedIndex = layerList.getSelectedIndex();

        if (selectedIndex == -1) {
            return;
        }

        Layer selectedLayer = layerModel.get(selectedIndex);

        controller.toggleVisibility(selectedLayer);

        layerList.repaint();
    }

    private class LayerTransferHandler extends TransferHandler {

        @Override
        protected Transferable createTransferable(
                JComponent component
        ) {
            int selectedIndex = layerList.getSelectedIndex();

            if (selectedIndex == -1) {
                return null;
            }

            return new StringSelection(
                    String.valueOf(selectedIndex)
            );
        }

        @Override
        public int getSourceActions(JComponent component) {
            return MOVE;
        }

        @Override
        public boolean canImport(TransferSupport support) {
            return support.isDataFlavorSupported(
                    DataFlavor.stringFlavor
            ) && support.isDrop();
        }

        @Override
        public boolean importData(TransferSupport support) {
            if (!canImport(support)) {
                return false;
            }

            try {
                int fromIndex = Integer.parseInt(
                        (String) support.getTransferable()
                                .getTransferData(DataFlavor.stringFlavor)
                );

                JList.DropLocation dropLocation =
                        (JList.DropLocation) support.getDropLocation();

                int toIndex = dropLocation.getIndex();

                if (toIndex > fromIndex) {
                    toIndex--;
                }

                if (toIndex < 0 ||
                        toIndex >= layerModel.size() ||
                        fromIndex == toIndex) {
                    return false;
                }

                controller.reorderLayers(
                        canvas,
                        fromIndex,
                        toIndex
                );

                refreshLayers();
                layerList.setSelectedIndex(toIndex);

                return true;

            } catch (Exception exception) {
                return false;
            }
        }
    }
}
