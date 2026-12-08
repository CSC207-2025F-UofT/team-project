package views;

import interface_adapter.recommendations.RecommendationsController;
import interface_adapter.recommendations.RecommendationsViewModel;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// The routes screen: tabs for your routes, recommended routes and similar hikers' routes on the right,
// and the selected route drawn on the same map as the planner.
// Loading runs on a background thread, because it reads every route and compares their shapes.
public class RecommendationsView extends JPanel {

    private static final String[] TAB_TITLES = {"Your routes", "Recommended", "Similar hikers"};
    private static final String[] EMPTY_HINTS = {
        "No saved routes yet. Plan one and press Save.",
        "Nothing to recommend yet. Save a route first.",
        "No similar hikers found yet.",
    };

    private final RecommendationsViewModel viewModel;
    private final RecommendationsController controller;
    private final RouteMap map = new RouteMap((latitude, longitude) -> { });
    private final JTabbedPane tabs = new JTabbedPane();
    private final List<JList<String>> lists = new ArrayList<>();
    private final List<DefaultListModel<String>> labels = new ArrayList<>();
    private final JLabel message = new JLabel();
    private final ExecutorService loader = Executors.newSingleThreadExecutor(task -> {
        final Thread thread = new Thread(task, "routes");
        thread.setDaemon(true);
        return thread;
    });

    public RecommendationsView(RecommendationsViewModel viewModel, RecommendationsController controller) {
        super(new BorderLayout());
        this.viewModel = viewModel;
        this.controller = controller;
        viewModel.addListener(() -> SwingUtilities.invokeLater(this::redraw));

        for (String title : TAB_TITLES) {
            addTab(title);
        }
        tabs.addChangeListener(e -> showSelectedRoute());
        message.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        final JPanel side = new JPanel(new BorderLayout());
        side.setPreferredSize(new Dimension(340, 0));
        side.add(message, BorderLayout.NORTH);
        side.add(tabs, BorderLayout.CENTER);

        add(map, BorderLayout.CENTER);
        add(side, BorderLayout.EAST);
        setPreferredSize(new Dimension(1060, 600));
    }

    // Clears the screen and loads fresh routes for the user.
    public void loadFor(String username) {
        for (DefaultListModel<String> tabLabels : labels) {
            tabLabels.clear();
        }
        map.showPath(List.of());
        message.setText("Finding routes for you...");
        loader.submit(() -> controller.execute(username));
    }

    private void addTab(String title) {
        final DefaultListModel<String> tabLabels = new DefaultListModel<>();
        final JList<String> list = new JList<>(tabLabels);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.addListSelectionListener(e -> showSelectedRoute());
        labels.add(tabLabels);
        lists.add(list);
        tabs.addTab(title, new JScrollPane(list));
    }

    private List<List<RecommendationsViewModel.RouteItem>> routesPerTab() {
        return List.of(viewModel.getYourRoutes(), viewModel.getRecommendedRoutes(), viewModel.getHikerRoutes());
    }

    private void redraw() {
        final List<List<RecommendationsViewModel.RouteItem>> routes = routesPerTab();
        for (int tab = 0; tab < routes.size(); tab++) {
            labels.get(tab).clear();
            for (RecommendationsViewModel.RouteItem route : routes.get(tab)) {
                labels.get(tab).addElement(route.label());
            }
            if (routes.get(tab).isEmpty()) {
                labels.get(tab).addElement(EMPTY_HINTS[tab]);
            }
            else {
                lists.get(tab).setSelectedIndex(0);
            }
        }
        message.setText(viewModel.getMessage() == null ? "Pick a route to see it on the map." : viewModel.getMessage());
        showSelectedRoute();
    }

    // Draws the route selected in the open tab; a hint line or no selection clears the map.
    private void showSelectedRoute() {
        final int tab = tabs.getSelectedIndex();
        final List<RecommendationsViewModel.RouteItem> routes = routesPerTab().get(tab);
        final int index = lists.get(tab).getSelectedIndex();
        if (index >= 0 && index < routes.size()) {
            map.showPath(routes.get(index).path());
            map.setDisplayToFitMapPolygons();
        }
        else {
            map.showPath(List.of());
        }
    }
}
