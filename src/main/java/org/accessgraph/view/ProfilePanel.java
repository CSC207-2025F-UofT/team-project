package org.accessgraph.view;

import org.accessgraph.interface_adapter.manage_profile.ManageProfileController;
import org.accessgraph.interface_adapter.manage_profile.ManageProfileState;
import org.accessgraph.interface_adapter.manage_profile.ManageProfileViewModel;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;

/** Lets the passenger choose and save their accessibility needs, and explains what they mean for routes. */
public final class ProfilePanel extends JPanel {
    private final JCheckBox wheelchair = new Switch("I use a wheelchair (elevators and ramps only)");
    private final JCheckBox stairs = new Switch("Stairs are OK");
    private final JCheckBox escalators = new Switch("Escalators are OK");
    private final JComboBox<Integer> transfers = GlassCombo.compact(new JComboBox<>());
    private final JTextArea message = Ui.prose();
    private final Card status = new Card();
    private String shown = "";

    /** @param maxTransfersLimit the largest transfer limit offered in the drop-down */
    public ProfilePanel(ManageProfileController controller, ManageProfileViewModel viewModel,
                        int maxTransfersLimit) {
        super(new BorderLayout());
        setOpaque(false);
        for (int limit = 0; limit <= maxTransfersLimit; limit++) {
            transfers.addItem(limit);
        }
        wheelchair.addActionListener(event -> matchWheelchair());
        GlassButton save = new GlassButton("Save profile", GlassButton.Kind.TINT);
        save.addActionListener(event -> controller.save(wheelchair.isSelected(), stairs.isSelected(),
                escalators.isSelected(), (Integer) transfers.getSelectedItem()));

        Card needs = new Card();
        needs.add(wheelchair);
        needs.add(Ui.hairline());
        needs.add(stairs);
        needs.add(Ui.hairline());
        needs.add(escalators);

        JLabel limit = Ui.label("Maximum transfers", 14, false);
        limit.setLabelFor(transfers);
        JPanel limitRow = new JPanel(new BorderLayout(8, 0));
        limitRow.setOpaque(false);
        limitRow.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 6));
        limitRow.add(limit, BorderLayout.CENTER);
        limitRow.add(transfers, BorderLayout.EAST);
        Card limits = new Card();
        limits.add(limitRow);

        message.getAccessibleContext().setAccessibleName("Profile status");
        status.add(message);

        Stack content = new Stack(14, 18, 16, 22, 16);
        content.add(Ui.title("Your accessibility profile"));
        content.add(needs);
        content.add(limits);
        content.add(save);
        content.add(status);
        add(Ui.scroll(content), BorderLayout.CENTER);

        viewModel.addPropertyChangeListener(event -> show(viewModel.getState()));
        show(viewModel.getState());
    }

    private void show(ManageProfileState state) {
        wheelchair.setSelected(state.isWheelchairRequired());
        stairs.setSelected(state.isStairsAllowed());
        escalators.setSelected(state.isEscalatorsAllowed());
        transfers.setSelectedItem(state.getMaxTransfers());
        matchWheelchair();
        if (!state.getError().isEmpty()) {
            message.setForeground(Ui.ERROR);
            message.setText(state.getError());
        } else {
            List<String> lines = new ArrayList<>();
            if (!state.getStatus().isEmpty()) {
                lines.add(state.getStatus());
                lines.add("");
            }
            lines.addAll(state.getDetails());
            message.setForeground(Ui.INK);
            message.setText(String.join("\n", lines));
        }
        message.setCaretPosition(0);
        status.setVisible(!message.getText().isEmpty());
        if (!message.getText().equals(shown)) {
            shown = message.getText();
            status.appear();
        }
        revalidate();
    }

    /** A wheelchair profile cannot allow stairs or escalators, so those choices are cleared and disabled. */
    private void matchWheelchair() {
        boolean free = !wheelchair.isSelected();
        if (!free) {
            stairs.setSelected(false);
            escalators.setSelected(false);
        }
        stairs.setEnabled(free);
        escalators.setEnabled(free);
    }
}
