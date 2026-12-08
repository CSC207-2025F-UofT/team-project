package views;

import interface_adapter.route_planner.AddWaypointController;
import interface_adapter.route_planner.FindPathController;
import interface_adapter.route_planner.LookUpPlaceNameController;
import interface_adapter.route_planner.MoveWaypointController;
import interface_adapter.route_planner.RoutePlannerState;
import interface_adapter.route_planner.RoutePlannerViewModel;
import interface_adapter.route_planner.RoutePlannerViewModelListener;
import interface_adapter.route_planner.SaveRouteController;
import interface_adapter.route_planner.WaypointItem;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

// The route planner screen: the map on the left, the draggable waypoint list on the right.
// Network work (paths, saving and place names) runs on background threads so the screen never freezes.
public class MapView extends JPanel implements RoutePlannerViewModelListener {

    private final RoutePlannerViewModel viewModel;
    private final RouteMap map = new RouteMap(this::addWaypoint);
    private final WaypointListPanel waypointList = new WaypointListPanel(this::moveWaypoint, this::saveRoute);
    // Path finding and saving share one thread, so a save always includes the path for the latest waypoints.
    private final ExecutorService routeTasks = backgroundThread("route-tasks");
    private final ExecutorService placeNameLookups = backgroundThread("place-name-lookups");
    private Future<?> pendingPath;
    private AddWaypointController addWaypointController;
    private MoveWaypointController moveWaypointController;
    private FindPathController findPathController;
    private LookUpPlaceNameController lookUpPlaceNameController;
    private SaveRouteController saveRouteController;

    public MapView(RoutePlannerViewModel viewModel) {
        super(new BorderLayout());
        this.viewModel = viewModel;
        viewModel.addListener(this);

        add(map, BorderLayout.CENTER);
        add(waypointList, BorderLayout.EAST);
        setPreferredSize(new Dimension(1060, 600));
    }

    public void setAddWaypointController(AddWaypointController addWaypointController) {
        this.addWaypointController = addWaypointController;
    }

    public void setMoveWaypointController(MoveWaypointController moveWaypointController) {
        this.moveWaypointController = moveWaypointController;
    }

    public void setFindPathController(FindPathController findPathController) {
        this.findPathController = findPathController;
    }

    public void setLookUpPlaceNameController(LookUpPlaceNameController lookUpPlaceNameController) {
        this.lookUpPlaceNameController = lookUpPlaceNameController;
    }

    public void setSaveRouteController(SaveRouteController saveRouteController) {
        this.saveRouteController = saveRouteController;
    }

    // Updates can come from background threads, so redrawing is always handed to the Swing thread.
    @Override
    public void stateChanged() {
        if (SwingUtilities.isEventDispatchThread()) {
            redraw();
        }
        else {
            SwingUtilities.invokeLater(this::redraw);
        }
    }

    private void redraw() {
        final RoutePlannerState state = viewModel.getState();
        map.showWaypoints(state.getWaypoints());
        map.showPath(state.getPath());
        map.showSummary(state.getRouteSummary());
        waypointList.display(state.getWaypoints().stream().map(state::labelOf).collect(Collectors.toList()),
                state.getError(), state.getSaveStatus());

        for (WaypointItem waypoint : state.getWaypoints()) {
            if (state.startPlaceNameLookup(waypoint.getLatitude(), waypoint.getLongitude())) {
                placeNameLookups.submit(() ->
                        lookUpPlaceNameController.execute(waypoint.getLatitude(), waypoint.getLongitude()));
            }
        }
    }

    private void addWaypoint(double latitude, double longitude) {
        addWaypointController.execute(latitude, longitude);
        findPathInBackground();
    }

    private void moveWaypoint(int fromIndex, int toIndex) {
        moveWaypointController.execute(fromIndex, toIndex);
        findPathInBackground();
    }

    // Drops a path request still waiting in the queue, so only the latest waypoints get routed.
    private void findPathInBackground() {
        if (pendingPath != null) {
            pendingPath.cancel(false);
        }
        pendingPath = routeTasks.submit(findPathController::execute);
    }

    // Asks for a name (cancel does nothing), then saves after any path still being found.
    private void saveRoute() {
        final String name = JOptionPane.showInputDialog(this, "Route name:", viewModel.getState().getRouteName());
        if (name != null) {
            final String username = viewModel.getState().getUsername();
            routeTasks.submit(() -> saveRouteController.execute(name, username));
        }
    }

    private static ExecutorService backgroundThread(String name) {
        return Executors.newSingleThreadExecutor(task -> {
            final Thread thread = new Thread(task, name);
            thread.setDaemon(true);
            return thread;
        });
    }
}
