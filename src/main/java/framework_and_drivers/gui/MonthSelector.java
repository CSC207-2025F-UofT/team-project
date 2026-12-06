package framework_and_drivers.GUI;

import interface_adapters.load.month_list.MonthListController;
import interface_adapters.load.month_list.MonthListViewModel;
import interface_adapters.load.month_list.MonthListViewModelListener;

import javax.swing.*;
import java.awt.*;

/**
 * A panel that lets the user select a month from a list of available months
 */
public class MonthSelector extends JPanel implements MonthListViewModelListener{
    private MonthListController controller;
    private final MonthListViewModel viewModel;
    private final JComboBox<String> monthSelector;

    /**
     * Constructs a selector bound to the given view model with a month label and month selector
     * @param viewModel view model providing the list of months
     */
    public MonthSelector(MonthListViewModel viewModel){
        this.viewModel = viewModel;
        this.controller = null;
        viewModel.addListener(this);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(new Color(45, 52, 54));

        setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

        JLabel monthInfo = new JLabel("Select a month:");
        monthInfo.setForeground(new Color(245, 245, 245));
        monthInfo.setFont(new Font("SansSerif", Font.BOLD, 13));
        monthInfo.setAlignmentX(Component.LEFT_ALIGNMENT);

        monthSelector = new JComboBox<>();
        monthSelector.setPreferredSize(new Dimension(210, 32));
        monthSelector.setMaximumSize(new Dimension(210, 32));
        monthSelector.setAlignmentX(Component.LEFT_ALIGNMENT);

        monthSelector.addActionListener(e -> {
            String selectedMonth = (String) monthSelector.getSelectedItem();
            if (selectedMonth != null){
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
    public void setController(MonthListController controller){
        this.controller = controller;
    }

    /**
     * Refreshes the panel when there is a change in the month list view model
     */
    @Override
    public void monthListChanged() {
        monthSelector.setModel(new DefaultComboBoxModel<>(ViewModel.getState().getMonths()));
    }
}
