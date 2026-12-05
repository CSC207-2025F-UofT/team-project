package view;

import data_access.WorldmapAccessObject;
import entities.CountryGraph;
import entities.Dish;
import entities.DishStamp;
import entities.Passport;
import entities.PlaceType;
import interface_adapter.ViewManagerModel;
import interface_adapter.world_map.OpenWorldMapPresenter;
import interface_adapter.world_map.WorldMapViewModel;
import org.junit.jupiter.api.Test;
import use_case.open_world_map.OpenWorldMapInteractor;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.time.LocalDate;
import java.util.Optional;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WorldMapSelectionTest {
    @Test
    void everyBundledShapeHasARegionAndReadableOfflineFlag() throws Exception {
        for (CountryGraph shape : new WorldmapAccessObject().getCountryGraph("/worldmap.geojson")) {
            assertFalse(shape.getRegion().isBlank(), shape.getName());
            String path = "/flags/" + shape.getFlagCode().toLowerCase(java.util.Locale.ROOT) + ".png";
            java.net.URL image = getClass().getResource(path);
            assertNotNull(image, shape.getName());
            assertNotNull(javax.imageio.ImageIO.read(image), path);
        }
    }

    @Test
    void realCountryAndOceanClicksShowOnlyTheCurrentSelectionsStamps() throws Exception {
        CountryGraph[] shapes = new WorldmapAccessObject().getCountryGraph("/worldmap.geojson");
        SwingUtilities.invokeAndWait(() -> {
            WorldMapViewModel model = new WorldMapViewModel();
            WorldMapView view = new WorldMapView(shapes, model, () -> { });
            List<String> discoverSelections = new ArrayList<>();
            view.addDiscoverDishesButton(code -> discoverSelections.add(code));
            BorderLayout layout = (BorderLayout) view.getLayout();
            JPanel navigation = (JPanel) layout.getLayoutComponent(BorderLayout.SOUTH);
            JButton discover = Arrays.stream(navigation.getComponents())
                    .filter(JButton.class::isInstance).map(JButton.class::cast)
                    .filter(button -> "Discover Dishes".equals(button.getText())).findFirst().orElseThrow();
            JPanel sidebar = (JPanel) layout.getLayoutComponent(BorderLayout.EAST);
            JPanel area = (JPanel) layout.getLayoutComponent(BorderLayout.CENTER);
            WorldMapPanel map = (WorldMapPanel) area.getComponent(0);
            map.setSize(720, 360);
            Graphics2D g = new BufferedImage(720, 360, BufferedImage.TYPE_INT_RGB).createGraphics();
            try {
                map.paint(g);
            } finally {
                g.dispose();
            }

            Passport alice = new Passport("alice");
            Dish dish = new Dish("1", "Soupe", "FRA", null, null, null, false);
            alice.addStamp(new DishStamp("s1", dish, LocalDate.of(2021, 1, 1), PlaceType.HOME, 3, "Dinner", null));
            alice.addStamp(new DishStamp("s2", dish, LocalDate.of(2020, 2, 1), PlaceType.RESTAURANT, 5, "", "Cafe"));
            OpenWorldMapPresenter presenter = new OpenWorldMapPresenter(model, new ViewManagerModel());
            new OpenWorldMapInteractor(() -> Optional.of(alice), presenter).execute();
            discover.doClick(0);

            click(map, 2.35, 48.86); // Paris
            discover.doClick(0);
            String france = text(sidebar);
            for (String detail : new String[]{"France", "France flag", "Europe", "Dish stamps: 2", "4.00 / 5",
                    "First tried: 2020-02-01", "Soupe", "Dinner", "Cafe"}) {
                assertTrue(france.contains(detail), detail);
            }
            click(map, -30, 0); // Atlantic Ocean
            assertEquals(france, text(sidebar));

            click(map, 12.5, 41.9); // Rome
            discover.doClick(0);
            assertTrue(text(sidebar).contains("Italy"));
            assertTrue(text(sidebar).contains("Not tried yet"));
            assertFalse(text(sidebar).contains("Soupe"));

            click(map, 2.35, 48.86);
            new OpenWorldMapInteractor(() -> Optional.of(new Passport("bob")), presenter).execute();
            discover.doClick(0);
            assertEquals(Arrays.asList(null, "FRA", "ITA", null), discoverSelections);
            assertFalse(text(sidebar).contains("France"));
            click(map, 2.35, 48.86);
            assertTrue(text(sidebar).contains("Not tried yet"));
            assertFalse(text(sidebar).contains("Dinner"));
        });
    }

    private static void click(JComponent map, double longitude, double latitude) {
        map.dispatchEvent(new MouseEvent(map, MouseEvent.MOUSE_CLICKED, 0, 0,
                (int) Math.round((longitude + 180) * 2), (int) Math.round((90 - latitude) * 2), 1, false));
    }

    private static String text(Component component) {
        if (component instanceof JTextArea) {
            return ((JTextArea) component).getText();
        }
        if (component instanceof JLabel) {
            JLabel label = (JLabel) component;
            if (label.getIcon() instanceof ImageIcon) {
                ImageIcon icon = (ImageIcon) label.getIcon();
                assertTrue(icon.getIconWidth() > 0);
                return icon.getDescription();
            }
            return label.getText();
        }
        StringBuilder result = new StringBuilder();
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                result.append(text(child)).append('\n');
            }
        }
        return result.toString();
    }
}
