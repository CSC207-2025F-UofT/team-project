package org.example.citywatch.interface_adapter.road_dashboard;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;

import org.example.citywatch.use_case.road_dashboard.NearbyRoadRestrictionMatch;
import org.example.citywatch.use_case.road_dashboard.RoadDashboardOutputData;

public final class RoadDashboardViewModel {
    public static final String PAGE_PROPERTY = "page";

    private final PropertyChangeSupport changes = new PropertyChangeSupport(this);
    private Page page;
    private String error = "";

    public Page getPage() {
        return page;
    }

    public String getError() {
        return error;
    }

    // Tell the view to redraw whenever the presenter publishes a page or an error.
    void showPage(Page page) {
        this.page = page;
        error = "";
        changes.firePropertyChange(PAGE_PROPERTY, null, page);
    }

    void showError(String message) {
        error = message;
        changes.firePropertyChange(PAGE_PROPERTY, null, message);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener(listener);
    }

    public static final class Page {
        public final RoadDashboardOutputData data;
        public final List<Row> rows;
        public final String message;
        public final String lastRetrievedText;

        Page(RoadDashboardOutputData data, List<Row> rows,
             String message, String lastRetrievedText) {
            this.data = data;
            this.rows = List.copyOf(rows);
            this.message = message;
            this.lastRetrievedText = lastRetrievedText;
        }
    }

    public static final class Row {
        public final String text;

        // The match carries the stable incident key, matched location, and distance.
        public final NearbyRoadRestrictionMatch match;

        Row(String text, NearbyRoadRestrictionMatch match) {
            this.text = text;
            this.match = match;
        }
    }
}