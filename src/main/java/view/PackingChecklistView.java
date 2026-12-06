package view;

import entity.PackingItem;
import interface_adapter.packing_checklist.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;
import java.util.function.Supplier;

public class PackingChecklistView extends JPanel
        implements PropertyChangeListener {

    private static final Color PURPLE = new Color(105, 91, 190);
    private static final Color BACKGROUND =
            new Color(248, 249, 253);

    private final CreatePackingItemController createController;
    private final GetPackingItemsController getController;
    private final UpdatePackingItemController updateController;
    private final DeletePackingItemController deleteController;

    private final PackingChecklistViewModel viewModel;
    private final Supplier<String> userIdSupplier;

    private String tripId;

    private final JTextField nameField = new JTextField(18);
    private final JSpinner quantitySpinner =
            new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));

    private final JPanel itemsPanel = new JPanel();
    private final JLabel statusLabel = new JLabel(" ");

    public PackingChecklistView(
            CreatePackingItemController createController,
            GetPackingItemsController getController,
            UpdatePackingItemController updateController,
            DeletePackingItemController deleteController,
            PackingChecklistViewModel viewModel,
            Supplier<String> userIdSupplier,
            String initialTripId) {

        this.createController = createController;
        this.getController = getController;
        this.updateController = updateController;
        this.deleteController = deleteController;
        this.viewModel = viewModel;
        this.userIdSupplier = userIdSupplier;
        this.tripId = initialTripId;

        viewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout(0, 15));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("Packing Checklist");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshItems());

        header.add(title, BorderLayout.WEST);
        header.add(refreshButton, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel addForm = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addForm.setBackground(Color.WHITE);
        addForm.setBorder(new EmptyBorder(12, 12, 12, 12));


        JButton addButton = new JButton("Add Item");

        addButton.setBackground(PURPLE);
        addButton.setForeground(Color.BLACK);
        addButton.setOpaque(true);
        addButton.setContentAreaFilled(true);
        addButton.setFocusPainted(false);
        addButton.setBorderPainted(true);


        addForm.add(new JLabel("Item:"));
        addForm.add(nameField);
        addForm.add(new JLabel("Quantity:"));
        addForm.add(quantitySpinner);
        addForm.add(addButton);

        itemsPanel.setLayout(
                new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        itemsPanel.setBackground(BACKGROUND);

        JScrollPane scrollPane = new JScrollPane(itemsPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        JPanel center = new JPanel(new BorderLayout(0, 15));
        center.setOpaque(false);
        center.add(addForm, BorderLayout.NORTH);
        center.add(scrollPane, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);

        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addItem());

        if (tripId != null) {
            refreshItems();
        }
    }

    public void setTripId(String tripId) {
        this.tripId = tripId;
        itemsPanel.removeAll();
        itemsPanel.revalidate();
        itemsPanel.repaint();

        if (tripId == null || tripId.trim().isEmpty()) {
            statusLabel.setText("Select a trip first.");
        } else {
            refreshItems();
        }
    }

    public void refreshItems() {
        String userId = userIdSupplier.get();

        if (userId == null || userId.trim().isEmpty()) {
            itemsPanel.removeAll();
            itemsPanel.revalidate();
            itemsPanel.repaint();
            showError("Please log in first.");
            return;
        }

        if (tripId == null || tripId.trim().isEmpty()) {
            itemsPanel.removeAll();
            itemsPanel.revalidate();
            itemsPanel.repaint();
            showError("Please select a trip.");
            return;
        }

        getController.execute(userId, tripId);
    }

    private void addItem() {
        String userId = userIdSupplier.get();

        if (userId == null || userId.trim().isEmpty()
                || tripId == null || tripId.trim().isEmpty()) {
            showError("Please select a trip and log in.");
            return;
        }

        String name = nameField.getText();
        int quantity = (Integer) quantitySpinner.getValue();

        createController.execute(
                userId, tripId, name, quantity);

        if (!viewModel.getError().isEmpty()) {
            showError(viewModel.getError());
            return;
        }

        nameField.setText("");
        quantitySpinner.setValue(1);
        refreshItems();
    }

    private void editItem(PackingItem item) {
        JTextField editName =
                new JTextField(item.getName(), 20);

        JSpinner editQuantity = new JSpinner(
                new SpinnerNumberModel(
                        item.getQuantity(), 1, 999, 1));

        JPanel form = new JPanel(new GridLayout(2, 2, 10, 10));
        form.add(new JLabel("Item name:"));
        form.add(editName);
        form.add(new JLabel("Quantity:"));
        form.add(editQuantity);

        int choice = JOptionPane.showConfirmDialog(
                this, form, "Edit Packing Item",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        String userId = userIdSupplier.get();

        if (userId == null || userId.trim().isEmpty()) {
            showError("Please log in first.");
            return;
        }

        updateController.execute(
                userId,
                item.getItemId(),
                editName.getText(),
                (Integer) editQuantity.getValue());

        if (!viewModel.getError().isEmpty()) {
            showError(viewModel.getError());
            return;
        }

        refreshItems();
    }

    private void deleteItem(PackingItem item) {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Delete " + item.getName() + "?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        String userId = userIdSupplier.get();

        if (userId == null || userId.trim().isEmpty()) {
            showError("Please log in first.");
            return;
        }

        deleteController.execute(userId, item.getItemId());

        if (!viewModel.getError().isEmpty()) {
            showError(viewModel.getError());
            return;
        }

        refreshItems();
    }

    private JPanel createItemCard(PackingItem item) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(225, 228, 238)),
                new EmptyBorder(15, 18, 15, 18)
        ));

        card.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 75));

        JLabel nameLabel = new JLabel(item.getName());
        nameLabel.setFont(
                new Font("SansSerif", Font.BOLD, 16));
        nameLabel.setForeground(PURPLE);

        JLabel quantityLabel = new JLabel(
                "Quantity: " + item.getQuantity());
        quantityLabel.setForeground(Color.GRAY);

        JPanel information = new JPanel();
        information.setLayout(
                new BoxLayout(information, BoxLayout.Y_AXIS));
        information.setOpaque(false);
        information.add(nameLabel);
        information.add(Box.createVerticalStrut(5));
        information.add(quantityLabel);

        JButton editButton = new JButton("Edit");
        editButton.addActionListener(e -> editItem(item));

        JButton deleteButton = new JButton("Delete");
        deleteButton.setForeground(new Color(180, 50, 60));
        deleteButton.addActionListener(e -> deleteItem(item));

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.RIGHT));
        buttons.setOpaque(false);
        buttons.add(editButton);
        buttons.add(deleteButton);

        card.add(information, BorderLayout.CENTER);
        card.add(buttons, BorderLayout.EAST);

        return card;
    }

    private void updateItems() {
        itemsPanel.removeAll();

        if (!viewModel.getError().isEmpty()) {
            showError(viewModel.getError());
        } else {
            statusLabel.setText(" ");

            List<PackingItem> items = viewModel.getItems();

            if (items.isEmpty()) {
                JLabel emptyLabel = new JLabel(
                        "No packing items yet. Add your first item!");
                emptyLabel.setForeground(Color.GRAY);
                itemsPanel.add(emptyLabel);
            } else {
                for (PackingItem item : items) {
                    itemsPanel.add(createItemCard(item));
                    itemsPanel.add(Box.createVerticalStrut(10));
                }
            }
        }

        itemsPanel.revalidate();
        itemsPanel.repaint();
    }

    private void showError(String message) {
        statusLabel.setForeground(Color.RED);
        statusLabel.setText(message);
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        if (SwingUtilities.isEventDispatchThread()) {
            updateItems();
        } else {
            SwingUtilities.invokeLater(this::updateItems);
        }
    }
}
