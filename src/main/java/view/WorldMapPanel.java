package view;

import entities.CountryGraph;
import interface_adapter.world_map.WorldMapViewModel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.JPanel;

/** Draws the world map, shading each country by how many stamps it has. */
public class WorldMapPanel extends JPanel {

    private final CountryGraph[] countryGraphs;
    private final WorldMapViewModel viewModel;
    private final Map<CountryGraph, Path2D.Double> countryShapes = new HashMap<>();

    /**
     * Creates the map with its own view model.
     *
     * @param countryGraphs every country's shape
     */
    public WorldMapPanel(CountryGraph[] countryGraphs) {
        this(countryGraphs, new WorldMapViewModel());
    }

    /**
     * Creates the map.
     *
     * @param countryGraphs every country's shape
     * @param viewModel the World Map view model
     */
    public WorldMapPanel(CountryGraph[] countryGraphs, WorldMapViewModel viewModel) {
        this(countryGraphs, viewModel, country -> {});
    }

    WorldMapPanel(
            CountryGraph[] countryGraphs,
            WorldMapViewModel viewModel,
            Consumer<CountryGraph> onSelect) {
        setPreferredSize(new Dimension(680, 340));
        this.countryGraphs = countryGraphs;
        this.viewModel = viewModel;

        this.addMouseListener(
                new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        // The last painted shape is on top if two boundaries overlap.
                        for (int i = countryGraphs.length - 1; i >= 0; i--) {
                            CountryGraph country = countryGraphs[i];
                            Path2D path = countryShapes.get(country);
                            if (path != null && path.contains(e.getPoint())) {
                                onSelect.accept(country);
                                return;
                            }
                        }
                    }
                });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        countryShapes.clear();
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            double scale = Math.min(getWidth() / 360.0, getHeight() / 180.0);

            for (int i = 0; i < countryGraphs.length; i++) { // for every country
                double[][][][] countryCoordinates = countryGraphs[i].getCoordinates();
                Path2D.Double path = new Path2D.Double(Path2D.WIND_EVEN_ODD);

                for (int j = 0; j < countryCoordinates.length; j++) { // for every polygon
                    for (int k = 0;
                            k < countryCoordinates[j].length;
                            k++) { // for every boundary or hole
                        for (int l = 0;
                                l < countryCoordinates[j][k].length;
                                l++) { // for coordinate[x, y]

                            double longitude = countryCoordinates[j][k][l][0];
                            double latitude = countryCoordinates[j][k][l][1];
                            double x = (longitude + 180) * scale;
                            double y = (90 - latitude) * scale;
                            if (l == 0) {
                                path.moveTo(x, y);
                            } else {
                                path.lineTo(x, y);
                            }
                        }
                        path.closePath();
                    }
                }
                int count = viewModel.summaryFor(countryGraphs[i].getIsoCode()).getStampCount();
                g2.setColor(StampCountBand.forCount(count).color);
                g2.fill(path);
                g2.setColor(Color.DARK_GRAY);
                g2.draw(path);
                countryShapes.put(countryGraphs[i], path);
            }
        } finally {
            g2.dispose();
        }
    }
}
