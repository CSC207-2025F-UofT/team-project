package view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Key for the country fill colors used by WorldMapPanel. */
final class WorldMapLegend extends JPanel {
    WorldMapLegend() {
        super(new FlowLayout(FlowLayout.LEADING, 12, 2));
        add(new JLabel("Dish stamps per country"));
        for (StampCountBand band : StampCountBand.values()) {
            final JPanel item = new JPanel(new FlowLayout(FlowLayout.LEADING, 4, 0));
            JPanel swatch = new JPanel();
            swatch.setPreferredSize(new Dimension(16, 16));
            swatch.setBackground(band.color);
            swatch.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
            item.add(swatch);
            item.add(new JLabel(band.label));
            add(item);
        }
    }
}
