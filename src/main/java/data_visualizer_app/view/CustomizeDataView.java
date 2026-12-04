package data_visualizer_app.view;

import data_visualizer_app.interface_adapter.customize_data.CustomizeDataController;
import data_visualizer_app.interface_adapter.customize_data.CustomizeDataState;
import data_visualizer_app.interface_adapter.customize_data.CustomizeDataViewModel;
import data_visualizer_app.interface_adapter.customize_data.CustomizeDataViewModelListener;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Lets the user pick a colour and shape for each category of a column.
 */
public class CustomizeDataView extends JPanel implements CustomizeDataViewModelListener
{
    private final CustomizeDataViewModel customizeDataViewModel;
    private CustomizeDataController customizeDataController;

    private final JTextField columnField = new JTextField(15);
    private final JTextField categoryField = new JTextField(15);
    private final JButton colourButton = new JButton("Pick colour");
    private final JComboBox<String> shapeBox = new JComboBox<>(CustomizeDataViewModel.SHAPE_OPTIONS);
    private final DefaultListModel<String> pendingListModel = new DefaultListModel<>();
    private final JLabel statusLabel = new JLabel(" ");

    private final Map<String, String> pendingColours = new LinkedHashMap<>();
    private final Map<String, String> pendingShapes = new LinkedHashMap<>();
    private Color chosenColour = Color.BLUE;

    public CustomizeDataView(CustomizeDataViewModel customizeDataViewModel)
    {
        this.customizeDataViewModel = customizeDataViewModel;
        this.customizeDataViewModel.addListener(this);

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        final JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Category column:"));
        form.add(columnField);
        form.add(new JLabel("Category value:"));
        form.add(categoryField);
        form.add(new JLabel("Colour:"));
        form.add(colourButton);
        form.add(new JLabel("Shape:"));
        form.add(shapeBox);
        updateColourButton();

        final JButton addButton = new JButton("Add category");
        final JButton clearButton = new JButton("Clear");
        final JButton applyButton = new JButton("Apply");
        final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(addButton);
        buttons.add(clearButton);
        buttons.add(applyButton);
        final JButton backButton = new JButton("Back to graph");
        buttons.add(backButton);
        backButton.addActionListener(e -> {
            if (customizeDataController != null)
            {
                customizeDataController.switchToGraphView();
            }
        });

        final JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(new JList<>(pendingListModel)), BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        colourButton.addActionListener(e -> chooseColour());
        addButton.addActionListener(e -> addCategory());
        clearButton.addActionListener(e -> clearCategories());
        applyButton.addActionListener(e -> apply());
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
        colourButton.setText(toHex(chosenColour));
        colourButton.setForeground(chosenColour);
    }

    private void addCategory()
    {
        final String category = categoryField.getText().trim();
        if (category.isEmpty())
        {
            showError("Type a category value first.");
            return;
        }
        final String colourHex = toHex(chosenColour);
        final String shape = (String) shapeBox.getSelectedItem();

        pendingColours.put(category, colourHex);
        pendingShapes.put(category, shape);
        refreshPendingList();
        categoryField.setText("");
        statusLabel.setText(" ");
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
        customizeDataController.execute(columnField.getText().trim(), pendingColours, pendingShapes);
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
        if (state.getErrorMessage() != null)
        {
            showError(state.getErrorMessage());
            return;
        }
        statusLabel.setForeground(new Color(0, 128, 0));
        statusLabel.setText("Applied styles to " + state.getColourByCategory().size()
                + " categories in column \"" + state.getColumnName() + "\".");
    }

    public void setCustomizeDataController(CustomizeDataController controller)
    {
        this.customizeDataController = controller;
    }
}
