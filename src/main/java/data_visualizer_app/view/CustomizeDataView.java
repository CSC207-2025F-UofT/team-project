package data_visualizer_app.view;

import data_visualizer_app.interface_adapter.customize_data.CustomizeDataController;
import data_visualizer_app.interface_adapter.customize_data.CustomizeDataState;
import data_visualizer_app.interface_adapter.customize_data.CustomizeDataViewModel;
import data_visualizer_app.interface_adapter.customize_data.CustomizeDataViewModelListener;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lets the user pick a colour and shape for each category of a column.
 * The column and category dropdowns are filled from the imported data.
 */
public class CustomizeDataView extends JPanel implements CustomizeDataViewModelListener
{
    private final CustomizeDataViewModel customizeDataViewModel;
    private CustomizeDataController customizeDataController;

    private final JComboBox<String> columnBox = new JComboBox<>();
    private final JComboBox<String> categoryBox = new JComboBox<>();
    private final JButton colourButton = new JButton("Pick colour");
    private final JComboBox<String> shapeBox = new JComboBox<>(CustomizeDataViewModel.SHAPE_OPTIONS);
    private final DefaultListModel<String> pendingListModel = new DefaultListModel<>();
    private final JLabel statusLabel = new JLabel(" ");

    private final Map<String, String> pendingColours = new LinkedHashMap<>();
    private final Map<String, String> pendingShapes = new LinkedHashMap<>();
    private Color chosenColour = Color.BLUE;

    // The options currently in the dropdowns, and a guard so filling them in code
    // is not mistaken for the user choosing a different column.
    private Map<String, List<String>> shownOptions = new LinkedHashMap<>();
    private boolean updatingDropdowns;

    public CustomizeDataView(CustomizeDataViewModel customizeDataViewModel)
    {
        this.customizeDataViewModel = customizeDataViewModel;
        this.customizeDataViewModel.addListener(this);

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        final JPanel form = new JPanel(new GridBagLayout());
        addRow(form, 0, "Category column:", columnBox);
        addRow(form, 1, "Category value:", categoryBox);
        addRow(form, 2, "Colour:", colourButton);
        addRow(form, 3, "Shape:", shapeBox);
        updateColourButton();

        final JButton addButton = new JButton("Add category");
        final JButton clearButton = new JButton("Clear");
        final JButton applyButton = new JButton("Apply");
        final JButton backButton = new JButton("Back to graph");
        final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(addButton);
        buttons.add(clearButton);
        buttons.add(applyButton);
        buttons.add(backButton);

        final JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.WEST);
        top.add(buttons, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(new JList<>(pendingListModel)), BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        columnBox.addActionListener(e -> {
            if (!updatingDropdowns)
            {
                columnChanged();
            }
        });
        colourButton.addActionListener(e -> chooseColour());
        addButton.addActionListener(e -> addCategory());
        clearButton.addActionListener(e -> clearCategories());
        applyButton.addActionListener(e -> apply());
        backButton.addActionListener(e -> {
            if (customizeDataController != null)
            {
                customizeDataController.switchToGraphView();
            }
        });

        // Each time this screen is shown, ask the use case which columns and categories the data has.
        addComponentListener(new ComponentAdapter()
        {
            @Override
            public void componentShown(ComponentEvent e)
            {
                if (customizeDataController != null)
                {
                    customizeDataController.loadCategoryOptions();
                }
            }
        });
    }

    private static void addRow(JPanel form, int row, String label, JComponent field)
    {
        final GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        labelConstraints.anchor = GridBagConstraints.WEST;
        labelConstraints.insets = new Insets(4, 0, 4, 10);
        form.add(new JLabel(label), labelConstraints);

        final GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = 1;
        fieldConstraints.gridy = row;
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        fieldConstraints.insets = new Insets(4, 0, 4, 0);
        field.setPreferredSize(new Dimension(220, field.getPreferredSize().height));
        form.add(field, fieldConstraints);
    }

