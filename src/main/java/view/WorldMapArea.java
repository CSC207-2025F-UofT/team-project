package view;

import java.awt.Dimension;
import java.awt.Component;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JPanel;

/** Keeps the legend attached to the lower edge of the 2:1 world projection. */
final class WorldMapArea extends JPanel {
    private final WorldMapPanel map;
    private final WorldMapLegend legend = new WorldMapLegend();

    WorldMapArea(WorldMapPanel map) {
        super(null);
        this.map = map;
        add(map);
        add(legend);
    }

    void addDiscoverDishesButton(Runnable openDiscover) {
        JButton discover = new JButton("Discover Dishes");
        discover.addActionListener(event -> openDiscover.run());
        legend.add(discover);
        revalidate();
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension mapSize = map.getPreferredSize();
        Dimension legendSize = legend.getPreferredSize();
        return new Dimension(Math.max(mapSize.width, legendSize.width), mapSize.height + legendSize.height);
    }

    @Override
    public void doLayout() {
        // FlowLayout may move the button or a swatch to a second row in a narrow window.
        legend.setSize(getWidth(), legend.getPreferredSize().height);
        legend.doLayout();
        int bottom = 0;
        for (Component item : legend.getComponents()) {
            bottom = Math.max(bottom, item.getY() + item.getHeight());
        }
        int legendHeight = bottom + ((FlowLayout) legend.getLayout()).getVgap();
        int availableHeight = Math.max(0, getHeight() - legendHeight);
        int mapWidth = Math.min(getWidth(), availableHeight * 2);
        int mapHeight = mapWidth / 2;
        map.setBounds(0, 0, mapWidth, mapHeight);
        legend.setBounds(0, mapHeight, getWidth(), legendHeight);
    }
}
