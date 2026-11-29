package view;

import entity.EventType;
import interface_adapter.dashboard.DashboardState;
import interface_adapter.dashboard.DashboardViewModel;
import interface_adapter.dashboard.DashboardViewModelListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class DashboardView extends JPanel implements DashboardViewModelListener {
    private final DashboardViewModel dashboardViewModel;
    private final JPanel cardGrid = new JPanel(new GridLayout(0, 2, 12, 12));
    private final JButton addItemButton = new JButton("Add Item");
    private Consumer<DashboardState.PantryRow> openEditItemDialog;
    private BiConsumer<String, EventType> markItemAction;
    private Consumer<String> deleteItemAction;

    public DashboardView(DashboardViewModel dashboardViewModel) {
        this.dashboardViewModel = dashboardViewModel;

        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        final JPanel heading = new JPanel(new FlowLayout(FlowLayout.LEFT));
        heading.add(new JLabel("In-Pantry"));
        heading.add(addItemButton);
        addItemButton.setEnabled(false);
        add(heading, BorderLayout.NORTH);

        final JPanel scrollContent = new JPanel(new BorderLayout());
        scrollContent.add(cardGrid, BorderLayout.NORTH);
        add(new JScrollPane(scrollContent), BorderLayout.CENTER);

        dashboardViewModel.addListener(this);
        stateChanged();
    }

    public void setAddItemAction(Runnable openAddItemDialog) {
        addItemButton.addActionListener(event -> openAddItemDialog.run());
        addItemButton.setEnabled(true);
    }

    public void setEditItemAction(Consumer<DashboardState.PantryRow> openEditItemDialog) {
        this.openEditItemDialog = openEditItemDialog;
        stateChanged();
    }

    public void setMarkItemAction(BiConsumer<String, EventType> markItemAction) {
        this.markItemAction = markItemAction;
        stateChanged();
    }

    public void showMarkItemError(String errorMessage) {
        JOptionPane.showMessageDialog(
                this, errorMessage, "Could Not Update Pantry", JOptionPane.ERROR_MESSAGE);
    }

    public void setDeleteItemAction(Consumer<String> deleteItemAction) {
        this.deleteItemAction = deleteItemAction;
        stateChanged();
    }

    public void showDeleteItemSuccess() {
        showSuccessPopup("Item successfully deleted.");
    }

    public void showMarkItemSuccess(EventType eventType) {
        showSuccessPopup("<html>Item successfully removed from pantry.<br>"
                + "REMOVAL REASON: " + eventType.name() + "</html>");
    }

    private void showSuccessPopup(String messageText) {
        final Color darkGreen = new Color(20, 100, 55);
        final Color lightGreen = new Color(232, 247, 237);
        final Color borderGreen = new Color(105, 173, 126);

        final JLabel checkmark = new JLabel("\u2713");
        checkmark.setForeground(darkGreen);
        checkmark.setFont(checkmark.getFont().deriveFont(Font.BOLD, 26f));

        final JLabel message = new JLabel(messageText);
        message.setForeground(darkGreen);

        final JPanel messagePanel = new JPanel(new BorderLayout(10, 0));
        messagePanel.setBackground(lightGreen);
        messagePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderGreen),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        messagePanel.add(checkmark, BorderLayout.WEST);
        messagePanel.add(message, BorderLayout.CENTER);

        final JButton okButton = new JButton("OK");

        final JOptionPane popup = new JOptionPane(
                messagePanel,
                JOptionPane.INFORMATION_MESSAGE,
                JOptionPane.DEFAULT_OPTION,
                null,
                new Object[] {okButton});

        final JDialog dialog = popup.createDialog(this, "Success");
        okButton.addActionListener(event -> dialog.dispose());
        dialog.getRootPane().setDefaultButton(okButton);
        dialog.setVisible(true);
    }

    public void showDeleteItemError(String errorMessage) {
        JOptionPane.showMessageDialog(
                this, errorMessage, "Could Not Delete Item", JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public void stateChanged() {
        final List<DashboardState.PantryRow> rows =
                dashboardViewModel.getState().getPantryRows();
        cardGrid.removeAll();

        if (rows.isEmpty()) {
            cardGrid.add(new JLabel("Your pantry is empty."));
        } else {
            for (DashboardState.PantryRow row : rows) {
                cardGrid.add(createItemCard(row));
            }

            if (rows.size() % 2 != 0) {
                cardGrid.add(new JPanel());
            }
        }

        cardGrid.revalidate();
        cardGrid.repaint();
    }

    private JPanel createItemCard(DashboardState.PantryRow row) {
        final JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEtchedBorder(),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));

        final JPanel details = new JPanel(new BorderLayout(8, 4));
        details.add(new JLabel(row.getName()), BorderLayout.CENTER);
        details.add(new JLabel(row.getQuantityText()), BorderLayout.EAST);
        details.add(new JLabel(row.getExpiryText()), BorderLayout.SOUTH);
        card.add(details, BorderLayout.NORTH);

        final JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        final JButton editButton = new JButton("Edit");
        editButton.setEnabled(openEditItemDialog != null);
        if (openEditItemDialog != null) {
            editButton.addActionListener(event -> openEditItemDialog.accept(row));
        }
        actions.add(editButton);
        actions.add(createMarkItemButton("Used", row.getItemId(), EventType.USED));
        actions.add(createMarkItemButton("Discarded", row.getItemId(), EventType.DISCARDED));
        final JButton deleteButton = new JButton("Delete");
        final Consumer<String> deleteAction = deleteItemAction;
        deleteButton.setEnabled(deleteAction != null);

        if (deleteAction != null) {
            deleteButton.addActionListener(event -> deleteAction.accept(row.getItemId()));
        }

        actions.add(deleteButton);
        card.add(actions, BorderLayout.SOUTH);

        return card;
    }

    private JButton createMarkItemButton(String label, String itemId, EventType eventType) {
        final JButton button = new JButton(label);
        final BiConsumer<String, EventType> action = markItemAction;
        button.setEnabled(action != null);

        if (action != null) {
            button.addActionListener(event -> action.accept(itemId, eventType));
        }

        return button;
    }
}
