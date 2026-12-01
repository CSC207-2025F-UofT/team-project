package view;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;

public final class HomeView extends JPanel {
    public HomeView(BrowseView browseView) {
        super(new BorderLayout());
        JPanel taskbarPlaceholder = new JPanel(new BorderLayout());
        taskbarPlaceholder.setPreferredSize(new Dimension(0, 52));
        taskbarPlaceholder.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
        taskbarPlaceholder.add(new JLabel("Taskbar / Search (coming soon)"), BorderLayout.WEST);
        add(taskbarPlaceholder, BorderLayout.NORTH);
        add(browseView, BorderLayout.CENTER);
    }
}
