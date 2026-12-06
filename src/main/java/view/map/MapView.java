package view.map;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.*;
import java.util.stream.Collectors;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.event.MouseInputListener;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.OSMTileFactoryInfo;
import org.jxmapviewer.input.PanMouseInputListener;
import org.jxmapviewer.input.ZoomMouseWheelListenerCenter;
import org.jxmapviewer.painter.CompoundPainter;
import org.jxmapviewer.painter.Painter;
import org.jxmapviewer.viewer.*;

import view.ActivatableView;
import view.SwingThread;
import view.components.ThumbnailCache;
import view.map.waypoints.PhotoLocationWaypoint;
import view.map.waypoints.PhotoLocationWaypointRenderer;
import view.map.waypoints.RouteTripPainter;

import interface_adapter.map.MapController;
import interface_adapter.map.MapViewModel;
import interface_adapter.map.SelectedLocation;
import interface_adapter.map.TripOption;
import interface_adapter.map.WaypointData;

public class MapView extends JPanel implements PropertyChangeListener, ActivatableView {

    private final MapViewModel viewModel;
    private final JXMapViewer map = new JXMapViewer();
    private final MapController controller;

    private final WaypointPainter<PhotoLocationWaypoint> waypointPainter = new WaypointPainter<>();
    private final RouteTripPainter routePainter = new RouteTripPainter();
    private final JComboBox<TripOption> filterDropdown = new JComboBox<>();
    private final LocationDetailsPanel detailsPanel;
    private final JPopupMenu detailsPopup = new JPopupMenu();

    public MapView(MapViewModel viewModel, MapController controller, ThumbnailCache thumbnails) {
        this.viewModel = viewModel;
        this.controller = controller;
        this.detailsPanel = new LocationDetailsPanel(thumbnails);

        viewModel.addPropertyChangeListener(this);

        configureMap();
        controller.updateTripOptions();
        configureDropdown();
        configureLayout();
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        switch (evt.getPropertyName()) {
            case MapViewModel.ERROR_PROPERTY -> SwingThread.runOnEdt(() -> JOptionPane.showMessageDialog(this,
                viewModel.getState().getErrorMessage(), "Map error", JOptionPane.ERROR_MESSAGE));
            case MapViewModel.TRIP_OPTIONS_PROPERTY -> onTripOptionsChange();
            case MapViewModel.SELECTED_LOCATION_PROPERTY -> onSelectedLocationChange();
            case MapViewModel.WAYPOINTS_PROPERTY -> onDisplayedWaypointsChange();
            case MapViewModel.ROUTES_PROPERTY -> onDisplayedRoutesChange();

        }
        map.repaint();
    }

    private void onDisplayedWaypointsChange() {
        waypointPainter.setWaypoints(viewModel.getState().getWaypoints().stream()
                .map(waypointData -> new PhotoLocationWaypoint(waypointData.color(), waypointData.tripId(),
                        waypointData.photoId(), waypointData.latitude(), waypointData.longitude()))
                .collect(Collectors.toSet()));
    }

    private void onDisplayedRoutesChange() {
        routePainter.setRoutes(viewModel.getState().getRoutes().stream()
                .map(route -> new RouteTripPainter.Route(route.color(),
                        route.points().stream().map(p -> new GeoPosition(p.latitude(), p.longitude())).toList()))
                .toList());
    }

    private void onTripOptionsChange() {
        List<TripOption> options = viewModel.getState().getTripOptions();
        TripOption current = viewModel.getState().getSelectedTripOption();

        TripOption toSelect = options.stream()
            .filter(option -> current != null && Objects.equals(option.id(), current.id())).findFirst()
            .orElse(options.getFirst());

        DefaultComboBoxModel<TripOption> model = new DefaultComboBoxModel<>();
        model.addAll(options);
        filterDropdown.setModel(model);
        filterDropdown.setSelectedItem(toSelect);
    }

    private void onSelectedLocationChange() {
        SelectedLocation location = viewModel.getState().getSelectedLocation();

        Point2D world = map.getTileFactory().geoToPixel(new GeoPosition(location.latitude(), location.longitude()),
            map.getZoom());
        Rectangle viewport = map.getViewportBounds();
        int x = (int) Math.round(world.getX() - viewport.getX());
        int y = (int) Math.round(world.getY() - viewport.getY());

        detailsPopup.setVisible(false);
        detailsPanel.showLocation(location);
        detailsPanel.setVisible(true);
        detailsPopup.show(map, x + 12, y + 12);
    }

    private PhotoLocationWaypoint findWaypointAt(Point click) {
        int zoom = map.getZoom();
        Rectangle viewport = map.getViewportBounds();

        double worldX = click.x + viewport.getX();
        double worldY = click.y + viewport.getY();

        PhotoLocationWaypoint best = null;
        double bestDistSq = PhotoLocationWaypoint.WAYPOINT_RADIUS * PhotoLocationWaypoint.WAYPOINT_RADIUS;

        for (PhotoLocationWaypoint wp : waypointPainter.getWaypoints()) {
            Point2D p = map.getTileFactory().geoToPixel(wp.getPosition(), zoom);
            double dx = p.getX() - worldX;
            double dy = p.getY() - worldY;
            double distSq = dx * dx + dy * dy;

            if (distSq <= bestDistSq) { // nearest waypoint within 16px wins
                bestDistSq = distSq;
                best = wp;
            }
        }
        return best;
    }

    private void onWaypointClicked(PhotoLocationWaypoint waypoint) {
        controller.selectWaypoint(new WaypointData(waypoint.getColor(), waypoint.getTripId(), waypoint.getPhotoId(),
            waypoint.getPosition().getLatitude(), waypoint.getPosition().getLongitude()));
    }

    private void configureMap() {
        MouseInputListener pan = new PanMouseInputListener(map);
        map.addMouseListener(pan);
        map.addMouseMotionListener(pan);
        map.addMouseWheelListener(new ZoomMouseWheelListenerCenter(map));

        waypointPainter.setRenderer(new PhotoLocationWaypointRenderer());
        map.setOverlayPainter(
                new CompoundPainter<JXMapViewer>(List.<Painter<JXMapViewer>>of(routePainter, waypointPainter)));

        map.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                PhotoLocationWaypoint hit = findWaypointAt(e.getPoint());
                if (hit != null) {
                    onWaypointClicked(hit);
                }
            }
        });

        OSMTileFactoryInfo info = new OSMTileFactoryInfo("OpenStreetMap", "https://tile.openstreetmap.org");
        DefaultTileFactory tileFactory = new DefaultTileFactory(info);
        map.setTileFactory(tileFactory);

        map.setCenterPosition(new GeoPosition(0, 0));
        map.setZoom(17);
    }

    private void configureDropdown() {
        filterDropdown.addActionListener(e -> {
            TripOption selected = (TripOption) filterDropdown.getSelectedItem();
            controller.selectTrip(selected);
        });
    }

    private void configureLayout() {
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topBar.add(new JLabel("Display Trips:"));
        topBar.add(filterDropdown);
        setLayout(new BorderLayout());
        add(topBar, BorderLayout.NORTH);
        add(map, BorderLayout.CENTER);
        detailsPopup.add(detailsPanel);
    }

    @Override
    public void onActivated() {
        controller.updateTripOptions();
    }
}
