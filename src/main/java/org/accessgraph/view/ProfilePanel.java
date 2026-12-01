package org.accessgraph.view;

import org.accessgraph.interface_adapter.manage_profile.ManageProfileController;
import org.accessgraph.interface_adapter.manage_profile.ManageProfileState;
import org.accessgraph.interface_adapter.manage_profile.ManageProfileViewModel;

import javax.accessibility.AccessibleContext;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.plaf.basic.BasicHTML;
import javax.swing.JViewport;
import javax.swing.SwingUtilities;
import javax.swing.text.View;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/** Edits a local draft while searches continue using the last committed profile. */
public final class ProfilePanel extends JPanel {
    private final JCheckBox wheelchair = checkBox("Require wheelchair-accessible stations");
    private final JCheckBox stairs = checkBox("Allow stairs");
    private final JCheckBox escalators = checkBox("Allow escalators");
    private final JComboBox<Integer> transfers = new JComboBox<>();
    private final JTextArea status = note("");
    private final JTextArea wheelchairHint = note("Wheelchair access excludes stairs and escalators.");
    private final JTextArea escalatorHint = note("Escalator preferences are saved. Station data cannot verify escalator access or avoidance.");
    private ManageProfileState active;

    public ProfilePanel(ManageProfileController controller, ManageProfileViewModel model, int maxTransfersLimit) {
        super(new BorderLayout());
        setPreferredSize(new Dimension(320, 0));
        for (int limit = 0; limit <= maxTransfersLimit; limit++) {
            transfers.addItem(limit);
        }
        JButton save = Ui.button("Save profile", true);
        save.addActionListener(event -> controller.save(wheelchair.isSelected(), stairs.isSelected(),
                escalators.isSelected(), (Integer) transfers.getSelectedItem()));
        wheelchair.addActionListener(event -> {
            matchWheelchair();
            draftChanged();
        });
        stairs.addActionListener(event -> draftChanged());
        escalators.addActionListener(event -> draftChanged());
        transfers.addActionListener(event -> draftChanged());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Ui.PAPER);
        form.setBorder(BorderFactory.createEmptyBorder(18, 16, 16, 16));
        GridBagConstraints row = new GridBagConstraints();
        row.gridx = 0;
        row.weightx = 1;
        row.fill = GridBagConstraints.HORIZONTAL;
        row.anchor = GridBagConstraints.NORTHWEST;
        row.insets = new Insets(0, 0, 6, 0);
        JTextArea heading = note("Accessibility profile");
        heading.setFont(Ui.font(20, true));
        heading.setForeground(Ui.INK);
        form.add(heading, row);
        form.add(Ui.label("Station access", 15, true), row);
        form.add(wheelchair, row);
        form.add(wheelchairHint, row);
        form.add(stairs, row);
        form.add(escalators, row);
        form.add(escalatorHint, row);
        JLabel transferLabel = Ui.label("Maximum transfers", 15, true);
        transferLabel.setLabelFor(transfers);
        form.add(transferLabel, row);
        form.add(transfers, row);
        form.add(save, row);
        row.weighty = 1;
        status.getAccessibleContext().setAccessibleName("Profile status");
        form.add(status, row);
        escalators.getAccessibleContext().setAccessibleDescription(escalatorHint.getText());
        wheelchair.getAccessibleContext().setAccessibleDescription(wheelchairHint.getText());

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        add(scroll, BorderLayout.CENTER);
        for (Component component : form.getComponents()) {
            if (component.isFocusable()) {
                component.addFocusListener(new FocusAdapter() {
                    @Override public void focusGained(FocusEvent event) {
                        form.scrollRectToVisible(component.getBounds());
                    }
                });
            }
        }
        model.addPropertyChangeListener(event -> show(model.getState()));
        show(model.getState());
    }

    public void focusFirstSetting() { wheelchair.requestFocusInWindow(); }

    private void show(ManageProfileState state) {
        if (!state.getError().isEmpty()) {
            feedback(state.getError(), true);
            return;
        }
        active = null;
        wheelchair.setSelected(state.isWheelchairRequired());
        stairs.setSelected(state.isStairsAllowed());
        escalators.setSelected(state.isEscalatorsAllowed());
        transfers.setSelectedItem(state.getMaxTransfers());
        matchWheelchair();
        active = state;
        feedback(state.getStatus(), false);
    }

    private void draftChanged() {
        if (active == null) { return; }
        boolean dirty = wheelchair.isSelected() != active.isWheelchairRequired()
                || stairs.isSelected() != active.isStairsAllowed()
                || escalators.isSelected() != active.isEscalatorsAllowed()
                || !Integer.valueOf(active.getMaxTransfers()).equals(transfers.getSelectedItem());
        feedback(dirty ? "Unsaved changes" : active.getStatus(), false);
    }

    private void feedback(String text, boolean error) {
        String previous = status.getText();
        status.setForeground(error ? Ui.ERROR : Ui.INK);
        status.setText(text);
        status.getAccessibleContext().firePropertyChange(AccessibleContext.ACCESSIBLE_VISIBLE_DATA_PROPERTY,
                previous, text);
    }

    private void matchWheelchair() {
        boolean free = !wheelchair.isSelected();
        if (!free) {
            stairs.setSelected(false);
            escalators.setSelected(false);
        }
        wheelchairHint.setVisible(!free);
        stairs.setEnabled(free);
        escalators.setEnabled(free);
    }

    private static JCheckBox checkBox(String text) {
        JCheckBox box = new JCheckBox("<html>" + text + "</html>") {
            @Override public Dimension getPreferredSize() {
                Dimension preferred = super.getPreferredSize();
                int width = formWidth(this);
                View label = (View) getClientProperty(BasicHTML.propertyKey);
                if (label == null || width <= 0) { return preferred; }
                Insets insets = getInsets();
                int chrome = preferred.width - (int) Math.ceil(label.getPreferredSpan(View.X_AXIS));
                label.setSize(Math.max(1, width - chrome), Integer.MAX_VALUE);
                preferred.width = Math.min(width, preferred.width);
                preferred.height = Math.max(preferred.height, insets.top + insets.bottom
                        + (int) Math.ceil(label.getPreferredSpan(View.Y_AXIS)));
                return preferred;
            }
        };
        box.getAccessibleContext().setAccessibleName(text);
        box.setOpaque(false);
        box.setFont(Ui.font(14, false));
        box.setForeground(Ui.INK);
        return box;
    }

    private static int formWidth(Component component) {
        JViewport viewport = (JViewport) SwingUtilities.getAncestorOfClass(JViewport.class, component);
        if (viewport == null || viewport.getWidth() == 0) { return 0; }
        Insets padding = component.getParent().getInsets();
        return Math.max(1, viewport.getWidth() - padding.left - padding.right);
    }

    private static JTextArea note(String text) {
        // GridBag asks for preferred heights before assigning row widths. Measure wrapped
        // text against the viewport so instructions and long errors occupy enough rows.
        JTextArea area = new JTextArea(text) {
            @Override public Dimension getPreferredSize() {
                Dimension preferred = super.getPreferredSize();
                int width = formWidth(this);
                if (width == 0) { return preferred; }
                View view = getUI().getRootView(this);
                view.setSize(width, Integer.MAX_VALUE);
                return new Dimension(1, (int) Math.ceil(view.getPreferredSpan(View.Y_AXIS)));
            }
        };
        area.setEditable(false);
        area.setFocusable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(false);
        area.setFont(Ui.font(13, false));
        area.setForeground(Ui.MUTED);
        return area;
    }
}
