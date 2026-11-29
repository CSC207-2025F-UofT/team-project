package view.homepage;

import javax.swing.*;
import java.awt.*;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

/** The bar along the bottom of the app that switches between pages. */
public final class NavigationBar extends JLabel {
    public static final int BAR_HEIGHT = 40;

    public enum Tab {
        // History, Current Quests, Home, Journal, Add Side Quest, Map
        HISTORY("history"), CURRENT("Current Quest"), JOUNRAL("Journal"), HOME("🏠"),
        ADD_SIDE_QUEST("Add Side Quest"), MAP("Map");

        private final String label;

        Tab(String label) {
            this.label = label;
        }
    }

    private final Map<Tab, JToggleButton> tabButtons = new EnumMap<>(Tab.class);

    /**
     * Creates the bar with one button per tab, with the home tab selected.
     *
     * @param selectTab called with the tab whose button was clicked
     */
    public NavigationBar(final Consumer<Tab> selectTab) {
        super(HomePageStyle.loadScaledIcon("tabs", HomePageStyle.WIDTH, BAR_HEIGHT));
        setLayout(new GridLayout(1, Tab.values().length));
        setPreferredSize(new Dimension(HomePageStyle.WIDTH, BAR_HEIGHT));
        final ButtonGroup tabButtonGroup = new ButtonGroup();
        for (Tab tab : Tab.values()) {
            final JToggleButton tabButton = new JToggleButton(tab.label);
            tabButton.setContentAreaFilled(false);
            tabButton.setBorderPainted(false);
            tabButton.setFocusPainted(false);
            tabButton.setSelected(tab == Tab.HOME);
            tabButton.setFont(HomePageStyle.UI_FONT
                    .deriveFont(tabButton.isSelected() ? Font.BOLD : Font.PLAIN, 12f));
            tabButton.addItemListener(selectionChange -> tabButton.setFont(tabButton.getFont()
                    .deriveFont(tabButton.isSelected() ? Font.BOLD : Font.PLAIN)));
            tabButton.addActionListener(tabActivation -> selectTab.accept(tab));
            tabButtonGroup.add(tabButton);
            tabButtons.put(tab, tabButton);
            add(tabButton);
        }
    }

    /**
     * Highlights a tab without clicking it, for when the page gets switched some other way
     * (like the back arrow taking you home).
     *
     * @param tab the tab to highlight
     */
    public void select(Tab tab) {
        tabButtons.get(tab).setSelected(true);
    }
}
