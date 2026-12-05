package view;

import entities.CountryGraph;
import interface_adapter.world_map.WorldMapViewModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.JPanel;

/** The world map screen reached from Home. */
public class WorldMapView extends JPanel {
    public static final String VIEW_NAME = WorldMapViewModel.VIEW_NAME;
    private final JPanel navigation = new JPanel(new FlowLayout(FlowLayout.LEADING));
    private String selectedCountryCode;

    public WorldMapView(CountryGraph[] countries, Runnable backToHome) {
        this(countries, new WorldMapViewModel(), backToHome);
    }

    public WorldMapView(CountryGraph[] countries, WorldMapViewModel model, Runnable backToHome) {
        super(new BorderLayout(10, 10));
        final WorldMapSideBarPanel sidebar = new WorldMapSideBarPanel();
        final WorldMapPanel map =
                new WorldMapPanel(
                        countries,
                        model,
                        country -> {
                            selectedCountryCode = country.getIsoCode();
                            sidebar.showCountry(country, model.summaryFor(selectedCountryCode));
                        });
        model.addPassportListener(
                () -> {
                    selectedCountryCode = null;
                    sidebar.clearSelection();
                    map.repaint();
                });
        add(new WorldMapArea(map), BorderLayout.CENTER);
        add(sidebar, BorderLayout.EAST);

        final JButton back = new JButton("Back to Home");
        back.addActionListener(event -> backToHome.run());
        navigation.add(back);
        add(navigation, BorderLayout.SOUTH);
    }

    public void addDiscoverDishesButton(Runnable openDiscover) {
        addDiscoverDishesButton(countryCode -> openDiscover.run());
    }

    /** Passes the selected country's ISO code to Discover, or null when no country is selected. */
    public void addDiscoverDishesButton(Consumer<String> openDiscover) {
        JButton discover = new JButton("Discover Dishes");
        discover.addActionListener(event -> openDiscover.accept(selectedCountryCode));
        navigation.add(discover);
    }
}
