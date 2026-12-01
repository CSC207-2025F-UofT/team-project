package data_visualizer_app.view.filter;

import data_visualizer_app.interface_adapter.filter.FilterController;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.util.List;

public class SortPanel implements OperationPanel {
    private final FilterController controller;
    private final JPanel panel = new JPanel();
    private final JComboBox<String> directionBox;

    public SortPanel(FilterController controller, List<String> directions) {
        this.controller = controller;
        this.directionBox = new JComboBox<>(directions.toArray(new String[0]));
        directionBox.setName("direction");

        panel.add(new JLabel("Order"));
        panel.add(directionBox);
    }

    @Override
    public String getOperationName() {
        return "Sort";
    }

    @Override
    public JComponent getComponent() {
        return panel;
    }

    @Override
    public void apply(String column) {
        controller.sort(column, (String) directionBox.getSelectedItem());
    }
}
