package view;

import entities.CountryGraph;
import interface_adapter.world_map.WorldMapViewModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JPanel;

/** The world map screen reached from Home. */
public class WorldMapView extends JPanel {
    public static final String VIEW_NAME = WorldMapViewModel.VIEW_NAME;

    public WorldMapView(CountryGraph[] countries, Runnable backToHome) {
        this(countries, new WorldMapViewModel(), backToHome);
    }

    public WorldMapView(CountryGraph[] countries, WorldMapViewModel model, Runnable backToHome) {
        super(new BorderLayout(10, 10));
        final JPanel mapArea = new JPanel(new BorderLayout());
        mapArea.add(new WorldMapPanel(countries, model), BorderLayout.CENTER);
        mapArea.add(new WorldMapLegend(), BorderLayout.SOUTH);
        add(mapArea, BorderLayout.CENTER);
        add(new WorldMapSideBarPanel(), BorderLayout.EAST);

        final JButton back = new JButton("Back to Home");
        back.addActionListener(event -> backToHome.run());
        final JPanel navigation = new JPanel(new FlowLayout(FlowLayout.LEADING));
        navigation.add(back);
        add(navigation, BorderLayout.SOUTH);
    }
}
