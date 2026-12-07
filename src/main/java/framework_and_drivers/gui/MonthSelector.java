package framework_and_drivers.gui;

import interface_adapters.load.month_list.MonthListController;
import interface_adapters.load.month_list.MonthListViewModel;
import interface_adapters.load.month_list.MonthListViewModelListener;

import javax.swing.*;
import java.awt.*;

public class MonthSelector extends JPanel implements MonthListViewModelListener {
    private MonthListController controller;
    private final MonthListViewModel viewModel;
    private final JComboBox<String> monthSelector;

    /**
     * Constructs a selector bound to the given view model with a month label and month selector
     * @param viewModel view model providing the list of months
     */
    public MonthSelector(MonthListViewModel viewModel) {
        this.viewModel = viewModel;
        this.controller = null;
        viewModel.addListener(this);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(viewModel.getState().getBackground());
        setForeground(viewModel.getState().getForeground());

        setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

        JLabel monthInfo = new JLabel(viewModel.getState().getMonthInfoText());
        monthInfo.setForeground(viewModel.getState().getForeground());
        monthInfo.setFont(viewModel.getState().getFont());
        monthInfo.setAlignmentX(Component.LEFT_ALIGNMENT);

        monthSelector = new JComboBox<>();
        monthSelector.setPreferredSize(viewModel.getState().getSize());
        monthSelector.setMaximumSize(viewModel.getState().getSize());
        monthSelector.setAlignmentX(Component.LEFT_ALIGNMENT);

        monthSelector.addActionListener(e -> {
            String selectedMonth = (String) monthSelector.getSelectedItem();
            if (selectedMonth != null) {
                controller.accept(selectedMonth);
            }
        });

        add(monthInfo);
        add(Box.createVerticalStrut(8));
        add(monthSelector);
    }
    /**
     * Sets the controller that can handle a month selection
     * @param controller the controller used when a month is selected
     */
    public void setController(MonthListController controller) {
        this.controller = controller;
    }

    /**
     * Refreshes the panel when there is a change in the month list view model
     */
    @Override
    public void monthListChanged() {
        monthSelector.setModel(new DefaultComboBoxModel<>(viewModel.getState().getMonths()));
    }
}
