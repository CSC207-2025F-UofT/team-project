package data_visualizer_app.view.filter;

import data_visualizer_app.interface_adapter.filter.FilterController;

import javax.swing.JComponent;
import javax.swing.JPanel;

/** The log transform has no inputs, so its panel is empty. */
public class LogPanel implements OperationPanel {
    private final FilterController controller;
    private final JPanel panel = new JPanel();

    public LogPanel(FilterController controller) {
        this.controller = controller;
    }

    @Override
    public String getOperationName() {
        return "Log transform";
    }

    @Override
    public JComponent getComponent() {
        return panel;
    }

    @Override
    public void apply(String column) {
        controller.logTransform(column);
    }
}
