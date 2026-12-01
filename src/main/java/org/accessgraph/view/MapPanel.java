package org.accessgraph.view;

import org.accessgraph.interface_adapter.BrowserGateway;
import org.accessgraph.interface_adapter.LocationController;
import org.accessgraph.interface_adapter.TileGateway;
import org.accessgraph.use_case.station_map.LocationGateway;
import org.accessgraph.use_case.station_map.MapSession;
import org.accessgraph.use_case.station_map.MapViewport;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Point;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URI;
import java.time.Clock;

/**
 * The map fills the whole window. Its controls are separate pieces of glass floating above it, and the
 * journey panel, when there is one, floats along the leading edge with the map continuing underneath.
 */
final class MapPanel extends JPanel implements Glass.Backdrop {
    private static final URI MAP_CREDIT = URI.create("https://www.openstreetmap.org/copyright");
    /** After scrolling stops, ease to the nearest whole zoom level, where tiles are drawn at native sharpness. */
    private static final int SNAP_DELAY_MILLIS = 180;
    private static final double ZOOM_ANIMATION_MILLIS = 180;
    /** The gap between the window's edge and the controls floating over the map, and between those controls. */
    private static final int EDGE = 12;
    private static final int GAP = 8;
    private final MapSession session;
    private final BrowserGateway browser;
    private final Clock clock;
    private final LocationController location;
    private final TileLoader tiles;
    private final MapCanvas canvas;
    private final GlassButton zoomIn = new GlassButton("+", GlassButton.Kind.BARE);
    private final GlassButton zoomOut = new GlassButton("−", GlassButton.Kind.BARE);
    private final GlassButton locate = new GlassButton("My location", GlassButton.Kind.TINT).height(38)
            .glyph(GlassButton.locationArrow());
    private final GlassButton stopSharing = new GlassButton("Stop sharing", GlassButton.Kind.GLASS);
    private final GlassButton exit = new GlassButton("Sign out", GlassButton.Kind.GLASS);
    private final GlassButton retry = new GlassButton("Retry map", GlassButton.Kind.PLAIN).height(22).padding(2);
    private final GlassButton attribution = new GlassButton("© OpenStreetMap contributors", GlassButton.Kind.GLASS)
            .height(24);
    private final GlassSurface zoomGroup = new GlassSurface(null, 21, 10, 0.74f, 0.52f);
    private final GlassSurface statusPill = new GlassSurface(new StatusLine(), 17, 10, 0.78f, 0.58f);
    private final JLabel status = Ui.label("Location off", 12, false);
    private final JLabel mapStatus = Ui.label("", 12, false);
    private final Timer expiry = new Timer(1000, event -> expireLocation());
    private final Timer snap = new Timer(SNAP_DELAY_MILLIS, event -> snapZoom());
    private final Timer animation = new Timer(15, event -> animateZoom());
    private JComponent sidebar;
    private double animationFrom;
    private double animationTo;
    private long animationStart;
    private double anchorX = 0.5;
    private double anchorY = 0.5;
    private boolean active;

