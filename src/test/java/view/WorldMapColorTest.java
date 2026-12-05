package view;

import static org.junit.jupiter.api.Assertions.*;

import entities.CountryGraph;
import entities.Dish;
import entities.DishStamp;
import entities.Passport;
import entities.PlaceType;
import interface_adapter.ViewManagerModel;
import interface_adapter.world_map.OpenWorldMapPresenter;
import interface_adapter.world_map.WorldMapViewModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import use_case.open_world_map.OpenWorldMapInteractor;

class WorldMapColorTest {
    @Test
    void discoverButtonIsImmediatelyRightOfBackToHome() throws Exception {
        SwingUtilities.invokeAndWait(
                () -> {
                    WorldMapView view = new WorldMapView(new CountryGraph[0], () -> {});
                    view.addDiscoverDishesButton(() -> {});
                    JPanel footer =
                            (JPanel)
                                    ((BorderLayout) view.getLayout())
                                            .getLayoutComponent(BorderLayout.SOUTH);
                    footer.setSize(680, footer.getPreferredSize().height);
                    footer.doLayout();
                    javax.swing.JButton back = (javax.swing.JButton) footer.getComponent(0);
                    javax.swing.JButton discover = (javax.swing.JButton) footer.getComponent(1);
                    assertEquals("Back to Home", back.getText());
                    assertEquals("Discover Dishes", discover.getText());
                    assertEquals(back.getY(), discover.getY());
                    assertTrue(discover.getX() >= back.getX() + back.getWidth());
                });
    }

    @Test
    void resizingKeepsTheMapAtTheUpperLeftAndTheLegendImmediatelyBelow() throws Exception {
        SwingUtilities.invokeAndWait(
                () -> {
                    WorldMapPanel map = new WorldMapPanel(new CountryGraph[0]);
                    WorldMapArea area = new WorldMapArea(map);
                    java.awt.Component legend = area.getComponent(1);
                    for (int width : new int[] {600, 1200}) {
                        area.setSize(width, 500);
                        area.doLayout();
                        assertEquals(0, map.getX());
                        assertEquals(0, map.getY());
                        assertEquals(
                                Math.min(width / 2, 500 - legend.getHeight()), map.getHeight());
                        assertEquals(2 * map.getHeight(), map.getWidth());
                        assertEquals(0, legend.getX());
                        assertEquals(map.getHeight(), legend.getY());
                    }
                });
    }

    @Test
    void renderedCountryMatchesLegendAsStampsAndAccountsChange() throws Exception {
        SwingUtilities.invokeAndWait(
                () -> {
                    double[][] ring = {{-20, -20}, {20, -20}, {20, 20}, {-20, 20}};
                    CountryGraph country =
                            new CountryGraph("Italy", "ITA", new double[][][][] {{ring}});
                    WorldMapViewModel model = new WorldMapViewModel();
                    WorldMapView view =
                            new WorldMapView(new CountryGraph[] {country}, model, () -> {});
                    JPanel area =
                            (JPanel)
                                    ((BorderLayout) view.getLayout())
                                            .getLayoutComponent(BorderLayout.CENTER);
                    WorldMapPanel map = (WorldMapPanel) area.getComponent(0);
                    WorldMapLegend legend = (WorldMapLegend) area.getComponent(1);
                    Map<String, Color> colors = legendColors(legend);
                    assertEquals(4, new HashSet<>(colors.values()).size());

                    map.setSize(360, 180);
                    Passport alice = new Passport("alice");
                    OpenWorldMapPresenter presenter =
                            new OpenWorldMapPresenter(model, new ViewManagerModel());
                    OpenWorldMapInteractor open =
                            new OpenWorldMapInteractor(() -> Optional.of(alice), presenter);
                    Dish dish = new Dish("1", "Soup", "ITA", null, null, null, false);
                    String[] expected = {"0", "1", "2–4", "2–4", "2–4", "5+", "5+"};
                    for (int count = 0; count < expected.length; count++) {
                        if (count > 0) {
                            alice.addStamp(
                                    new DishStamp(
                                            "stamp-" + count,
                                            dish,
                                            LocalDate.of(2020, 1, 1),
                                            PlaceType.HOME,
                                            3,
                                            "",
                                            null));
                        }
                        open.execute();
                        BufferedImage rendered = paint(map);
                        assertEquals(
                                colors.get(expected[count]).getRGB(),
                                rendered.getRGB(180, 90),
                                "count " + count);
                        assertEquals(map.getBackground().getRGB(), rendered.getRGB(10, 10));
                    }

                    new OpenWorldMapInteractor(() -> Optional.of(new Passport("bob")), presenter)
                            .execute();
                    assertEquals(colors.get("0").getRGB(), paint(map).getRGB(180, 90));
                });
    }

    private static Map<String, Color> legendColors(WorldMapLegend legend) {
        Map<String, Color> result = new HashMap<>();
        for (java.awt.Component component : legend.getComponents()) {
            if (component instanceof JPanel) {
                JPanel item = (JPanel) component;
                JLabel label = (JLabel) item.getComponent(1);
                result.put(label.getText(), item.getComponent(0).getBackground());
            }
        }
        return result;
    }

    private static BufferedImage paint(WorldMapPanel map) {
        BufferedImage image =
                new BufferedImage(map.getWidth(), map.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        try {
            map.paint(graphics);
        } finally {
            graphics.dispose();
        }
        return image;
    }
}
