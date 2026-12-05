package view;

import java.awt.Dimension;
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

    @Override
    public Dimension getPreferredSize() {
        Dimension mapSize = map.getPreferredSize();
        Dimension legendSize = legend.getPreferredSize();
        return new Dimension(Math.max(mapSize.width, legendSize.width), mapSize.height + legendSize.height);
    }

    @Override
    public void doLayout() {
        int legendHeight = legend.getPreferredSize().height;
        int availableHeight = Math.max(0, getHeight() - legendHeight);
        int mapWidth = Math.min(getWidth(), availableHeight * 2);
        int mapHeight = mapWidth / 2;
        map.setBounds(0, 0, mapWidth, mapHeight);
        legend.setBounds(0, mapHeight, getWidth(), legendHeight);
    }
}
