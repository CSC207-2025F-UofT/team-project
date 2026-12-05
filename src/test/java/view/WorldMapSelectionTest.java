package view;

import static org.junit.jupiter.api.Assertions.*;

import data_access.WorldmapAccessObject;
import entities.CountryGraph;
import entities.Dish;
import entities.DishStamp;
import entities.Passport;
import entities.PlaceType;
import interface_adapter.ViewManagerModel;
import interface_adapter.world_map.OpenWorldMapPresenter;
import interface_adapter.world_map.WorldMapViewModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.SwingUtilities;
import javax.swing.text.JTextComponent;
import org.junit.jupiter.api.Test;
import use_case.open_world_map.OpenWorldMapInteractor;

class WorldMapSelectionTest {
    @Test
    void longNotesWrapInsideTheViewport() throws Exception {
        SwingUtilities.invokeAndWait(
                () -> {
                    String notes = "Fresh herbs and lemon. ".repeat(20) + "x".repeat(400);
                    Passport passport = new Passport("alice");
                    Dish dish = new Dish("1", "Soup", "FRA", null, null, null, false);
                    passport.addStamp(
                            new DishStamp(
                                    "1",
                                    dish,
                                    LocalDate.of(2021, 1, 1),
                                    PlaceType.HOME,
                                    5,
                                    notes,
                                    null));
                    WorldMapViewModel model = new WorldMapViewModel();
                    new OpenWorldMapInteractor(
                                    () -> Optional.of(passport),
                                    new OpenWorldMapPresenter(model, new ViewManagerModel()))
                            .execute();

                    WorldMapSideBarPanel sidebar = new WorldMapSideBarPanel();
                    sidebar.showCountry(
                            new CountryGraph("France", "FRA", new double[0][][][]),
                            model.summaryFor("FRA"));
                    JScrollPane scroll =
                            (JScrollPane)
                                    ((BorderLayout) sidebar.getLayout())
                                            .getLayoutComponent(BorderLayout.CENTER);
                    JTextPane pane = (JTextPane) scroll.getViewport().getView();
                    for (int width : new int[] {220, 160}) {
                        sidebar.setSize(width, 340);
                        sidebar.doLayout();
                        scroll.doLayout();
                        scroll.getViewport().doLayout();
                        // Wrapping at the new width updates the height requested by the text pane.
                        scroll.doLayout();
                        scroll.getViewport().doLayout();
                        int available = scroll.getViewport().getExtentSize().width;
                        assertEquals(available, pane.getWidth());
                        assertFalse(scroll.getHorizontalScrollBar().isVisible());
                        assertTrue(scroll.getVerticalScrollBar().isVisible());
                        int start = documentText(pane).indexOf(notes);
                        assertTrue(start >= 0);
                        try {
                            for (int offset = start; offset < start + notes.length(); offset++) {
                                assertTrue(
                                        pane.modelToView2D(offset).getX() < available,
                                        "clipped character " + offset);
                            }
                            assertTrue(
                                    pane.modelToView2D(start + notes.length() - 1).getY()
                                            > pane.modelToView2D(start + notes.indexOf('x'))
                                                    .getY());
                        } catch (javax.swing.text.BadLocationException ex) {
                            throw new AssertionError(ex);
                        }
                    }
                });
    }

    @Test
    void everyBundledShapeHasARegionAndReadableOfflineFlag() throws Exception {
        for (CountryGraph shape : new WorldmapAccessObject().getCountryGraph("/worldmap.geojson")) {
            assertFalse(shape.getRegion().isBlank(), shape.getName());
            String path =
                    "/flags/" + shape.getFlagCode().toLowerCase(java.util.Locale.ROOT) + ".png";
            java.net.URL image = getClass().getResource(path);
            assertNotNull(image, shape.getName());
            assertNotNull(javax.imageio.ImageIO.read(image), path);
        }
    }