    /**
     * The user chose a different category column: show its values and start a new list,
     * because styles belong to one column.
     */
    private void columnChanged()
    {
        fillCategoryBox();
        pendingColours.clear();
        pendingShapes.clear();
        refreshPendingList();
        statusLabel.setText(" ");
    }

    private void fillCategoryBox()
    {
        categoryBox.removeAllItems();
        final String column = (String) columnBox.getSelectedItem();
        if (column != null && shownOptions.containsKey(column))
        {
            for (String value : shownOptions.get(column))
            {
                categoryBox.addItem(value);
            }
        }
    }

    private void chooseColour()
    {
        final Color picked = JColorChooser.showDialog(this, "Pick a colour", chosenColour);
        if (picked != null)
        {
            chosenColour = picked;
            updateColourButton();
        }
    }

    private void updateColourButton()
    {
        colourButton.setText("Pick colour (" + toHex(chosenColour) + ")");
        colourButton.setForeground(chosenColour);
    }

    private void addCategory()
    {
        final String category = (String) categoryBox.getSelectedItem();
        if (category == null)
        {
            showError("Choose a category column first.");
            return;
        }
        final String colourHex = toHex(chosenColour);
        final String shape = (String) shapeBox.getSelectedItem();

        pendingColours.put(category, colourHex);
        pendingShapes.put(category, shape);
        refreshPendingList();
        statusLabel.setText(" ");

        // Move on to the next category, so the user can style them one after another.
        final int next = categoryBox.getSelectedIndex() + 1;
        if (next < categoryBox.getItemCount())
        {
            categoryBox.setSelectedIndex(next);
        }
    }

    private void clearCategories()
    {
        pendingColours.clear();
        pendingShapes.clear();
        refreshPendingList();
        statusLabel.setText(" ");
    }

    private void apply()
    {
        if (customizeDataController == null)
        {
            showError("Customize data is not connected yet.");
            return;
        }
        final String column = (String) columnBox.getSelectedItem();
        customizeDataController.execute(column == null ? "" : column, pendingColours, pendingShapes);
    }

    private void refreshPendingList()
    {
        pendingListModel.clear();
        for (String category : pendingColours.keySet())
        {
            pendingListModel.addElement(category + "  ->  " + pendingColours.get(category)
                    + ", " + pendingShapes.get(category));
        }
    }

    private void showError(String message)
    {
        statusLabel.setForeground(Color.RED);
        statusLabel.setText(message);
    }

    private static String toHex(Color colour)
    {
        return String.format("#%06X", colour.getRGB() & 0xFFFFFF);
    }

    @Override
    public void stateChanged()
    {
        final CustomizeDataState state = customizeDataViewModel.getState();
        if (!state.getCategoryOptions().equals(shownOptions))
        {
            showOptions(state.getCategoryOptions());
        }

        if (state.getErrorMessage() != null)
        {
            showError(state.getErrorMessage());
            return;
        }
        statusLabel.setForeground(new Color(0, 128, 0));
        statusLabel.setText(state.getStatusMessage().isEmpty() ? " " : state.getStatusMessage());
    }

    /**
     * Refills the column dropdown, keeping the chosen column if the new data still has it.
     */
    private void showOptions(Map<String, List<String>> options)
    {
        final String previousColumn = (String) columnBox.getSelectedItem();
        shownOptions = new LinkedHashMap<>(options);

        updatingDropdowns = true;
        columnBox.removeAllItems();
        for (String column : options.keySet())
        {
            columnBox.addItem(column);
        }
        if (previousColumn != null && options.containsKey(previousColumn))
        {
            columnBox.setSelectedItem(previousColumn);
        }
        updatingDropdowns = false;

        columnChanged();
    }

    public void setCustomizeDataController(CustomizeDataController controller)
    {
        this.customizeDataController = controller;
    }
}
