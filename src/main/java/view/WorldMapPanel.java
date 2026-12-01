package view;

import data_access.WorldmapAccessObject;
import entities.CountryGraph;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;


public class WorldMapPanel extends JPanel {

    private final CountryGraph[] countryGraphs;
    private final Map<CountryGraph, Path2D.Double> countryShapes =
            new HashMap<>();

    public WorldMapPanel(CountryGraph[] countryGraphs){
        this.setLayout(null);
        this.setBounds(0, 0, 900, 450);
        this.countryGraphs = countryGraphs;

        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                for (CountryGraph countryGraph: countryShapes.keySet()){
                    Path2D.Double path = countryShapes.get(countryGraph);
                    if (path.contains(e.getPoint())) {
                        System.out.println(countryGraph.getName());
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

            for (int i = 0; i < countryGraphs.length; i++) { // for every country
                double[][][][] countryCoordinates = countryGraphs[i].getCoordinates();
                Path2D.Double path =
                        new Path2D.Double(Path2D.WIND_EVEN_ODD);

                for (int j = 0; j < countryCoordinates.length; j++){ // for every polygon
                    for (int k = 0; k < countryCoordinates[j].length; k++) { // for every boundary or hole
                        for (int l = 0; l < countryCoordinates[j][k].length; l++) { // for coordinate[x, y]

                            double longitude = countryCoordinates[j][k][l][0];
                            double latitude = countryCoordinates[j][k][l][1];
                            double scale = Math.min(
                                    getWidth() / 360.0,
                                    getHeight() / 180.0
                            );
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
                Random random = new Random();
                g2.setColor(new Color(random.nextInt(256),
                        random.nextInt(256),
                        random.nextInt(256)));
                g2.fill(path); // temporarily fill in the country with random color
                g2.setColor(Color.DARK_GRAY);
                g2.draw(path); // boundary is dark gray
                countryShapes.put(countryGraphs[i], path);
            }
        } finally {
            g2.dispose();
        }
    }



    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame("World Map Demo");
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.setLayout(new BorderLayout());
            window.setSize(900, 470);
            WorldmapAccessObject worldmapAccessObject = new WorldmapAccessObject();

            WorldMapPanel worldMapPanel = new WorldMapPanel(
                    worldmapAccessObject.
                            getCountryGraph("/worldmap.geojson"));

            WorldMapSideBarPanel worldMapSideBarPanel = new WorldMapSideBarPanel();

            window.add(worldMapPanel, BorderLayout.CENTER);
            window.add(worldMapSideBarPanel, BorderLayout.CENTER);
            window.setLocationByPlatform(true);
            window.setVisible(true);
        });
    }
}

