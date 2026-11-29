package view.homepage;

import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Image;
import java.util.Objects;
import java.util.function.Consumer;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JToggleButton;
import javax.swing.plaf.basic.BasicToggleButtonUI;

/** The bar along the bottom of the app that switches between pages. */
public final class NavigationBar extends JLabel {
    public static final int BAR_HEIGHT = 40;
    private static final int ICON_SIZE = 26;
    private final JToggleButton homeButton = new JToggleButton(loadTabIcon(Tab.HOME.asset));

    public enum Tab {
        HISTORY("History", "progress"),
        JOURNAL("Journal", "journal"),
        HOME("Home", "home"),
        ADD_SIDE_QUEST("Add Side Quest", "add"),
        MAP("Map", "map");

        private final String label;
        private final String asset;

        Tab(String label, String asset) {
            this.label = label;
            this.asset = asset;
        }
    }

    /**
     * Creates the bar with one button per tab, with Home selected.
     *
     * @param selectTab called with the tab whose button was clicked
     */
    public NavigationBar(final Consumer<Tab> selectTab) {
        super(HomePageStyle.loadScaledIcon("tabs", HomePageStyle.WIDTH, BAR_HEIGHT));
        setLayout(new GridLayout(1, Tab.values().length));
        setPreferredSize(new Dimension(HomePageStyle.WIDTH, BAR_HEIGHT));
        ButtonGroup tabButtonGroup = new ButtonGroup();
        for (Tab tab : Tab.values()) {
            JToggleButton tabButton = tab == Tab.HOME ? homeButton : new JToggleButton(loadTabIcon(tab.asset));
            tabButton.getAccessibleContext().setAccessibleName(tab.label);
            tabButton.setToolTipText(tab.label);
            tabButton.setContentAreaFilled(false);
            tabButton.setUI(new BasicToggleButtonUI());
            tabButton.setBorderPainted(false);
            tabButton.setFocusPainted(false);
            tabButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            tabButton.addItemListener(event -> tabButton.setContentAreaFilled(tabButton.isSelected()));
            tabButton.setSelected(tab == Tab.HOME);
            tabButton.addActionListener(event -> selectTab.accept(tab));
            tabButtonGroup.add(tabButton);
            add(tabButton);
        }
    }

    public void selectHome() {
        homeButton.setSelected(true);
    }

    private static ImageIcon loadTabIcon(String asset) {
        ImageIcon source = new ImageIcon(Objects.requireNonNull(
                NavigationBar.class.getResource("/homepage/assets/navigation/" + asset + ".png"), asset));
        double scale = (double) ICON_SIZE / Math.max(source.getIconWidth(), source.getIconHeight());
        int width = (int) Math.round(source.getIconWidth() * scale);
        int height = (int) Math.round(source.getIconHeight() * scale);
        return new ImageIcon(source.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH));
    }
}
