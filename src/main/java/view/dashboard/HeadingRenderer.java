package view.dashboard;

import java.awt.*;

import javax.swing.*;

import interface_adapter.dashboard.DashboardStateCatalog;

/**
 * Render a header.
 */
public class HeadingRenderer implements DashboardRenderer<DashboardStateCatalog.HeadingState> {
    @Override
    public JComponent render(DashboardStateCatalog.HeadingState state) {
        JLabel lab = new JLabel(state.text());
        lab.setFont(lab.getFont().deriveFont(Font.BOLD, state.size()));
        return lab;
    }
}
