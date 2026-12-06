package data_visualizer_app.view.filter;

import data_visualizer_app.interface_adapter.filter.FilterController;
import data_visualizer_app.interface_adapter.filter.FilterState;
import data_visualizer_app.interface_adapter.filter.FilterViewModel;
import data_visualizer_app.interface_adapter.filter.FilterViewModelListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.List;

/**
 * Shows the working set and lets the user apply operations to it.
 */
public class FilterView extends JPanel implements FilterViewModelListener {
    private static final int PADDING = 10;
    private static final Color ERROR_COLOR = new Color(180, 0, 0);

    private final FilterViewModel viewModel;
    private final FilterController controller;
    private final List<OperationPanel> operationPanels;

    private final JTable table = new JTable();
    private final JComboBox<String> operationBox = new JComboBox<>();
    private final JComboBox<String> columnBox = new JComboBox<>();
    private final CardLayout inputLayout = new CardLayout();
    private final JPanel inputPanel = new JPanel(inputLayout);
    private final JButton applyButton = new JButton("Apply");
    private final JButton backButton = new JButton("Back to graph");
    private final JLabel rowCountLabel = new JLabel();
    private final JLabel messageLabel = new JLabel();

    public FilterView(FilterViewModel viewModel, FilterController controller, List<OperationPanel> operationPanels) {
        this.viewModel = viewModel;
        this.controller = controller;
        this.operationPanels = operationPanels;

        nameComponents();
        addOperations();
        layOutComponents();

        operationBox.addActionListener(event -> showSelectedInputs());
        applyButton.addActionListener(event -> applySelectedOperation());
        backButton.addActionListener(event -> controller.switchToGraphView());
        viewModel.addListener(this);
        stateChanged();

        // Each time this screen is shown, ask the use case for the current data,
        // since another screen (such as import) may have changed it.
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent event) {
                controller.loadCurrentData();
            }
        });
    }

    @Override
    public void stateChanged() {
        final FilterState state = viewModel.getState();
        showTable(state);
        showColumns(state.getColumnNames());
        showMessage(state);
        applyButton.setEnabled(!state.getColumnNames().isEmpty());
    }

    private void nameComponents() {
        table.setName("table");
        operationBox.setName("operation");
        columnBox.setName("column");
        applyButton.setName("apply");
        backButton.setName("back");
        rowCountLabel.setName("rowCount");
        messageLabel.setName("message");
    }

    private void addOperations() {
        for (OperationPanel panel : operationPanels) {
            operationBox.addItem(panel.getOperationName());
            inputPanel.add(panel.getComponent(), panel.getOperationName());
        }
    }

    private void layOutComponents() {
        final JPanel controls = new JPanel();
        controls.add(new JLabel("Operation"));
        controls.add(operationBox);
        controls.add(new JLabel("Column"));
        controls.add(columnBox);
        controls.add(inputPanel);
        controls.add(applyButton);
        controls.add(backButton);

        final JPanel status = new JPanel(new BorderLayout(PADDING, 0));
        status.add(messageLabel, BorderLayout.CENTER);
        status.add(rowCountLabel, BorderLayout.EAST);

        setLayout(new BorderLayout(PADDING, PADDING));
        setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        add(controls, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
    }

    private void showSelectedInputs() {
        inputLayout.show(inputPanel, (String) operationBox.getSelectedItem());
    }

    private void applySelectedOperation() {
        final OperationPanel selected = operationPanels.get(operationBox.getSelectedIndex());
        selected.apply((String) columnBox.getSelectedItem());
    }

    private void showTable(FilterState state) {
        final DefaultTableModel model = new DefaultTableModel(state.getColumnNames().toArray(), 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (List<Double> row : state.getRows()) {
            model.addRow(row.toArray());
        }
        table.setModel(model);
        rowCountLabel.setText("Rows: " + state.getRows().size());
    }

    private void showColumns(List<String> columnNames) {
        final Object previous = columnBox.getSelectedItem();
        columnBox.removeAllItems();
        for (String columnName : columnNames) {
            columnBox.addItem(columnName);
        }
        // A combo box ignores items it does not contain, so a missing column leaves the first one selected.
        columnBox.setSelectedItem(previous == null ? columnBox.getSelectedItem() : previous);
    }

    private void showMessage(FilterState state) {
        messageLabel.setText(state.getMessage());
        if (state.isSuccess()) {
            messageLabel.setForeground(getForeground());
        } else {
            messageLabel.setForeground(ERROR_COLOR);
        }
    }
}