    MapPanel(MapSession session, TileGateway tileGateway, LocationGateway locations, BrowserGateway browser,
             Clock clock, Runnable signOut) {
        super(null);
        this.session = session;
        this.browser = browser;
        this.clock = clock;
        tiles = new TileLoader(tileGateway, SwingUtilities::invokeLater, this::tilesChanged);
        canvas = new MapCanvas(tiles, new MapCanvas.Gestures() {
            @Override public void zoom(double steps, double xFraction, double yFraction) {
                animation.stop();
                anchorX = xFraction;
                anchorY = yFraction;
                MapViewport viewport = session.getViewport();
                if (session.zoom(steps, xFraction * viewport.getWidth(), yFraction * viewport.getHeight())) {
                    refresh();
                }
                snap.restart();
            }

            @Override public void zoomStep(int direction) { step(direction); }

            @Override public void pan(double xFraction, double yFraction) {
                MapViewport viewport = session.getViewport();
                session.pan(xFraction * viewport.getWidth(), yFraction * viewport.getHeight());
                refresh();
            }
        });
        canvas.setStations(session.getStations());
        location = new LocationController(session, locations, browser, clock, SwingUtilities::invokeLater,
                this::refresh, this::showLocationStatus);

        snap.setRepeats(false);
        canvas.addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent event) { resizeViewport(); }
        });
        addControls(signOut);
        add(canvas);
    }

    /** Controls are added before the map, so they are painted over it. */
    private void addControls(Runnable signOut) {
        locate.addActionListener(event -> location.locate());
        stopSharing.addActionListener(event -> location.stop());
        stopSharing.setVisible(false);
        exit.addActionListener(event -> signOut.run());
        add(locate);
        add(stopSharing);
        add(exit);

        zoomIn.getAccessibleContext().setAccessibleName("Zoom in");
        zoomIn.setToolTipText("Zoom in");
        zoomIn.addActionListener(event -> step(1));
        zoomOut.getAccessibleContext().setAccessibleName("Zoom out");
        zoomOut.setToolTipText("Zoom out");
        zoomOut.addActionListener(event -> step(-1));
        zoomGroup.setLayout(new BoxLayout(zoomGroup, BoxLayout.Y_AXIS));
        zoomGroup.add(zoomIn);
        zoomGroup.add(zoomOut);
        add(zoomGroup);

        status.getAccessibleContext().setAccessibleName("Location status");
        status.setIcon(Ui.dot(Ui.OFF));
        status.setIconTextGap(6);
        mapStatus.setForeground(Ui.MUTED);
        retry.setFont(Ui.font(12, false));
        retry.setVisible(false);
        retry.setToolTipText("Some map tiles could not load. Try again.");
        retry.addActionListener(event -> {
            canvas.reloadTiles();
            updateMapStatus();
        });
        statusPill.setBorder(BorderFactory.createEmptyBorder(19, 28, 19, 28));
        statusPill.add(status);
        statusPill.add(mapStatus);
        statusPill.add(retry);
        if (!session.getStations().isEmpty()) {
            JLabel legend = Ui.label("Accessible TTC stations", 12, false);
            legend.setIcon(Ui.dot(Ui.STATION));
            legend.setIconTextGap(6);
            statusPill.add(legend);
        }
        mapStatus.setVisible(false);
        add(statusPill);

        attribution.setFont(Ui.font(11, false));
        attribution.addActionListener(event -> {
            try {
                browser.open(MAP_CREDIT);
            } catch (IOException exception) {
                showMapStatus("Could not open the map licence.");
            }
        });
        add(attribution);
    }

    /** Floats {@code panel} along the leading edge of the map. */
    void setSidebar(JComponent panel) {
        sidebar = panel;
        add(panel, 0);
    }

    /** The map as seen through glass: a blurred copy, lined up behind whichever control asks for it. */
    @Override public boolean paintBehind(Graphics2D g, JComponent over) {
        BufferedImage frosted = canvas.frosted();
        if (frosted == null) { return false; }
        Point origin = SwingUtilities.convertPoint(canvas, 0, 0, over);
        g.drawImage(frosted, origin.x, origin.y, canvas.getWidth(), canvas.getHeight(), null);
        return true;
    }

    /** Controls overlap the map, so a change to the map must repaint whatever floats above it too. */
    @Override public boolean isOptimizedDrawingEnabled() { return false; }

    @Override public void doLayout() {
        int width = getWidth();
        int height = getHeight();
        canvas.setBounds(0, 0, width, height);
        int left = EDGE;
        if (sidebar != null) {
            int wide = Math.max(0, Math.min(JourneyTabs.GLASS_WIDTH, width - 2 * EDGE));
            place(sidebar, EDGE, EDGE, wide, height - 2 * EDGE);
            left += wide + EDGE;
        }

        int x = width - EDGE;
        for (GlassButton button : new GlassButton[]{exit, stopSharing, locate}) {
            if (!button.isVisible()) { continue; }
            Dimension size = box(button);
            x -= size.width;
            place(button, x, EDGE, size.width, size.height);
            x -= GAP;
        }

        Dimension credit = box(attribution);
        place(attribution, width - EDGE - credit.width, height - EDGE - credit.height, credit.width, credit.height);
        Dimension zoom = box(zoomGroup);
        place(zoomGroup, width - EDGE - zoom.width, height - EDGE - credit.height - GAP - zoom.height, zoom.width,
                zoom.height);

        // The status sits at the bottom of the open map; if the credit leaves no room beside it, it moves up.
        Dimension pill = box(statusPill);
        boolean beside = left + pill.width + GAP <= width - EDGE - credit.width;
        int room = width - left - EDGE - (beside ? 0 : zoom.width + GAP);
        place(statusPill, left, height - EDGE - pill.height - (beside ? 0 : credit.height + GAP),
                Math.max(0, Math.min(pill.width, room)), pill.height);
    }

    /** A control's visible size, without the room it keeps around itself for its shadow. */
    private static Dimension box(JComponent control) {
        Dimension size = control.getPreferredSize();
        int pad = Glass.bleed(control);
        return new Dimension(size.width - 2 * pad, size.height - 2 * pad);
    }

    /** Puts a control's visible shape at the given place; its bounds extend past it for the shadow. */
    private static void place(JComponent control, int x, int y, int width, int height) {
        int pad = Glass.bleed(control);
        control.setBounds(x - pad, y - pad, width + 2 * pad, height + 2 * pad);
    }

    void activate() {
        active = true;
        session.reset(900, 540);
        resizeViewport();
        refresh();
        expiry.start();
        location.locate();
        arrive();
    }

    /** The panel springs in from the side, then the controls drop into place one after another. */
    private void arrive() {
        if (sidebar instanceof GlassSurface) { ((GlassSurface) sidebar).enter(120, -36, 0); }
        locate.enter(350, 0, -18);
        stopSharing.enter(430, 0, -18);
        exit.enter(510, 0, -18);
        statusPill.enter(600, 0, 18);
        zoomGroup.enter(680, 0, 18);
        attribution.enter(680, 0, 18);
    }

    void deactivate() {
        active = false;
        snap.stop();
        animation.stop();
        expiry.stop();
        canvas.clear();
        location.stop();
        showMapStatus("");
        retry.setVisible(false);
    }

    private void expireLocation() { location.expire(); }

    private void resizeViewport() {
        int width = canvas.getWidth();
        int height = canvas.getHeight();
        if (!active || width < 1 || height < 1) { return; }
        if (session.resize(width, height)) { refresh(); }
    }

    /** Buttons and keys move one whole zoom level around the map's center. */
    private void step(int direction) {
        snap.stop();
        double base = animation.isRunning() ? animationTo : Math.round(session.getViewport().getZoom());
        animateTo(base + direction, 0.5, 0.5);
    }

    private void snapZoom() {
        animateTo(Math.round(session.getViewport().getZoom()), anchorX, anchorY);
    }

    private void animateTo(double target, double xFraction, double yFraction) {
        double level = Math.max(0, Math.min(MapViewport.MAX_ZOOM, target));
        if (!active || level == session.getViewport().getZoom()) { return; }
        animationFrom = session.getViewport().getZoom();
        animationTo = level;
        anchorX = xFraction;
        anchorY = yFraction;
        animationStart = System.nanoTime();
        animation.restart();
    }

    private void animateZoom() {
        double progress = Math.min(1, (System.nanoTime() - animationStart) / 1e6 / ZOOM_ANIMATION_MILLIS);
        double eased = 1 - Math.pow(1 - progress, 3);
        double level = progress >= 1 ? animationTo : animationFrom + (animationTo - animationFrom) * eased;
        MapViewport viewport = session.getViewport();
        if (session.zoomTo(level, anchorX * viewport.getWidth(), anchorY * viewport.getHeight())) { refresh(); }
        if (progress >= 1) { animation.stop(); }
    }

    private void showLocationStatus(LocationController.Status locationStatus) {
        switch (locationStatus) {
            case WAITING: status.setText("Allow location in your browser."); break;
            case SHARING: status.setText("Location on"); break;
            case DENIED: status.setText("Location permission denied."); break;
            case UNAVAILABLE: status.setText("Waiting for a fresh location."); break;
            case BROWSER_ERROR: status.setText("Could not open location permission."); break;
            default: status.setText("Location off");
        }
        // The light turns blue only while a position is being shared; the words always say the same thing.
        status.setIcon(Ui.dot(locationStatus == LocationController.Status.SHARING ? Ui.ACCENT : Ui.OFF));
        stopSharing.setVisible(locationStatus == LocationController.Status.WAITING
                || locationStatus == LocationController.Status.SHARING
                || locationStatus == LocationController.Status.UNAVAILABLE);
        revalidate();
        repaint();
    }

    private void refresh() {
        if (!active) { return; }
        MapViewport viewport = session.getViewport();
        canvas.setPosition(session.getPosition(clock.instant()));
        canvas.setViewport(viewport);
        zoomIn.setEnabled(viewport.canZoomIn());
        zoomOut.setEnabled(viewport.canZoomOut());
        updateMapStatus();
    }

    private void tilesChanged() {
        if (!active) { return; }
        canvas.repaint();
        updateMapStatus();
    }

    private void updateMapStatus() {
        if (!active) { return; }
        boolean failed = tiles.hasFailures();
        if (retry.isVisible() != failed) {
            retry.setVisible(failed);
            revalidate();
        }
        showMapStatus(failed ? "Some map tiles could not load." : tiles.isLoading() ? "Loading map…" : "");
    }

    /**
     * Lays the status items out on one line. When the window is too narrow for all of them, the ones at the
     * end, which matter least, are left out instead of being wrapped or cut in half.
     */
    private static final class StatusLine implements LayoutManager {
        private static final int BETWEEN = 12;

        @Override public void addLayoutComponent(String name, Component component) { }
        @Override public void removeLayoutComponent(Component component) { }
        @Override public Dimension minimumLayoutSize(Container pill) { return preferredLayoutSize(pill); }

        @Override public Dimension preferredLayoutSize(Container pill) {
            Insets insets = pill.getInsets();
            int width = 0;
            int height = 0;
            for (Component item : pill.getComponents()) {
                if (!item.isVisible()) { continue; }
                Dimension size = item.getPreferredSize();
                width += size.width + (width == 0 ? 0 : BETWEEN);
                height = Math.max(height, size.height);
            }
            return new Dimension(width + insets.left + insets.right, height + insets.top + insets.bottom);
        }

        @Override public void layoutContainer(Container pill) {
            Insets insets = pill.getInsets();
            int x = insets.left;
            int end = pill.getWidth() - insets.right;
            int tall = pill.getHeight() - insets.top - insets.bottom;
            for (Component item : pill.getComponents()) {
                if (!item.isVisible()) { continue; }
                Dimension size = item.getPreferredSize();
                if (x + size.width > end) {
                    item.setBounds(0, 0, 0, 0);
                    x = end + 1;
                    continue;
                }
                item.setBounds(x, insets.top + (tall - size.height) / 2, size.width, size.height);
                x += size.width + BETWEEN;
            }
        }
    }

    private void showMapStatus(String text) {
        if (text.equals(mapStatus.getText())) { return; }
        mapStatus.setText(text);
        mapStatus.setVisible(!text.isEmpty());
        revalidate();
        repaint();
    }
}