    @Test
    void realCountryAndOceanClicksShowOnlyTheCurrentSelectionsStamps() throws Exception {
        CountryGraph[] shapes = new WorldmapAccessObject().getCountryGraph("/worldmap.geojson");
        SwingUtilities.invokeAndWait(
                () -> {
                    WorldMapViewModel model = new WorldMapViewModel();
                    WorldMapView view = new WorldMapView(shapes, model, () -> {});
                    view.setSize(960, 520);
                    List<String> discoverSelections = new ArrayList<>();
                    view.addDiscoverDishesButton(code -> discoverSelections.add(code));
                    BorderLayout layout = (BorderLayout) view.getLayout();
                    JPanel navigation = (JPanel) layout.getLayoutComponent(BorderLayout.SOUTH);
                    JButton discover =
                            Arrays.stream(navigation.getComponents())
                                    .filter(JButton.class::isInstance)
                                    .map(JButton.class::cast)
                                    .filter(button -> "Discover Dishes".equals(button.getText()))
                                    .findFirst()
                                    .orElseThrow();
                    JPanel sidebar = (JPanel) layout.getLayoutComponent(BorderLayout.EAST);
                    JPanel area = (JPanel) layout.getLayoutComponent(BorderLayout.CENTER);
                    WorldMapPanel map = (WorldMapPanel) area.getComponent(0);
                    map.setSize(720, 360);
                    Graphics2D g =
                            new BufferedImage(720, 360, BufferedImage.TYPE_INT_RGB)
                                    .createGraphics();
                    try {
                        map.paint(g);
                    } finally {
                        g.dispose();
                    }

                    Passport alice = new Passport("alice");
                    Dish dish = new Dish("1", "Soupe", "FRA", null, null, null, false);
                    alice.addStamp(
                            new DishStamp(
                                    "s1",
                                    dish,
                                    LocalDate.of(2021, 1, 1),
                                    PlaceType.HOME,
                                    3,
                                    "Dinner",
                                    null));
                    alice.addStamp(
                            new DishStamp(
                                    "s2",
                                    dish,
                                    LocalDate.of(2020, 2, 1),
                                    PlaceType.RESTAURANT,
                                    5,
                                    "",
                                    "Cafe"));
                    OpenWorldMapPresenter presenter =
                            new OpenWorldMapPresenter(model, new ViewManagerModel());
                    new OpenWorldMapInteractor(() -> Optional.of(alice), presenter).execute();
                    discover.doClick(0);

                    click(map, 2.35, 48.86); // Paris
                    discover.doClick(0);
                    String france = text(sidebar);
                    view.doLayout();
                    assertSummaryVisible(sidebar);
                    for (String detail :
                            new String[] {
                                "France",
                                "France flag",
                                "Soupe\nDate: 2021-01-01\nRating: 3/5\nPlace: Home\nNotes: Dinner",
                                "Place: Restaurant\nRestaurant: Cafe"
                            }) {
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
                    new OpenWorldMapInteractor(() -> Optional.of(new Passport("bob")), presenter)
                            .execute();
                    discover.doClick(0);
                    assertEquals(Arrays.asList(null, "FRA", "ITA", null), discoverSelections);
                    assertFalse(text(sidebar).contains("France"));
                    click(map, 2.35, 48.86);
                    assertTrue(text(sidebar).contains("Not tried yet"));
                    assertFalse(text(sidebar).contains("Dinner"));
                });
    }

    private static void assertSummaryVisible(JPanel sidebar) {
        sidebar.doLayout();
        JPanel header =
                (JPanel)
                        ((BorderLayout) sidebar.getLayout()).getLayoutComponent(BorderLayout.NORTH);
        header.doLayout();
        JPanel overview =
                (JPanel)
                        ((BorderLayout) header.getLayout()).getLayoutComponent(BorderLayout.CENTER);
        overview.doLayout();
        String[][] expected = {
            {"Region:", "Europe"},
            {"Dish stamps:", "2"},
            {"Average rating:", "4.00 / 5"},
            {"First tried:", "2020-02-01"},
            {"Last tried:", "2021-01-01"}
        };
        assertEquals(expected.length, overview.getComponentCount());
        for (int i = 0; i < expected.length; i++) {
            JPanel row = (JPanel) overview.getComponent(i);
            row.doLayout();
            for (int j = 0; j < expected[i].length; j++) {
                JLabel label = (JLabel) row.getComponent(j);
                assertEquals(expected[i][j], label.getText().trim());
                assertEquals(j == 0, label.getFont().isBold());
                assertEquals(
                        label.getPreferredSize(),
                        label.getVisibleRect().getSize(),
                        label.getText());
            }
        }
    }

    private static void click(JComponent map, double longitude, double latitude) {
        map.dispatchEvent(
                new MouseEvent(
                        map,
                        MouseEvent.MOUSE_CLICKED,
                        0,
                        0,
                        (int) Math.round((longitude + 180) * 2),
                        (int) Math.round((90 - latitude) * 2),
                        1,
                        false));
    }

    /**
     * The document's own text, which always uses "\n". getText() uses "\r\n" on Windows, which
     * broke these tests there.
     */
    private static String documentText(JTextComponent component) {
        try {
            return component.getDocument().getText(0, component.getDocument().getLength());
        } catch (javax.swing.text.BadLocationException ex) {
            throw new AssertionError(ex);
        }
    }

    private static String text(Component component) {
        if (component instanceof JTextComponent) {
            return documentText((JTextComponent) component);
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
